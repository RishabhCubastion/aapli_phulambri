package `in`.demo.phulambri.data

import `in`.demo.phulambri.data.Category.*
import `in`.demo.phulambri.data.Priority.*
import `in`.demo.phulambri.data.Status.*

object Seed {
    val profile = CitizenProfile(L("नमुना रहिवासी", "Sample Resident"), "98XXXXXX21", 3)
    val wards = (1..17).toList()

    val staff = listOf(
        StaffMember(L("अमोल पवार (नमुना)", "Amol Pawar (sample)"), L("पाणी अभियंता", "Water Engineer"), Department.WATER, "98XXXXXX11"),
        StaffMember(L("स्नेहा जाधव (नमुना)", "Sneha Jadhav (sample)"), L("स्वच्छता निरीक्षक", "Sanitary Inspector"), Department.SANITATION, "97XXXXXX22"),
        StaffMember(L("इम्रान शेख (नमुना)", "Imran Shaikh (sample)"), L("कनिष्ठ अभियंता", "Junior Engineer"), Department.WORKS, "96XXXXXX33"),
        StaffMember(L("प्रविण काळे (नमुना)", "Pravin Kale (sample)"), L("विद्युत पर्यवेक्षक", "Electrical Supervisor"), Department.ELECTRICAL, "95XXXXXX44"),
        StaffMember(L("मीना गायकवाड (नमुना)", "Meena Gaikwad (sample)"), L("आरोग्य सहाय्यक", "Health Assistant"), Department.HEALTH, "94XXXXXX55")
    )

    private fun c(n: Int, cat: Category, ward: Int, mr: String, en: String, date: String, due: String, st: Status, pr: Priority): Complaint {
        val officer = if (st == SUBMITTED || st == VERIFIED) null else staff.firstOrNull { it.department == cat.dept }?.name
        val path = if (st == REOPENED) listOf(SUBMITTED, VERIFIED, ASSIGNED, IN_PROGRESS, RESOLVED, REOPENED)
                   else Status.values().take(st.ordinal + 1)
        return Complaint("PHU-DEMO-%06d".format(n), cat, ward, L(mr, en), date, due, st, pr, cat.dept, officer,
            events = path.map { ComplaintEvent(date, it, L("नमुना नोंद", "Sample entry")) })
    }

    fun state() = AppState(
        complaints = listOf(
            c(101, WATER, 1, "दोन दिवसांपासून पाणी आलेले नाही", "No water supply for two days", "20/12/2026", "23/12/2026", ASSIGNED, CRITICAL),
            c(102, GARBAGE, 2, "बाजाराजवळ कचरा साचला आहे", "Garbage piling up near the market", "24/12/2026", "28/12/2026", SUBMITTED, HIGH),
            c(103, ROAD, 3, "शाळेसमोरील रस्त्यावर मोठा खड्डा", "Large pothole in front of the school", "15/12/2026", "22/12/2026", IN_PROGRESS, HIGH),
            c(104, LIGHT, 4, "तीन पथदिवे बंद आहेत", "Three streetlights not working", "21/12/2026", "30/12/2026", VERIFIED, NORMAL),
            c(105, DRAIN, 1, "गटार तुंबले आहे", "Drain is blocked", "18/12/2026", "21/12/2026", REOPENED, HIGH),
            c(106, HEALTH, 2, "डास प्रतिबंधक फवारणी हवी", "Mosquito fogging needed", "25/12/2026", "31/12/2026", SUBMITTED, NORMAL),
            c(107, WATER, 3, "पाइपलाइन गळती", "Pipeline leakage", "10/12/2026", "14/12/2026", RESOLVED, NORMAL),
            c(108, ROAD, 4, "रस्त्याची कडा खचली आहे", "Road shoulder has caved in", "12/12/2026", "19/12/2026", ASSIGNED, NORMAL)
        ),
        projects = listOf(
            p(1, "मुख्य रस्ता डांबरीकरण", "Main road asphalting", 3, Department.WORKS, 4850000, "जिल्हा नियोजन निधी", "District planning fund", "05/10/2026", "31/03/2027", 55, 40, WorkStatus.ONGOING, 0),
            p(2, "पाणी साठवण टाकी", "Water storage tank", 1, Department.WATER, 12500000, "राज्य योजना", "State scheme", "01/06/2026", "28/02/2027", 62, 70, WorkStatus.DELAYED, 1),
            p(3, "भूमिगत गटार", "Underground drainage", 2, Department.SANITATION, 7600000, "15 वा वित्त आयोग", "15th Finance Commission", "15/01/2027", "30/09/2027", 0, 0, WorkStatus.TENDERING, 2),
            p(4, "LED पथदिवे बसवणे", "LED streetlight installation", 4, Department.ELECTRICAL, 1850000, "स्वनिधी", "Own funds", "01/08/2026", "30/11/2026", 100, 92, WorkStatus.COMPLETED, 3),
            p(5, "सार्वजनिक उद्यान", "Public garden", 5, Department.WORKS, 3200000, "नगरोत्थान अभियान", "Nagarotthan scheme", "01/04/2027", "31/12/2027", 0, 0, WorkStatus.PROPOSED, 4),
            p(6, "सामुदायिक सभागृह", "Community hall", 2, Department.GENERAL, 5500000, "आमदार निधी", "MLA fund", "10/03/2026", "15/01/2027", 95, 80, WorkStatus.INSPECTION, 5)
        ),
        notices = listOf(
            n(1, NoticeType.WATER, "पाणी पुरवठा बंद राहणार", "Water supply shutdown", "29/12 रोजी प्रभाग 1–3 मध्ये दुरुस्तीसाठी पाणी बंद.", "No supply in wards 1–3 on 29/12 for repairs.", "26/12/2026", Department.WATER, HIGH),
            n(2, NoticeType.SANITATION, "ओला–सुका कचरा वेगळा द्या", "Separate wet and dry waste", "घंटागाडीला कचरा वेगळा करून द्यावा.", "Hand over segregated waste to the collection van.", "22/12/2026", Department.SANITATION, NORMAL),
            n(3, NoticeType.WORKS, "मुख्य रस्त्यावर वाहतूक बदल", "Traffic diversion on main road", "डांबरीकरण काळात पर्यायी मार्ग वापरा.", "Use the alternate route during asphalting.", "20/12/2026", Department.WORKS, HIGH),
            n(4, NoticeType.HEALTH, "लसीकरण शिबिर", "Vaccination camp", "03/01/2027 रोजी आरोग्य केंद्रात शिबिर.", "Camp at the health centre on 03/01/2027.", "19/12/2026", Department.HEALTH, NORMAL),
            n(5, NoticeType.GENERAL, "कर भरणा आठवण", "Property tax reminder", "कार्यालयीन वेळेत कार्यालयात संपर्क साधा.", "Contact the office during working hours.", "15/12/2026", Department.GENERAL, NORMAL),
            n(6, NoticeType.GENERAL, "प्रभाग सभा", "Ward meeting", "प्रभाग 3 सभा 05/01/2027 रोजी.", "Ward 3 meeting on 05/01/2027.", "14/12/2026", Department.GENERAL, NORMAL)
        ),
        tasks = listOf(
            t(1, "खड्डा दुरुस्ती तपासणी", "Inspect pothole repair", 3, "28/12/2026", 0),
            t(2, "टाकी बांधकाम पाहणी", "Visit water tank works", 1, "28/12/2026", 1),
            t(3, "गटार सफाई तपासणी", "Check drain cleaning", 1, "29/12/2026", 2),
            t(4, "पथदिवे चाचणी", "Test streetlights", 4, "30/12/2026", 3),
            t(5, "सभागृह अंतिम पाहणी", "Final check of community hall", 2, "31/12/2026", 5)
        ),
        audit = listOf(AuditEvent("26/12/2026", "Chief Officer (sample)", "Published sample notice #1"))
    )

    private fun p(id: Int, mr: String, en: String, ward: Int, d: Department, cost: Long, fmr: String, fen: String,
                  s: String, e: String, ph: Int, fi: Int, st: WorkStatus, art: Int) =
        DevelopmentProject(id, L(mr, en), ward, d, cost, L(fmr, fen), L("कंत्राटदार (नमुना)", "Contractor (placeholder)"),
            s, e, ph, fi, st, L("नमुना प्रगती अहवाल अद्ययावत", "Sample progress report updated"), "Internal: sample review note", art)

    private fun n(id: Int, t: NoticeType, mr: String, en: String, bmr: String, ben: String, date: String, d: Department, pr: Priority) =
        PublicNotice(id, t, L(mr, en), L(bmr, ben), date, d, pr)

    private fun t(id: Int, mr: String, en: String, ward: Int, due: String, art: Int) = FieldTask(id, L(mr, en), ward, due,
        listOf(L("ठिकाणाची पाहणी", "Site observed"), L("कामाचा दर्जा तपासला", "Work quality checked"), L("सुरक्षा उपाय तपासले", "Safety measures checked")), art = art)
}
