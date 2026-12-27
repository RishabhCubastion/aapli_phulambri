package `in`.demo.phulambri.ui

import android.widget.Toast
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import `in`.demo.phulambri.MainViewModel
import `in`.demo.phulambri.data.Access
import `in`.demo.phulambri.data.L

private data class Tab(val route: String, val label: L, val icon: ImageVector)

private val residentTabs = listOf(Tab("r_home", L("मुख्य", "Home"), Icons.Filled.Home), Tab("r_services", L("सेवा", "Services"), Icons.Filled.Apps),
    Tab("r_works", L("कामे", "Works"), Icons.Filled.Construction), Tab("r_help", L("मदत", "Help"), Icons.AutoMirrored.Filled.HelpOutline),
    Tab("r_profile", L("प्रोफाइल", "Profile"), Icons.Filled.Person))
private val adminTabs = listOf(Tab("a_overview", L("आढावा", "Overview"), Icons.Filled.Dashboard), Tab("a_grievances", L("तक्रारी", "Grievances"), Icons.Filled.ReportProblem),
    Tab("a_projects", L("प्रकल्प", "Projects"), Icons.Filled.Construction), Tab("a_tasks", L("कार्ये", "Tasks"), Icons.Filled.Assignment),
    Tab("a_more", L("अधिक", "More"), Icons.Filled.MoreHoriz))

class Nav(val vm: MainViewModel, private val c: NavHostController) {
    fun go(route: String) = c.navigate(route) { launchSingleTop = true }
    fun back() { c.popBackStack() }
    fun isCurrent(entry: NavBackStackEntry) = c.currentBackStackEntry?.id == entry.id
    /** Clears the back stack, so Back never returns into a previous workspace or session. */
    fun reset(route: String) = c.navigate(route) { popUpTo(c.graph.id) { inclusive = true } }
    fun tab(route: String, home: String) = c.navigate(route) { popUpTo(home) { inclusive = route == home }; launchSingleTop = true }
    fun switch() { vm.switchWorkspace(); reset(Access.home(vm.workspace)) }
    fun logout() { vm.logout(); reset("signin") }
}

@Composable fun AppRoot(vm: MainViewModel) = AppTheme {
    CompositionLocalProvider(LocalMarathi provides vm.marathi) {
        val controller = rememberNavController()
        val nav = remember(controller) { Nav(vm, controller) }
        val route = controller.currentBackStackEntryAsState().value?.destination?.route ?: "splash"
        val tabs = if (route.startsWith("a_")) adminTabs else residentTabs

        val context = LocalContext.current
        val msg = vm.message?.s()
        LaunchedEffect(msg) { if (msg != null) { Toast.makeText(context, msg, Toast.LENGTH_LONG).show(); vm.message = null } }

        Scaffold(bottomBar = {
            if (tabs.any { it.route == route }) NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(selected = route == tab.route, onClick = { nav.tab(tab.route, tabs[0].route) },
                        icon = { Icon(tab.icon, tab.label.s()) }, label = { Text(tab.label.s(), maxLines = 1) })
                }
            }
        }) { pad ->
            NavHost(controller, "splash", Modifier.padding(bottom = pad.calculateBottomPadding()),
                enterTransition = { fadeIn(tween(180)) }, exitTransition = { fadeOut(tween(150)) }) {
                screen(nav, "splash") { Splash(nav) }
                screen(nav, "signin") { SignIn(nav) }
                screen(nav, "r_home") { ResidentHome(nav) }
                screen(nav, "r_services") { Services(nav) }
                screen(nav, "r_service/{id}") { ServiceDetail(nav, it.int("id")) }
                screen(nav, "r_works") { Works(nav) }
                screen(nav, "r_work/{id}") { WorkDetail(nav, it.int("id")) }
                screen(nav, "r_help") { Help(nav) }
                screen(nav, "r_profile") { Profile(nav) }
                screen(nav, "r_complaint") { ComplaintForm(nav) }
                screen(nav, "r_track/{ref}") { Track(nav, it.arguments?.getString("ref").orEmpty()) }
                screen(nav, "r_notices") { Notices(nav) }
                screen(nav, "a_overview") { Overview(nav) }
                screen(nav, "a_grievances") { Grievances(nav) }
                screen(nav, "a_grievance/{ref}") { GrievanceDetail(nav, it.arguments?.getString("ref").orEmpty()) }
                screen(nav, "a_projects") { Projects(nav) }
                screen(nav, "a_project/{id}") { ProjectDetail(nav, it.int("id")) }
                screen(nav, "a_edit/{id}") { ProjectEdit(nav, it.int("id")) }
                screen(nav, "a_preview/{id}") { PublicPreview(nav, it.int("id")) }
                screen(nav, "a_tasks") { Tasks(nav) }
                screen(nav, "a_task/{id}") { TaskDetail(nav, it.int("id")) }
                screen(nav, "a_more") { More(nav) }
                screen(nav, "a_notices") { NoticeComposer(nav) }
                screen(nav, "a_reports") { Reports(nav) }
                screen(nav, "a_staff") { Staff(nav) }
                screen(nav, "a_audit") { Audit(nav) }
                screen(nav, "a_settings") { Settings(nav) }
            }
        }
    }
}

private fun NavBackStackEntry.int(key: String) = arguments?.getString(key)?.toIntOrNull() ?: -1

/** Every destination passes through the role guard before any data is composed. */
private fun androidx.navigation.NavGraphBuilder.screen(nav: Nav, route: String, content: @Composable (NavBackStackEntry) -> Unit) =
    composable(route) { entry ->
        val allowed = Access.canOpen(nav.vm.identity, nav.vm.workspace, route.substringBefore('/'))
        // A screen that is animating out after a workspace switch must not redirect.
        if (allowed) content(entry) else LaunchedEffect(Unit) { if (nav.isCurrent(entry)) nav.reset("signin") }
    }

/** Standard page wired to the view model. */
@Composable fun Screen(nav: Nav, title: String, back: Boolean = false, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) =
    Page(title, if (back) ({ nav.back() }) else null, nav.vm::toggleLanguage, nav.vm.offline,
        admin = nav.vm.identity != null && nav.vm.workspace == `in`.demo.phulambri.data.Workspace.ADMIN, content = content)
