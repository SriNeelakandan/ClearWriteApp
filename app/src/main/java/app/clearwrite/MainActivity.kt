package app.clearwrite
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.*

class WriteModel : ViewModel() {
    var session by mutableStateOf(Session(""))
        private set
    var busy by mutableStateOf(false)
        private set
    var dialect by mutableStateOf("Indian")
    private val history = mutableStateListOf<Session>()
    val canUndo get() = history.isNotEmpty()

    fun edit(text: String) { session = Session(text); history.clear() }
    fun change(next: Session) { history.add(session); session = next }
    fun undo() { session = history.removeAt(history.lastIndex) }
    fun check() = viewModelScope.launch {
        val text = session.text
        val d = dialect
        busy = true
        val found = withContext(Dispatchers.Default) { Engine.check(text, d, emptySet()) }
        if (text == session.text) session = Session(text, found)
        busy = false
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Surface(Modifier.fillMaxSize()) { Write(viewModel()) } } }
    }
}

@Composable
fun Write(m: WriteModel) {
    val clip = LocalClipboardManager.current
    val s = m.session
    LazyColumn(Modifier.safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("ClearWrite", style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(s.text, m::edit, Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 360.dp))
            val words = s.text.split(Regex("\\s+")).count { it.isNotBlank() }
            Text("$words words · ${s.text.length} characters")
            Row {
                listOf("Indian", "British", "American").forEach {
                    FilterChip(m.dialect == it, { m.dialect = it; m.edit(s.text) }, { Text(it) })
                }
            }
            Row {
                TextButton({ clip.getText()?.let { m.edit(s.text + it.text) } }) { Text("Paste") }
                TextButton({ m.edit("") }) { Text("Clear") }
                TextButton({ clip.setText(AnnotatedString(s.text)) }) { Text("Copy") }
            }
            Button({ m.check() }, enabled = !m.busy && s.text.isNotBlank()) {
                Text(if (m.busy) "Checking…" else "Check Writing")
            }
            Row {
                TextButton({ m.change(s.acceptAll()) }, enabled = s.issues.isNotEmpty()) { Text("Accept all") }
                TextButton({ m.undo() }, enabled = m.canUndo) { Text("Undo") }
            }
        }
        items(s.issues) { i ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(if (i.optional) "Optional improvement" else i.kind)
                    Text("${i.original} → ${i.replacement ?: "(no suggestion)"}")
                    Text(i.message)
                    Row {
                        TextButton({ m.change(s.accept(i)) }, enabled = i.replacement != null) { Text("Accept") }
                        TextButton({ m.change(s.ignore(i)) }) { Text("Ignore") }
                    }
                }
            }
        }
    }
}
