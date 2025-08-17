package it.daniele.affitti.lite.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import it.daniele.affitti.lite.data.Inquilino
import it.daniele.affitti.lite.data.Repository
import kotlinx.coroutines.launch

@Composable
fun InquiliniListScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val repo = remember { Repository.get(ctx) }
    var items by remember { mutableStateOf<List<Inquilino>>(emptyList()) }
    var showForm by remember { mutableStateOf(false) }

    LaunchedEffect(true) { items = repo.listInquilini() }

    if (showForm) {
        InquilinoForm(
            onCancel = { showForm = false },
            onSave = { nome, tel, email ->
                val scope = rememberCoroutineScope()
                scope.launch {
                    repo.addInquilino(nome, tel, email)
                    items = repo.listInquilini()
                    showForm = false
                }
            }
        )
    } else {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Inquilini") }, navigationIcon = { IconButton(onClick = onBack) { Text("<") } }) },
            floatingActionButton = { FloatingActionButton(onClick = { showForm = true }) { Text("+") } }
        ) { pad ->
            LazyColumn(Modifier.padding(pad).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items) { q ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(q.nome, style = MaterialTheme.typography.titleMedium)
                            q.telefono?.let { Text("Tel: $it") }
                            q.email?.let { Text("Email: $it") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InquilinoForm(onCancel: () -> Unit, onSave: (String, String?, String?) -> Unit) {
    var nome by remember { mutableStateOf("") }
    var tel by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("Nuovo inquilino") }) }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome") }, singleLine = true)
            OutlinedTextField(value = tel, onValueChange = { tel = it }, label = { Text("Telefono") }, singleLine = true)
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onCancel) { Text("Annulla") }
                Button(onClick = { onSave(nome, tel.ifBlank { null }, email.ifBlank { null }) }, enabled = nome.isNotBlank()) {
                    Text("Salva")
                }
            }
        }
    }
}