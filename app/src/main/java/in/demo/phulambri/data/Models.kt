package `in`.demo.phulambri.data

import java.io.Serializable

/** Bilingual text. All seed content is SAMPLE / DEMO data. */
data class L(val mr: String, val en: String) : Serializable {
    fun get(marathi: Boolean) = if (marathi) mr else en
    companion object { fun same(s: String) = L(s, s) }
}

enum class Workspace { RESIDENT, ADMIN }

enum class Identity(val title: L, val resident: Boolean, val admin: Boolean) {
    RESIDENT(L("रहिवासी", "Resident"), true, false),
    DEPT_OFFICER(L("विभाग अधिकारी", "Department Officer"), false, true),
    FIELD_SUPERVISOR(L("क्षेत्र पर्यवेक्षक", "Field Supervisor"), false, true),
    CHIEF_OFFICER(L("मुख्याधिकारी", "Chief Officer"), true, true);

    val canSwitch get() = resident && admin
    val canManageGrievance get() = this == DEPT_OFFICER || this == CHIEF_OFFICER
    val canEditProject get() = this == DEPT_OFFICER || this == CHIEF_OFFICER
    val canPublishNotice get() = this == CHIEF_OFFICER
}

enum class Category(val label: L, val dept: Department) {
    WATER(L("पाणी", "Water"), Department.WATER),
    GARBAGE(L("कचरा", "Garbage"), Department.SANITATION),
    ROAD(L("रस्ता / खड्डा", "Road / Pothole"), Department.WORKS),
    LIGHT(L("पथदिवा", "Streetlight"), Department.ELECTRICAL),
    DRAIN(L("गटार / नाली", "Drainage"), Department.SANITATION),
    HEALTH(L("सार्वजनिक आरोग्य", "Public health"), Department.HEALTH),
    OTHER(L("इतर", "Other"), Department.GENERAL)
}

enum class Department(val label: L) {
    WATER(L("पाणी पुरवठा", "Water Supply")),
    SANITATION(L("स्वच्छता", "Sanitation")),
    WORKS(L("सार्वजनिक बांधकाम", "Public Works")),
    ELECTRICAL(L("विद्युत", "Electrical")),
    HEALTH(L("आरोग्य", "Health")),
    GENERAL(L("सामान्य प्रशासन", "General"))
}

enum class Status(val label: L) {
    SUBMITTED(L("नोंदवली", "Submitted")),
    VERIFIED(L("पडताळली", "Verified")),
    ASSIGNED(L("नेमून दिली", "Assigned")),
    IN_PROGRESS(L("काम सुरू", "Work in progress")),
    RESOLVED(L("निकाली", "Resolved")),
    REOPENED(L("पुन्हा उघडली", "Reopened"));

    /** Statuses reachable by a manual status update. Assignment and reopening have their own actions. */
    fun next(): List<Status> = when (this) {
        SUBMITTED -> listOf(VERIFIED)
        VERIFIED -> emptyList()
        ASSIGNED -> listOf(IN_PROGRESS)
        IN_PROGRESS -> listOf(RESOLVED)
        RESOLVED -> emptyList()
        REOPENED -> listOf(IN_PROGRESS)
    }
}

enum class Priority(val label: L) {
    NORMAL(L("सामान्य", "Normal")), HIGH(L("उच्च", "High")), CRITICAL(L("तातडीचे", "Critical"))
}

enum class WorkStatus(val label: L) {
    PROPOSED(L("प्रस्तावित", "Proposed")), TENDERING(L("निविदा", "Tendering")),
    ONGOING(L("सुरू", "Ongoing")), DELAYED(L("विलंबित", "Delayed")),
    INSPECTION(L("तपासणी", "Inspection")), COMPLETED(L("पूर्ण", "Completed"))
}

enum class NoticeType(val label: L) {
    WATER(L("पाणी", "Water")), SANITATION(L("स्वच्छता", "Sanitation")), WORKS(L("सार्वजनिक कामे", "Public works")),
    HEALTH(L("आरोग्य", "Health")), GENERAL(L("सामान्य", "General"))
}

data class CitizenProfile(val name: L, val phone: String, val ward: Int) : Serializable

data class ComplaintEvent(val date: String, val status: Status, val note: L, val internal: Boolean = false) : Serializable

data class Complaint(
    val ref: String, val category: Category, val ward: Int, val description: L, val date: String, val dueDate: String,
    val status: Status, val priority: Priority, val department: Department, val officer: L? = null,
    val pinX: Float = 0.5f, val pinY: Float = 0.5f, val photoPath: String? = null,
    val escalated: Boolean = false, val events: List<ComplaintEvent> = emptyList()
) : Serializable

data class StaffMember(val name: L, val role: L, val department: Department, val phone: String) : Serializable

data class DevelopmentProject(
    val id: Int, val title: L, val ward: Int, val department: Department, val cost: Long, val funding: L,
    val contractor: L, val start: String, val end: String, val physical: Int, val financial: Int,
    val status: WorkStatus, val latest: L, val internalNote: String = "", val art: Int = 0
) : Serializable

/** What residents may see. It has no internal note field. */
data class PublicProject(
    val id: Int, val title: L, val ward: Int, val department: Department, val cost: Long, val funding: L,
    val contractor: L, val start: String, val end: String, val physical: Int, val financial: Int,
    val status: WorkStatus, val latest: L, val art: Int
)

fun DevelopmentProject.toPublic() = PublicProject(id, title, ward, department, cost, funding, contractor, start, end,
    physical, financial, status, latest, art)

data class PublicNotice(val id: Int, val type: NoticeType, val title: L, val body: L, val date: String,
                        val department: Department, val priority: Priority) : Serializable

data class FieldTask(val id: Int, val title: L, val ward: Int, val due: String, val checklist: List<L>,
                     val checked: Set<Int> = emptySet(), val done: Boolean = false, val art: Int = 0) : Serializable

data class AuditEvent(val date: String, val actor: String, val action: String) : Serializable

data class AppState(
    val complaints: List<Complaint>, val projects: List<DevelopmentProject>, val notices: List<PublicNotice>,
    val tasks: List<FieldTask>, val audit: List<AuditEvent>, val nextComplaint: Int = 123
) : Serializable
