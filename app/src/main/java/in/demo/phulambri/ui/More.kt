package `in`.demo.phulambri.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.demo.phulambri.data.*

@Composable fun Tasks(nav: Nav) = Screen(nav, t("क्षेत्रीय कार्ये", "Field tasks")) {
    Text(t("ठिकाण सिम्युलेटेड. वापरकर्त्याचे ट्रॅकिंग नाही.", "Location is simulated. No user tracking."), color = Muted)
    if (nav.vm.state.tasks.isEmpty()) Empty(t("कार्ये नाहीत", "No tasks"))
    nav.vm.state.tasks.forEach { k ->
        AppCard(onClick = { nav.go("a_task/${k.id}") }) {
            Text(k.title.s(), fontWeight = FontWeight.Bold)
            Text("${t("प्रभाग", "Ward")} ${k.ward} • ${t("मुदत", "Due")} ${k.due}", color = Muted)
            Chip(if (k.done) t("तपासणी पूर्ण", "Inspected") else "${k.checked.size}/${k.checklist.size}", if (k.done) Green else Amber)
        }
    }
}

@Composable fun TaskDetail(nav: Nav, id: Int) = Screen(nav, t("कार्य तपशील", "Task detail"), back = true) {
    val k = nav.vm.state.tasks.firstOrNull { it.id == id }
    if (k == null) { Empty(t("सापडले नाही", "Not found")); return@Screen }
    AppCard {
        SectionTitle(k.title.s()); Text("${t("प्रभाग", "Ward")} ${k.ward} • ${k.due}")
        Box(Modifier.fillMaxWidth().height(120.dp)) { MockMap(.55f, .45f) }
        Text(t("सिम्युलेटेड ठिकाण", "Simulated location"), color = Muted)
    }
    AppCard {
        SectionTitle(t("तपासणी यादी", "Checklist"))
        k.checklist.forEachIndexed { i, item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(i in k.checked, { nav.vm.act { toggleCheck(it, id, i) } }, enabled = !k.done)
                Text(item.s())
            }
        }
    }
    SectionTitle(t("आधी", "Before")); WorkArt(k.art, 0)
    SectionTitle(t("नंतर", "After")); WorkArt(k.art, 1)
    var ask by remember { mutableStateOf(false) }
    Primary(if (k.done) t("तपासणी पूर्ण झाली", "Inspection completed") else t("तपासणी पूर्ण करा", "Mark inspection complete"),
        !k.done && k.checked.size == k.checklist.size) { ask = true }
    if (!k.done && k.checked.size < k.checklist.size) Text(t("आधी सर्व मुद्दे तपासा", "Tick every checklist item first"), color = Muted)
    if (ask) Confirm(t("तपासणी पूर्ण म्हणून नोंदवायची?", "Mark this inspection complete?"), { ask = false }) {
        nav.vm.act(L("तपासणी नोंदली", "Inspection recorded on this device")) { completeTask(it, id) }
    }
}

@Composable fun More(nav: Nav) = Screen(nav, t("अधिक", "More")) {
    listOf(t("सूचना तयार करा", "Notice composer") to "a_notices", t("अहवाल", "Reports") to "a_reports",
        t("कर्मचारी", "Staff directory") to "a_staff", t("ऑडिट नोंद", "Audit log") to "a_audit", t("सेटिंग्ज", "Settings") to "a_settings")
        .forEach { (label, route) -> AppCard(onClick = { nav.go(route) }) { Text(label, fontWeight = FontWeight.Bold) } }
    if (nav.vm.identity?.canSwitch == true) Primary(t("रहिवासी कार्यक्षेत्रात जा", "Switch to Resident workspace")) { nav.switch() }
    var ask by remember { mutableStateOf(false) }
    Secondary(t("बाहेर पडा", "Log out")) { ask = true }
    if (ask) Confirm(t("बाहेर पडायचे?", "Log out?"), { ask = false }) { nav.logout() }
}

@Composable fun NoticeComposer(nav: Nav) = Screen(nav, t("सूचना तयार करा", "Notice composer"), back = true) {
    var type by rememberSaveable { mutableStateOf(NoticeType.GENERAL) }
    var pr by rememberSaveable { mutableStateOf(Priority.NORMAL) }
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    val can = nav.vm.identity?.canPublishNotice == true
    if (!can) Text(t("फक्त मुख्याधिकारी प्रकाशित करू शकतात", "Only the Chief Officer can publish"), color = Amber)
    Picker(t("विषय", "Topic"), type, NoticeType.values().toList(), { it.label.s() }) { type = it }
    Picker(t("प्राधान्य", "Priority"), pr, Priority.values().toList(), { it.label.s() }) { pr = it }
    OutlinedTextField(title, { title = it.take(80) }, Modifier.fillMaxWidth(), label = { Text(t("शीर्षक", "Title")) })
    OutlinedTextField(body, { body = it.take(400) }, Modifier.fillMaxWidth(), minLines = 3, label = { Text(t("मजकूर", "Message")) })
    SectionTitle(t("पूर्वावलोकन", "Preview"))
    NoticeCard(PublicNotice(0, type, L.same(title.ifBlank { "—" }), L.same(body.ifBlank { "—" }), t("आज", "Today"), Department.GENERAL, pr))
    Primary(t("डेमोमध्ये प्रकाशित करा", "Publish in demo"), can && title.isNotBlank() && body.isNotBlank()) {
        if (nav.vm.act(L("या उपकरणावर प्रकाशित", "Published on this device only")) { publishNotice(it, type, title, body, pr) }) { title = ""; body = "" }
    }
}

@Composable fun Reports(nav: Nav) = Screen(nav, t("नमुना अहवाल", "Sample reports"), back = true) {
    val c = nav.vm.state.complaints
    AppCard { SectionTitle(t("स्थितीनुसार", "By status")); Bars(Status.values().map { s -> s.label.s() to c.count { it.status == s } }) }
    AppCard { SectionTitle(t("प्रभागानुसार", "By ward")); Bars(c.groupBy { it.ward }.toSortedMap().map { "${t("प्रभाग", "Ward")} ${it.key}" to it.value.size }, Navy) }
    AppCard { SectionTitle(t("विभागानुसार", "By department")); Bars(Department.values().map { d -> d.label.s() to c.count { it.department == d } }) }
}

@Composable fun Staff(nav: Nav) = Screen(nav, t("कर्मचारी (नमुना)", "Staff (mock)"), back = true) {
    Seed.staff.forEach { AppCard { Text(it.name.s(), fontWeight = FontWeight.Bold); Text("${it.role.s()} • ${it.department.label.s()}\n${it.phone}", color = Muted) } }
}

@Composable fun Audit(nav: Nav) = Screen(nav, t("डेमो ऑडिट नोंद", "Demo audit log"), back = true) {
    if (nav.vm.state.audit.isEmpty()) Empty(t("नोंदी नाहीत", "No entries"))
    nav.vm.state.audit.forEach { AppCard { Text(it.action); Text("${it.date} • ${it.actor}", color = Muted) } }
}

@Composable fun Settings(nav: Nav) = Screen(nav, t("सेटिंग्ज", "Settings"), back = true) {
    Secondary(t("भाषा: मराठी → English", "Language: English → मराठी")) { nav.vm.toggleLanguage() }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(t("ऑफलाइन स्थिती दाखवा", "Simulate offline"), Modifier.weight(1f)); Switch(nav.vm.offline, { nav.vm.offline = it })
    }
    var ask by remember { mutableStateOf(false) }
    Secondary(t("डेमो माहिती रीसेट करा", "Reset demo data")) { ask = true }
    if (ask) Confirm(t("सर्व बदल पुसायचे?", "Erase all demo changes?"), { ask = false }) { nav.vm.act(L("रीसेट झाले", "Demo data reset")) { reset() } }
}
