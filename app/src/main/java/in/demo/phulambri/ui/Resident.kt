package `in`.demo.phulambri.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.demo.phulambri.data.*
import kotlinx.coroutines.delay

private data class Service(val name: L, val info: L, val connected: Boolean)
private val services = listOf(
    Service(L("तक्रार निवारण", "Grievance redressal"), L("नागरी समस्या नोंदवा व मागोवा घ्या (डेमो).", "Report and track civic issues (demo)."), true),
    Service(L("विकास कामे", "Development works"), L("प्रभागातील कामांची नमुना प्रगती पहा.", "See sample progress of works in your ward."), true),
    Service(L("मालमत्ता / पाणी कर", "Property / water tax"), L("शासकीय प्रणाली जोडलेली नाही. या डेमोमध्ये कोणताही भरणा होत नाही.", "Government integration is not connected. No payment is taken in this demo."), false),
    Service(L("जन्म / मृत्यू दाखले", "Birth / death certificates"), L("शासकीय प्रणाली जोडलेली नाही. कार्यालयात संपर्क साधा.", "Government integration is not connected. Please visit the office."), false),
    Service(L("बांधकाम परवानगी", "Building permission"), L("शासकीय प्रणाली जोडलेली नाही.", "Government integration is not connected."), false)
)

@Composable fun ResidentHome(nav: Nav) = Screen(nav, t("आपली फुलंब्री", "Aapli Phulambri")) {
    PresidentHero(t("नमस्कार! 🙏", "Namaskar! 🙏"))
    var query by rememberSaveable { mutableStateOf("") }
    OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
        label = { Text(t("सेवा, काम किंवा सूचना शोधा", "Search services, works, notices")) })
    if (query.isNotBlank()) {
        val s = services.mapIndexedNotNull { i, v -> if ((v.name.mr + v.name.en).contains(query, true)) v.name to "r_service/$i" else null }
        val w = nav.vm.state.projects.filter { (it.title.mr + it.title.en).contains(query, true) }.map { it.title to "r_work/${it.id}" }
        val n = nav.vm.state.notices.filter { (it.title.mr + it.title.en).contains(query, true) }.map { it.title to "r_notices" }
        val hits = s + w + n
        if (hits.isEmpty()) Empty(t("काहीही सापडले नाही", "Nothing found"))
        hits.forEach { (name, route) -> AppCard(onClick = { nav.go(route) }) { Text(name.s()) } }
    }
    val ward = Seed.profile.ward
    AppCard(onClick = { nav.tab("r_works", "r_home") }) {
        Chip(t("प्रभाग $ward अपडेट", "Ward $ward update"))
        Text(nav.vm.state.projects.firstOrNull { it.ward == ward }?.let { "${it.title.s()} — ${it.physical}%" } ?: t("सध्या अपडेट नाही", "No update yet"))
    }
    nav.vm.state.notices.firstOrNull()?.let { n ->
        AppCard(onClick = { nav.go("r_notices") }) { Chip(t("महत्त्वाची सूचना", "Notice"), Amber); Text(n.title.s(), fontWeight = FontWeight.Bold); Text(n.body.s()) }
    }
    val actions = listOf(
        Triple(Icons.Filled.ReportProblem, t("तक्रार नोंदवा", "Raise complaint"), "r_complaint"),
        Triple(Icons.Filled.Search, t("तक्रारीची स्थिती", "Track complaint"), "r_track/new"),
        Triple(Icons.Filled.Construction, t("विकास कामे", "Development works"), "r_works"),
        Triple(Icons.Filled.Campaign, t("सूचना", "Notices"), "r_notices"),
        Triple(Icons.Filled.Apps, t("सेवा", "Services"), "r_services"),
        Triple(Icons.Filled.Phone, t("मदत", "Help"), "r_help"))
    actions.chunked(2).forEach { row ->
        Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { (icon, label, route) ->
                BigAction(icon, label, if (route == "r_complaint") Amber else Green, Modifier.weight(1f)) {
                    if (route == "r_works" || route == "r_services" || route == "r_help") nav.tab(route, "r_home") else nav.go(route)
                }
            }
        }
    }
}

@Composable fun ComplaintForm(nav: Nav) = Screen(nav, t("तक्रार नोंदवा", "Raise a complaint"), back = true) {
    var category by rememberSaveable { mutableStateOf<Category?>(null) }
    var ward by rememberSaveable { mutableStateOf(Seed.profile.ward) }
    var text by rememberSaveable { mutableStateOf("") }
    var x by rememberSaveable { mutableStateOf(-1f) }
    var y by rememberSaveable { mutableStateOf(-1f) }
    var photo by rememberSaveable { mutableStateOf<String?>(null) }
    var sample by rememberSaveable { mutableStateOf(false) }
    var preview by rememberSaveable { mutableStateOf(false) }
    var tried by rememberSaveable { mutableStateOf(false) }
    var done by rememberSaveable { mutableStateOf<String?>(null) }
    var photoError by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) nav.vm.importPhoto(uri) { photo = it; photoError = it == null; sample = false }
    }

    val ref = done
    if (ref != null) {
        AppCard {
            Icon(Icons.Filled.CheckCircle, null, tint = Green, modifier = Modifier.size(48.dp))
            Text(t("या उपकरणावर जतन झाले", "Saved on this device"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(ref, style = MaterialTheme.typography.headlineSmall, color = Navy)
            Text(t("ही तक्रार नगर पंचायतीकडे पाठवलेली नाही. हा केवळ डेमो आहे.", "This complaint has NOT been sent to the Nagar Panchayat. This is a demo only."), color = Red)
        }
        Primary(t("स्थिती पहा", "Track status")) { nav.back(); nav.go("r_track/$ref") }
        Secondary(t("मुख्य पानावर", "Back to home")) { nav.back() }
    } else if (preview) {
        AppCard {
            SectionTitle(t("तपासा", "Preview"))
            Text("${category!!.label.s()} • ${t("प्रभाग", "Ward")} $ward", fontWeight = FontWeight.Bold)
            Text(text)
            Text("${t("विभाग", "Department")}: ${category!!.dept.label.s()}", color = Muted)
            photo?.let { LocalPhoto(it) }
            if (sample) WorkArt(0, 0)
        }
        Primary(t("जतन करा", "Submit (save on device)")) {
            var saved: String? = null
            if (nav.vm.act { saved = submit(category!!, ward, text, x, y, photo) }) done = saved
        }
        Secondary(t("बदल करा", "Edit")) { preview = false }
    } else {
        SectionTitle(t("प्रकार", "Category"))
        Picker(t("प्रकार", "Category"), category, Category.values().toList<Category?>(), { it?.label?.s() ?: t("निवडा", "Select") }) { category = it }
        if (tried && category == null) Text(t("प्रकार निवडा", "Select a category"), color = Red)
        Picker(t("प्रभाग", "Ward"), ward, Seed.wards, { "$it" }) { ward = it }
        OutlinedTextField(text, { text = it.take(500) }, Modifier.fillMaxWidth(), minLines = 3,
            label = { Text(t("समस्येचे वर्णन", "Describe the problem")) }, isError = tried && text.trim().length < 10,
            supportingText = { Text(t("किमान 10 अक्षरे. वैयक्तिक माहिती लिहू नका.", "At least 10 characters. Do not enter personal data.")) })
        SectionTitle(t("ठिकाण (सिम्युलेटेड नकाशा — टॅप करा)", "Location (simulated map — tap to pin)"))
        val mapDesc = t("नमुना नकाशा", "Sample map")
        Box(Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)).semantics { contentDescription = mapDesc }
            .pointerInput(Unit) { detectTapGestures { x = it.x / size.width; y = it.y / size.height } }) { MockMap(x, y) }
        Secondary(t("प्रभाग मध्यावर पिन ठेवा", "Place pin at ward centre")) { x = .5f; y = .5f }
        if (tried && x < 0) Text(t("नकाशावर पिन ठेवा", "Place a pin on the map"), color = Red)
        SectionTitle(t("फोटो (ऐच्छिक)", "Photo (optional)"))
        Secondary(t("फोटो निवडा", "Choose photo")) { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        Secondary(t("नमुना चित्र वापरा", "Use sample image")) { sample = true; photo = null }
        if (photoError) Text(t("फोटो जोडता आला नाही", "Could not attach the photo"), color = Red)
        photo?.let { LocalPhoto(it) }
        if (sample) WorkArt(0, 0)
        Primary(t("तपासा", "Preview")) { tried = true; if (category != null && text.trim().length >= 10 && x >= 0) preview = true }
    }
}

@Composable fun Timeline(c: Complaint) {
    c.events.forEach { e ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(if (e.internal) Icons.Filled.Lock else Icons.Filled.CheckCircle, null, tint = if (e.internal) Amber else Green)
            Column { Text(e.status.label.s(), fontWeight = FontWeight.Bold); Text("${e.date} • ${e.note.s()}", color = Muted) }
        }
    }
}

@Composable fun Track(nav: Nav, initial: String) = Screen(nav, t("तक्रारीची स्थिती", "Track complaint"), back = true) {
    val start = if (initial == "new") "" else initial
    var input by rememberSaveable { mutableStateOf(start) }
    var searched by rememberSaveable { mutableStateOf(start) }
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(searched) { if (searched.isNotEmpty()) { loading = true; delay(400); loading = false } }
    OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), singleLine = true,
        label = { Text(t("संदर्भ क्रमांक", "Reference number")) }, placeholder = { Text("PHU-DEMO-000101") })
    Primary(t("शोधा", "Search"), input.isNotBlank()) { searched = input.trim() }
    val c = nav.vm.track(searched)
    when {
        searched.isEmpty() -> Empty(t("नमुना क्रमांक: PHU-DEMO-000101", "Try sample: PHU-DEMO-000101"))
        loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
        c == null -> Text(t("हा क्रमांक सापडला नाही. क्रमांक तपासा.", "Reference not found. Check the number."), color = Red)
        else -> AppCard {
            Text(c.ref, fontWeight = FontWeight.Bold, color = Navy)
            Chip(c.status.label.s())
            Text("${c.category.label.s()} • ${t("प्रभाग", "Ward")} ${c.ward} • ${c.department.label.s()}")
            Text(c.description.s()); HorizontalDivider(); Timeline(c)
        }
    }
}

@Composable fun ProjectSummary(p: PublicProject) {
    WorkArt(p.art)
    Text(p.title.s(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Chip("${p.status.label.s()} • ${t("प्रभाग", "Ward")} ${p.ward}", if (p.status == WorkStatus.DELAYED) Amber else Green)
    Text("${t("मंजूर खर्च", "Approved cost")}: ${rupees(p.cost)}\n${t("निधी", "Funding")}: ${p.funding.s()}\n${p.start} – ${p.end}")
    Progress(t("भौतिक प्रगती", "Physical progress"), p.physical, Green)
    Progress(t("आर्थिक प्रगती", "Financial progress"), p.financial, Navy)
    Text("${t("अद्ययावत", "Latest")}: ${p.latest.s()}", color = Muted)
    Chip(t("नमुना माहिती", "SAMPLE DATA"), Amber)
}

@Composable fun Works(nav: Nav) = Screen(nav, t("विकास कामे", "Development works")) {
    var ward by rememberSaveable { mutableStateOf<Int?>(null) }
    var status by rememberSaveable { mutableStateOf<WorkStatus?>(null) }
    val all = nav.vm.state.projects.map { it.toPublic() }
    Picker(t("प्रभाग", "Ward"), ward, listOf<Int?>(null) + all.map { it.ward }.distinct().sorted(), { it?.toString() ?: t("सर्व", "All") }) { ward = it }
    Picker(t("स्थिती", "Status"), status, listOf<WorkStatus?>(null) + WorkStatus.values(), { it?.label?.s() ?: t("सर्व", "All") }) { status = it }
    val list = all.filter { (ward == null || it.ward == ward) && (status == null || it.status == status) }
    if (list.isEmpty()) Empty(t("या निवडीसाठी कामे नाहीत", "No works match these filters"))
    list.forEach { p -> AppCard(onClick = { nav.go("r_work/${p.id}") }) { ProjectSummary(p) } }
}

@Composable fun WorkDetail(nav: Nav, id: Int) = Screen(nav, t("कामाचा तपशील", "Work details"), back = true) {
    val p = nav.vm.state.projects.firstOrNull { it.id == id }?.toPublic()
    if (p == null) Empty(t("काम सापडले नाही", "Work not found")) else {
        AppCard { ProjectSummary(p); Text("${t("विभाग", "Department")}: ${p.department.label.s()}\n${p.contractor.s()}") }
        SectionTitle(t("आधी / नंतर", "Before / after")); WorkArt(p.art, 0); WorkArt(p.art, 1)
    }
}

@Composable fun Notices(nav: Nav) = Screen(nav, t("सूचना", "Notices"), back = true) {
    var type by rememberSaveable { mutableStateOf<NoticeType?>(null) }
    Picker(t("विषय", "Topic"), type, listOf<NoticeType?>(null) + NoticeType.values(), { it?.label?.s() ?: t("सर्व", "All") }) { type = it }
    val list = nav.vm.state.notices.filter { type == null || it.type == type }
    if (list.isEmpty()) Empty(t("सूचना नाहीत", "No notices"))
    list.forEach { NoticeCard(it) }
}

@Composable fun NoticeCard(n: PublicNotice) = AppCard {
    Chip("${n.type.label.s()} • ${n.priority.label.s()}", if (n.priority == Priority.NORMAL) Green else if (n.priority == Priority.HIGH) Amber else Red)
    Text(n.title.s(), fontWeight = FontWeight.Bold); Text(n.body.s())
    Text("${n.date} • ${n.department.label.s()}", color = Muted)
}

@Composable fun Services(nav: Nav) = Screen(nav, t("सेवा", "Services")) {
    services.forEachIndexed { i, s ->
        AppCard(onClick = { nav.go("r_service/$i") }) {
            Text(s.name.s(), fontWeight = FontWeight.Bold)
            Chip(if (s.connected) t("डेमोमध्ये उपलब्ध", "Available in demo") else t("जोडलेले नाही", "Not connected"), if (s.connected) Green else Amber)
        }
    }
}

@Composable fun ServiceDetail(nav: Nav, i: Int) = Screen(nav, t("सेवा तपशील", "Service details"), back = true) {
    val s = services.getOrNull(i)
    if (s == null) Empty(t("सेवा सापडली नाही", "Service not found")) else {
        AppCard { SectionTitle(s.name.s()); Text(s.info.s()) }
        if (!s.connected) Primary(t("ऑनलाइन सेवा उपलब्ध नाही", "Online service unavailable"), enabled = false) {}
        else if (i == 0) Primary(t("तक्रार नोंदवा", "Raise a complaint")) { nav.go("r_complaint") }
        else Primary(t("कामे पहा", "View works")) { nav.tab("r_works", "r_home") }
    }
}

@Composable fun Help(nav: Nav) = Screen(nav, t("मदत", "Help")) {
    PresidentHero(t("आम्ही मदतीसाठी आहोत", "Help and contact"))
    AppCard {
        SectionTitle(t("संपर्क (नमुना)", "Contact (sample)"))
        Text(t("नगर पंचायत कार्यालय, फुलंब्री\nनमुना दूरध्वनी: 02437-XXXXXX\nसोम–शनि, 10:00–6:00 (नमुना)",
            "Nagar Panchayat Office, Phulambri\nSample phone: 02437-XXXXXX\nMon–Sat, 10:00–18:00 (sample)"))
    }
    AppCard {
        SectionTitle(t("वारंवार प्रश्न", "FAQ"))
        Text(t("तक्रार खरोखर नोंदली जाते का?\nनाही. हा डेमो आहे; माहिती फक्त या फोनवर राहते.", "Is my complaint really filed?\nNo. This is a demo; data stays on this phone."))
    }
}

@Composable fun Profile(nav: Nav) = Screen(nav, t("प्रोफाइल", "Profile")) {
    AppCard {
        SectionTitle(Seed.profile.name.s())
        Text("${Seed.profile.phone}\n${t("प्रभाग", "Ward")} ${Seed.profile.ward}\n${nav.vm.identity?.title?.s().orEmpty()}")
    }
    Secondary(t("भाषा: मराठी → English", "Language: English → मराठी")) { nav.vm.toggleLanguage() }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(t("ऑफलाइन स्थिती दाखवा", "Simulate offline"), Modifier.weight(1f))
        Switch(nav.vm.offline, { nav.vm.offline = it })
    }
    if (nav.vm.identity?.canSwitch == true) Primary(t("प्रशासन कार्यक्षेत्रात जा", "Switch to Admin workspace")) { nav.switch() }
    Secondary(t("मदत व संपर्क", "Help and contact")) { nav.tab("r_help", "r_home") }
    Secondary(t("बाहेर पडा", "Log out")) { nav.logout() }
}
