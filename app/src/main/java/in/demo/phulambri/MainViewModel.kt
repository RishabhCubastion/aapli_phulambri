package `in`.demo.phulambri

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import `in`.demo.phulambri.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("demo", Context.MODE_PRIVATE)
    private val repo = Repository(File(app.filesDir, "demo_state.bin"))

    var state by mutableStateOf(repo.state); private set
    var marathi by mutableStateOf(prefs.getBoolean("mr", true)); private set
    var identity by mutableStateOf<Identity?>(null); private set
    var workspace by mutableStateOf(Workspace.RESIDENT); private set
    var offline by mutableStateOf(false)
    var message by mutableStateOf<L?>(null)

    fun toggleLanguage() { marathi = !marathi; prefs.edit().putBoolean("mr", marathi).apply() }
    fun signIn(id: Identity) { identity = id; workspace = Access.defaultWorkspace(id) }
    fun logout() { identity = null; workspace = Workspace.RESIDENT }
    fun switchWorkspace() { identity?.let { workspace = Access.switch(it, workspace) } }

    /** Runs a repository change, then refreshes UI state. Returns false and shows a message on failure. */
    fun act(success: L? = null, block: Repository.(Identity) -> Unit): Boolean {
        val id = identity ?: return false
        return try {
            repo.block(id); state = repo.state; message = success; true
        } catch (e: Exception) {
            message = L("ही क्रिया करता आली नाही", "Action not completed: ${e.message}"); false
        }
    }

    fun track(ref: String) = repo.track(ref)

    /** Copies a picked image into private app storage, off the main thread. */
    fun importPhoto(uri: Uri, done: (String?) -> Unit) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                runCatching {
                    val app = getApplication<Application>()
                    val out = File(app.filesDir, "photo_${System.currentTimeMillis()}.jpg")
                    app.contentResolver.openInputStream(uri)!!.use { i -> out.outputStream().use { i.copyTo(it) } }
                    out.path
                }.getOrNull()
            }
            done(path)
        }
    }
}
