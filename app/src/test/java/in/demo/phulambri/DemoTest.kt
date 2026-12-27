package `in`.demo.phulambri

import `in`.demo.phulambri.data.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.time.LocalDate

class DemoTest {
    private val day = { LocalDate.of(2026, 12, 27) }
    private fun repo() = Repository(null, day)
    private fun submit(r: Repository) = r.submit(Category.WATER, 3, "No water since morning", .4f, .6f, null)
    private fun fails(block: () -> Unit) = assertTrue(runCatching(block).isFailure)

    @Test fun seedCoverage() {
        val s = Seed.state()
        assertTrue(s.complaints.size >= 8)
        assertTrue(s.complaints.map { it.ward }.toSet().size >= 4)
        assertTrue(s.complaints.map { it.department }.toSet().size >= 5)
        assertEquals(6, s.projects.size); assertEquals(6, s.projects.map { it.status }.toSet().size)
        assertEquals(6, s.notices.size); assertEquals(5, s.tasks.size); assertEquals(5, Seed.staff.size)
    }

    @Test fun submitAndTrack() {
        val r = repo(); val ref = submit(r)
        assertEquals("PHU-DEMO-000123", ref)
        assertEquals(Status.SUBMITTED, r.track("phu-demo-000123")!!.status)
        assertNull(r.track("nope"))
        fails { r.submit(Category.WATER, 3, "short", 0f, 0f, null) }
    }

    @Test fun adminLifecycleAndInternalNotes() {
        val r = repo(); val ref = submit(r); val a = Identity.DEPT_OFFICER
        r.updateStatus(a, ref, Status.VERIFIED)
        r.assign(a, ref, Department.WATER, Seed.staff[0].name)
        r.addNote(a, ref, "secret note")
        r.escalate(a, ref)
        r.updateStatus(a, ref, Status.IN_PROGRESS)
        fails { r.reopen(a, ref) }
        r.updateStatus(a, ref, Status.RESOLVED)
        r.reopen(a, ref)
        assertEquals(Status.REOPENED, r.track(ref)!!.status)
        assertTrue(r.track(ref)!!.events.none { it.internal })
        assertTrue(r.state.audit.size > 5)
    }

    @Test fun unauthorisedRolesCannotMutate() {
        val r = repo(); val ref = submit(r)
        fails { r.updateStatus(Identity.RESIDENT, ref, Status.VERIFIED) }
        fails { r.addNote(Identity.RESIDENT, ref, "x") }
        fails { r.assign(Identity.FIELD_SUPERVISOR, ref, Department.WATER, Seed.staff[0].name) }
        fails { r.publishNotice(Identity.DEPT_OFFICER, NoticeType.GENERAL, "t", "b", Priority.NORMAL) }
        fails { r.saveProject(Identity.RESIDENT, r.state.projects[0]) }
    }

    @Test fun roleRouting() {
        assertFalse(Access.canOpen(Identity.RESIDENT, Workspace.RESIDENT, "a_overview"))
        assertFalse(Access.canOpen(Identity.RESIDENT, Workspace.ADMIN, "a_overview"))
        assertFalse(Access.canOpen(Identity.DEPT_OFFICER, Workspace.ADMIN, "r_home"))
        assertFalse(Access.canOpen(null, Workspace.RESIDENT, "r_home"))
        assertTrue(Access.canOpen(Identity.CHIEF_OFFICER, Workspace.ADMIN, "a_overview"))
        Identity.values().forEach {
            val changed = Access.switch(it, Access.defaultWorkspace(it)) != Access.defaultWorkspace(it)
            assertEquals(it == Identity.CHIEF_OFFICER, changed)
        }
    }

    @Test fun projectsAndTasks() {
        val r = repo()
        r.saveProject(Identity.CHIEF_OFFICER, r.state.projects[0].copy(id = 0))
        assertEquals(7, r.publicProjects().size)
        assertTrue(PublicProject::class.java.declaredFields.none { it.name == "internalNote" })
        fails { r.completeTask(Identity.FIELD_SUPERVISOR, 1) }
        (0..2).forEach { r.toggleCheck(Identity.FIELD_SUPERVISOR, 1, it) }
        r.completeTask(Identity.FIELD_SUPERVISOR, 1)
        assertTrue(r.state.tasks[0].done)
    }

    @Test fun savedDataSurvivesRestart() {
        val f = File.createTempFile("demo", ".bin").apply { delete() }
        val ref = submit(Repository(f, day))
        assertNotNull(Repository(f, day).track(ref))
        f.delete()
    }

    @Test fun indianCurrency() {
        assertEquals("₹48,50,000", rupees(4850000)); assertEquals("₹1,25,00,000", rupees(12500000)); assertEquals("₹999", rupees(999))
    }
}
