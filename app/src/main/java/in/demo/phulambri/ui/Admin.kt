package `in`.demo.phulambri.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import `in`.demo.phulambri.data.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private fun overdue(c: Complaint) = c.status != Status.RESOLVED &&
    LocalDate.parse(c.dueDate, DateTimeFormatter.ofPattern("dd/MM/yyyy")).isBefore(LocalDate.now())

@Composable private fun ComplaintRow(nav: Nav, c: Complaint) = AppCard(onClick = { nav.go("a_grievance/${c.ref}") }) {
    Text("${c.ref} • ${t("प्रभाग", "Ward")} ${c.ward}", fontWeight = FontWeight.Bold)
    Text(c.description.s())
    Chip("${c.status.label.s()} • ${c.priority.label.s()}", if (c.priority == Priority.CRITICAL) Red else if (c.priority == Priority.HIGH) Amber else Green)
    Text("${c.department.label.s()} • ${t("मुदत", "Due")} ${c.dueDate}", color = Muted)
}

@Composable private fun Kpi(label: String, value: Int, modifier: Modifier, onClick: () -> Unit) = AppCard(modifier, onClick) {
    Text("$value", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Navy); Text(label, color = Muted)
}

@Composable fun Overview(nav: Nav) = Screen(nav, t("प्रशासन आढावा", "Operations overview")) {
    PresidentHero(t("कामकाज आढावा", "Municipal operations"))
    val list = nav.vm.state.complaints
    val seed = remember { Seed.state().complaints }
    fun delta(f: (Complaint) -> Boolean) = list.count(f) - seed.count(f)
    val kpis = listOf(
        t("नवीन", "New") to 18 + delta { it.status == Status.SUBMITTED },
        t("खुल्या", "Open") to 42 + delta { it.status != Status.RESOLVED },
        t("मुदत संपलेल्या", "Overdue") to 10 + list.count(::overdue) - seed.count(::overdue),
        t("निकाली", "Resolved") to 196 + delta { it.status == Status.RESOLVED })
    kpis.chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { (label, v) -> Kpi(label, v, Modifier.weight(1f)) { nav.tab("a_grievances", "a_overview") } }
        }
    }
    Text(t("आकडे: नमुना आधाररेषा + या उपकरणावरील बदल", "Figures: sample baseline + changes on this device"), color = Muted)
    AppCard {
        SectionTitle(t("प्रकारानुसार तक्रारी (या यादीतील)", "Complaints by category (listed records)"))
        Bars(Category.values().map { c -> c.label.s() to list.count { it.category == c } }.filter { it.second > 0 })
    }
    SectionTitle(t("प्राधान्य रांग", "Priority queue"))
    val queue = list.filter { it.status != Status.RESOLVED && it.priority != Priority.NORMAL }.sortedByDescending { it.priority }
    if (queue.isEmpty()) Empty(t("रांग रिकामी", "Queue is empty")) else queue.take(3).forEach { ComplaintRow(nav, it) }
    SectionTitle(t("मुदत संपलेल्या", "Overdue"))
    val late = list.filter(::overdue)
    if (late.isEmpty()) Empty(t("एकही नाही", "None")) else late.take(3).forEach { ComplaintRow(nav, it) }
    SectionTitle(t("अलीकडील हालचाल", "Recent activity"))
    AppCard { nav.vm.state.audit.take(4).forEach { Text("${it.date} • ${it.actor}: ${it.action}") } }
}

@Composable fun Grievances(nav: Nav) = Screen(nav, t("तक्रारी", "Grievances")) {
    var ward by rememberSaveable { mutableStateOf<Int?>(null) }
    var cat by rememberSaveable { mutableStateOf<Category?>(null) }
    var dept by rememberSaveable { mutableStateOf<Department?>(null) }
    var pr by rememberSaveable { mutableStateOf<Priority?>(null) }
    var st by rememberSaveable { mutableStateOf<Status?>(null) }
    val all = t("सर्व", "All")
    Picker(t("प्रभाग", "Ward"), ward, listOf<Int?>(null) + nav.vm.state.complaints.map { it.ward }.distinct().sorted(), { it?.toString() ?: all }) { ward = it }
    Picker(t("प्रकार", "Category"), cat, listOf<Category?>(null) + Category.values(), { it?.label?.s() ?: all }) { cat = it }
    Picker(t("विभाग", "Department"), dept, listOf<Department?>(null) + Department.values(), { it?.label?.s() ?: all }) { dept = it }
    Picker(t("प्राधान्य", "Priority"), pr, listOf<Priority?>(null) + Priority.values(), { it?.label?.s() ?: all }) { pr = it }
    Picker(t("स्थिती", "Status"), st, listOf<Status?>(null) + Status.values(), { it?.label?.s() ?: all }) { st = it }
    TextButton({ ward = null; cat = null; dept = null; pr = null; st = null }) { Text(t("फिल्टर काढा", "Clear filters")) }
    val list = nav.vm.state.complaints.filter {
        (ward == null || it.ward == ward) && (cat == null || it.category == cat) && (dept == null || it.department == dept) &&
            (pr == null || it.priority == pr) && (st == null || it.status == st)
    }
    if (list.isEmpty()) Empty(t("तक्रारी सापडल्या नाहीत", "No grievances match")) else list.forEach { ComplaintRow(nav, it) }
}

@Composable fun Confirm(title: String, onDismiss: () -> Unit, onYes: () -> Unit) = AlertDialog(onDismissRequest = onDismiss,
    title = { Text(title) }, text = { Text(t("कृती निश्चित करा.", "Please confirm this action.")) },
    confirmButton = { TextButton({ onDismiss(); onYes() }) { Text(t("होय", "Yes")) } },
    dismissButton = { TextButton(onDismiss) { Text(t("रद्द", "Cancel")) } })

@Composable fun GrievanceDetail(nav: Nav, ref: String) = Screen(nav, t("तक्रार तपशील", "Grievance detail"), back = true) {
    val c = nav.vm.state.complaints.firstOrNull { it.ref == ref }
    val id = nav.vm.identity
    if (c == null || id == null) { Empty(t("सापडली नाही", "Not found")) } else {
        val can = id.canManageGrievance
        val saved = L("जतन झाले", "Updated on this device")
        AppCard {
            Text(c.ref, fontWeight = FontWeight.Bold, color = Navy); Chip("${c.status.label.s()} • ${c.priority.label.s()}")
            Text("${c.category.label.s()} • ${t("प्रभाग", "Ward")} ${c.ward}"); Text(c.description.s())
            Text("${t("विभाग", "Department")}: ${c.department.label.s()}\n${t("अधिकारी", "Officer")}: ${c.officer?.s() ?: t("नेमलेला नाही", "Unassigned")}")
            SectionTitle(t("पुरावा", "Evidence"))
            val photo = c.photoPath
            if (photo != null) LocalPhoto(photo) else WorkArt(c.category.ordinal % 4, 0)
        }
        if (!can) Text(t("तुमच्या भूमिकेला तक्रार बदलण्याची परवानगी नाही. अंतर्गत टीप जोडता येईल.", "Your role cannot change grievances. You can add internal notes."), color = Amber)
        AppCard {
            SectionTitle(t("नेमणूक", "Assign"))
            var dept by rememberSaveable { mutableStateOf(c.department) }
            var who by rememberSaveable { mutableStateOf(0) }
            val officers = Seed.staff.filter { it.department == dept }
            Picker(t("विभाग", "Department"), dept, Department.values().toList(), { it.label.s() }) { dept = it; who = 0 }
            if (officers.isEmpty()) Text(t("या विभागात नमुना अधिकारी नाही", "No sample officer in this department"), color = Muted)
            else Picker(t("अधिकारी", "Officer"), who, officers.indices.toList(), { officers.getOrNull(it)?.name?.s().orEmpty() }) { who = it }
            Primary(t("नेमून द्या", "Assign"), can && officers.isNotEmpty() && c.status != Status.RESOLVED) {
                nav.vm.act(saved) { assign(it, ref, dept, officers[who.coerceIn(officers.indices)].name) }
            }
        }
        AppCard {
            SectionTitle(t("स्थिती बदला", "Update status"))
            if (c.status.next().isEmpty()) Text(
                if (c.status == Status.VERIFIED) t("पुढील पायरी: अधिकारी नेमा", "Next step: assign an officer") else t("पुन्हा उघडल्याशिवाय बदल नाही", "Reopen to change status"), color = Muted)
            c.status.next().forEach { s -> Primary(s.label.s(), can) { nav.vm.act(saved) { updateStatus(it, ref, s) } } }
            var ask by remember { mutableStateOf(0) }
            Secondary(t("वरिष्ठांकडे पाठवा", "Escalate"), can && !c.escalated && c.status != Status.RESOLVED) { ask = 1 }
            Secondary(t("पुन्हा उघडा", "Reopen"), can && c.status == Status.RESOLVED) { ask = 2 }
            if (ask == 1) Confirm(t("तक्रार वरिष्ठांकडे पाठवायची?", "Escalate this grievance?"), { ask = 0 }) { nav.vm.act(saved) { escalate(it, ref) } }
            if (ask == 2) Confirm(t("तक्रार पुन्हा उघडायची?", "Reopen this grievance?"), { ask = 0 }) { nav.vm.act(saved) { reopen(it, ref) } }
        }
        AppCard {
            var note by rememberSaveable { mutableStateOf("") }
            SectionTitle(t("अंतर्गत टीप (रहिवाशांना दिसत नाही)", "Internal note (hidden from residents)"))
            OutlinedTextField(note, { note = it.take(300) }, Modifier.fillMaxWidth(), label = { Text(t("टीप", "Note")) })
            Primary(t("टीप जतन करा", "Save note"), note.isNotBlank()) { if (nav.vm.act(saved) { addNote(it, ref, note) }) note = "" }
        }
        AppCard { SectionTitle(t("कालक्रम", "Timeline")); Timeline(c) }
    }
}

@Composable fun Projects(nav: Nav) = Screen(nav, t("प्रकल्प", "Projects")) {
    var ward by rememberSaveable { mutableStateOf<Int?>(null) }
    var st by rememberSaveable { mutableStateOf<WorkStatus?>(null) }
    val canEdit = nav.vm.identity?.canEditProject == true
    Primary(t("+ नवीन नमुना प्रकल्प", "+ Add sample project"), canEdit) { nav.go("a_edit/0") }
    if (!canEdit) Text(t("तुमच्या भूमिकेला प्रकल्प बदलण्याची परवानगी नाही", "Your role cannot add or edit projects"), color = Muted)
    Picker(t("प्रभाग", "Ward"), ward, listOf<Int?>(null) + nav.vm.state.projects.map { it.ward }.distinct().sorted(), { it?.toString() ?: t("सर्व", "All") }) { ward = it }
    Picker(t("स्थिती", "Status"), st, listOf<WorkStatus?>(null) + WorkStatus.values(), { it?.label?.s() ?: t("सर्व", "All") }) { st = it }
    val list = nav.vm.state.projects.filter { (ward == null || it.ward == ward) && (st == null || it.status == st) }
    if (list.isEmpty()) Empty(t("प्रकल्प नाहीत", "No projects match"))
    list.forEach { p -> AppCard(onClick = { nav.go("a_project/${p.id}") }) { ProjectSummary(p.toPublic()) } }
}

@Composable fun ProjectDetail(nav: Nav, id: Int) = Screen(nav, t("प्रकल्प तपशील", "Project detail"), back = true) {
    val p = nav.vm.state.projects.firstOrNull { it.id == id }
    if (p == null) Empty(t("सापडला नाही", "Not found")) else {
        AppCard { ProjectSummary(p.toPublic()); Text("${p.department.label.s()} • ${p.contractor.s()}") }
        AppCard { SectionTitle(t("अंतर्गत टीप", "Internal note")); Text(p.internalNote.ifBlank { t("टीप नाही", "No note") }) }
        Primary(t("संपादन", "Edit"), nav.vm.identity?.canEditProject == true) { nav.go("a_edit/$id") }
        Secondary(t("सार्वजनिक दृश्य पहा", "Public preview")) { nav.go("a_preview/$id") }
    }
}

@Composable fun PublicPreview(nav: Nav, id: Int) = Screen(nav, t("सार्वजनिक दृश्य", "Public preview"), back = true) {
    val p = nav.vm.state.projects.firstOrNull { it.id == id }?.toPublic()
    Text(t("रहिवाशांना असे दिसेल. अंतर्गत टीप वगळली आहे.", "This is what residents see. Internal notes are excluded."), color = Muted)
    if (p == null) Empty(t("सापडला नाही", "Not found")) else AppCard { ProjectSummary(p) }
}

@Composable private fun Field(label: String, value: String, number: Boolean = false, onChange: (String) -> Unit) =
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Number else KeyboardType.Text))

@Composable fun ProjectEdit(nav: Nav, id: Int) = Screen(nav, if (id == 0) t("नवीन प्रकल्प", "New project") else t("प्रकल्प संपादन", "Edit project"), back = true) {
    val old = nav.vm.state.projects.firstOrNull { it.id == id }
    if (nav.vm.identity?.canEditProject != true) { Empty(t("परवानगी नाही", "Not authorised")); return@Screen }
    var title by rememberSaveable { mutableStateOf(old?.title?.get(nav.vm.marathi).orEmpty()) }
    var ward by rememberSaveable { mutableStateOf(old?.ward ?: 1) }
    var dept by rememberSaveable { mutableStateOf(old?.department ?: Department.WORKS) }
    var cost by rememberSaveable { mutableStateOf(old?.cost?.toString().orEmpty()) }
    var funding by rememberSaveable { mutableStateOf(old?.funding?.get(nav.vm.marathi).orEmpty()) }
    var contractor by rememberSaveable { mutableStateOf(old?.contractor?.get(nav.vm.marathi) ?: "Contractor (placeholder)") }
    var start by rememberSaveable { mutableStateOf(old?.start ?: "01/04/2027") }
    var end by rememberSaveable { mutableStateOf(old?.end ?: "31/03/2028") }
    var phys by rememberSaveable { mutableStateOf(old?.physical?.toString() ?: "0") }
    var fin by rememberSaveable { mutableStateOf(old?.financial?.toString() ?: "0") }
    var status by rememberSaveable { mutableStateOf(old?.status ?: WorkStatus.PROPOSED) }
    var art by rememberSaveable { mutableStateOf(old?.art ?: 0) }
    var latest by rememberSaveable { mutableStateOf(old?.latest?.get(nav.vm.marathi).orEmpty()) }
    var note by rememberSaveable { mutableStateOf(old?.internalNote.orEmpty()) }
    var error by remember { mutableStateOf(false) }

    Field(t("शीर्षक", "Title"), title) { title = it }
    Picker(t("प्रभाग", "Ward"), ward, Seed.wards, { "$it" }) { ward = it }
    Picker(t("विभाग", "Department"), dept, Department.values().toList(), { it.label.s() }) { dept = it }
    Field(t("मंजूर खर्च (₹)", "Approved cost (₹)"), cost, true) { cost = it }
    Field(t("निधी", "Funding"), funding) { funding = it }
    Field(t("कंत्राटदार (नमुना)", "Contractor (placeholder)"), contractor) { contractor = it }
    Field(t("सुरुवात (dd/mm/yyyy)", "Start (dd/mm/yyyy)"), start) { start = it }
    Field(t("समाप्ती (dd/mm/yyyy)", "End (dd/mm/yyyy)"), end) { end = it }
    Field(t("भौतिक प्रगती %", "Physical progress %"), phys, true) { phys = it }
    Field(t("आर्थिक प्रगती %", "Financial progress %"), fin, true) { fin = it }
    Picker(t("स्थिती", "Status"), status, WorkStatus.values().toList(), { it.label.s() }) { status = it }
    val artNames = listOf(t("रस्ता", "Road"), t("पाण्याची टाकी", "Water tank"), t("गटार", "Drain"), t("पथदिवे", "Lights"), t("उद्यान", "Garden"), t("इमारत", "Building"))
    Picker(t("नमुना फोटो", "Sample photo"), art, artNames.indices.toList(), { artNames[it] }) { art = it }
    WorkArt(art)
    Field(t("ताजी माहिती", "Latest update"), latest) { latest = it }
    Field(t("अंतर्गत टीप", "Internal note"), note) { note = it }
    if (error) Text(t("शीर्षक, खर्च (>0), तारखा आणि 0–100 प्रगती तपासा", "Check title, cost (>0), dates and progress 0–100"), color = Red)
    Primary(t("जतन करा", "Save")) {
        val f = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(java.time.format.ResolverStyle.STRICT)
        val c = cost.toLongOrNull(); val ph = phys.toIntOrNull(); val fi = fin.toIntOrNull()
        val s = runCatching { LocalDate.parse(start, f) }.getOrNull(); val e = runCatching { LocalDate.parse(end, f) }.getOrNull()
        error = title.isBlank() || c == null || c <= 0 || ph == null || ph !in 0..100 || fi == null || fi !in 0..100 || s == null || e == null || e.isBefore(s)
        if (!error) {
            // Keep the other language's text when the field was not changed.
            fun keep(o: L?, v: String) = if (o != null && o.get(nav.vm.marathi) == v) o else L.same(v)
            val p = DevelopmentProject(old?.id ?: 0, keep(old?.title, title), ward, dept, c!!, keep(old?.funding, funding),
                keep(old?.contractor, contractor), start, end, ph!!, fi!!, status, keep(old?.latest, latest), note, art)
            if (nav.vm.act(L("प्रकल्प जतन झाला", "Project saved on this device")) { saveProject(it, p) }) nav.back()
        }
    }
}
