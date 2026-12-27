package `in`.demo.phulambri.data

/** Single place that decides which routes an identity may open. */
object Access {
    fun home(w: Workspace) = if (w == Workspace.ADMIN) "a_overview" else "r_home"

    fun defaultWorkspace(id: Identity) = if (id.admin) Workspace.ADMIN else Workspace.RESIDENT

    fun canOpen(id: Identity?, workspace: Workspace, route: String): Boolean = when {
        route == "splash" || route == "signin" -> true
        id == null -> false
        route.startsWith("a_") -> id.admin && workspace == Workspace.ADMIN
        route.startsWith("r_") -> id.resident && workspace == Workspace.RESIDENT
        else -> false
    }

    /** Returns the new workspace, or the unchanged one if the identity is not dual-authorised. */
    fun switch(id: Identity, current: Workspace): Workspace =
        if (!id.canSwitch) current else if (current == Workspace.ADMIN) Workspace.RESIDENT else Workspace.ADMIN
}

/** Indian digit grouping, e.g. 4850000 -> ₹48,50,000 */
fun rupees(v: Long): String {
    val s = v.toString()
    if (s.length <= 3) return "₹$s"
    val head = s.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
    return "₹$head,${s.takeLast(3)}"
}
