package `in`.demo.phulambri.data

import java.io.File
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Local mock repository. Saves to one private file on the device; never uses the network. */
class Repository(private val file: File? = null, private val today: () -> LocalDate = { LocalDate.now() }) {
    var state: AppState = load()
        private set

    private fun load(): AppState = try {
        if (file != null && file.exists()) ObjectInputStream(file.inputStream()).use { it.readObject() as AppState }
        else Seed.state()
    } catch (e: Exception) { Seed.state() }

    private fun commit(next: AppState) {
        if (file != null) {
            val tmp = File(file.path + ".tmp")
            ObjectOutputStream(tmp.outputStream()).use { it.writeObject(next) }
            if (!tmp.renameTo(file)) { file.delete(); tmp.renameTo(file) }
        }
        state = next
    }

    private val fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private fun now() = today().format(fmt)

    fun reset() = commit(Seed.state())

    fun submit(category: Category, ward: Int, description: String, pinX: Float, pinY: Float, photoPath: String?): String {
        require(description.trim().length >= 10) { "Description too short" }
        require(ward in Seed.wards) { "Invalid ward" }
        val ref = "PHU-DEMO-%06d".format(state.nextComplaint)
        val c = Complaint(ref, category, ward, L.same(description.trim()), now(), today().plusDays(7).format(fmt),
            Status.SUBMITTED, Priority.NORMAL, category.dept, pinX = pinX, pinY = pinY, photoPath = photoPath,
            events = listOf(ComplaintEvent(now(), Status.SUBMITTED, L("या उपकरणावर जतन", "Saved on this device"))))
        commit(state.copy(complaints = listOf(c) + state.complaints, nextComplaint = state.nextComplaint + 1))
        return ref
    }

    /** Resident view: internal notes are removed before the data leaves the repository. */
    fun track(ref: String): Complaint? = state.complaints.firstOrNull { it.ref.equals(ref.trim(), true) }
        ?.let { c -> c.copy(events = c.events.filterNot { it.internal }) }

    fun publicProjects(): List<PublicProject> = state.projects.map { it.toPublic() }

    private fun edit(actor: Identity, ref: String, action: String, change: (Complaint) -> Complaint) {
        val old = state.complaints.first { it.ref == ref }
        val new = change(old)
        commit(state.copy(complaints = state.complaints.map { if (it.ref == ref) new else it },
            audit = listOf(AuditEvent(now(), actor.title.en, "$action $ref")) + state.audit))
    }

    private fun Complaint.log(status: Status, note: L, internal: Boolean = false) =
        copy(status = status, events = events + ComplaintEvent(now(), status, note, internal))

    fun assign(actor: Identity, ref: String, dept: Department, officer: L) {
        check(actor.canManageGrievance) { "Not authorised" }
        edit(actor, ref, "Assigned") {
            check(it.status != Status.RESOLVED) { "Reopen first" }
            it.copy(department = dept, officer = officer)
                .log(Status.ASSIGNED, L("विभाग व अधिकारी नेमले: ${dept.label.mr}", "Assigned to ${dept.label.en}"))
        }
    }

    fun updateStatus(actor: Identity, ref: String, status: Status) {
        check(actor.canManageGrievance) { "Not authorised" }
        edit(actor, ref, "Status ${status.label.en} for") {
            check(status in it.status.next()) { "Invalid status change" }
            it.log(status, L("स्थिती: ${status.label.mr}", "Status: ${status.label.en}"))
        }
    }

    fun addNote(actor: Identity, ref: String, note: String) {
        check(actor.admin) { "Not authorised" }
        require(note.isNotBlank())
        edit(actor, ref, "Internal note on") { it.log(it.status, L.same(note.trim()), internal = true) }
    }

    fun escalate(actor: Identity, ref: String) {
        check(actor.canManageGrievance) { "Not authorised" }
        edit(actor, ref, "Escalated") {
            it.copy(priority = Priority.CRITICAL, escalated = true)
                .log(it.status, L("वरिष्ठांकडे पाठवले", "Escalated"), internal = true)
        }
    }

    fun reopen(actor: Identity, ref: String) {
        check(actor.canManageGrievance) { "Not authorised" }
        edit(actor, ref, "Reopened") {
            check(it.status == Status.RESOLVED) { "Only resolved complaints can be reopened" }
            it.log(Status.REOPENED, L("तक्रार पुन्हा उघडली", "Complaint reopened"))
        }
    }

    fun saveProject(actor: Identity, project: DevelopmentProject) {
        check(actor.canEditProject) { "Not authorised" }
        require(project.title.en.isNotBlank() && project.cost > 0)
        require(project.physical in 0..100 && project.financial in 0..100)
        val isNew = project.id == 0
        val saved = if (isNew) project.copy(id = (state.projects.maxOfOrNull { it.id } ?: 0) + 1) else project
        commit(state.copy(
            projects = if (isNew) state.projects + saved else state.projects.map { if (it.id == saved.id) saved else it },
            audit = listOf(AuditEvent(now(), actor.title.en, "${if (isNew) "Added" else "Edited"} project #${saved.id}")) + state.audit))
    }

    fun publishNotice(actor: Identity, type: NoticeType, title: String, body: String, priority: Priority) {
        check(actor.canPublishNotice) { "Not authorised" }
        require(title.isNotBlank() && body.isNotBlank())
        val id = (state.notices.maxOfOrNull { it.id } ?: 0) + 1
        val n = PublicNotice(id, type, L.same(title.trim()), L.same(body.trim()), now(), Department.GENERAL, priority)
        commit(state.copy(notices = listOf(n) + state.notices,
            audit = listOf(AuditEvent(now(), actor.title.en, "Published sample notice #$id")) + state.audit))
    }

    fun toggleCheck(actor: Identity, id: Int, item: Int) {
        check(actor.admin) { "Not authorised" }
        commit(state.copy(tasks = state.tasks.map {
            if (it.id != id || it.done) it
            else it.copy(checked = if (item in it.checked) it.checked - item else it.checked + item)
        }))
    }

    fun completeTask(actor: Identity, id: Int) {
        check(actor.admin) { "Not authorised" }
        val task = state.tasks.first { it.id == id }
        check(task.checked.size == task.checklist.size) { "Checklist incomplete" }
        commit(state.copy(tasks = state.tasks.map { if (it.id == id) it.copy(done = true) else it },
            audit = listOf(AuditEvent(now(), actor.title.en, "Completed inspection #$id")) + state.audit))
    }
}
