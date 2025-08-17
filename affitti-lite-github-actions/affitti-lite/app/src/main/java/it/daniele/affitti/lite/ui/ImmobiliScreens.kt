package it.daniele.affitti.lite.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import it.daniele.affitti.lite.data.Immobile
import it.daniele.affitti.lite.data.Repository
import kotlinx.coroutines.launch

@Composable
fun ImmobiliListScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val repo = remember { Repository.get(ctx) }
    var items by remember { mutableStateOf<List<Immobile>>(emptyList()) }
    var showForm by remember { mutableStateOf(false) }

    LaunchedEffect(true) { items = repo.listImmobili() }

    if (showForm) {
        ImmobileForm(
            onCancel = { showForm = false },
            onSave = { nome, indirizzo, note, foto ->
                val scope = rememberCoroutineScope()
                scope.launch {
                    repo.addImmobile(nome, indirizzo, note, foto)
                    items = repo.listImmobili()
                    showForm = false
                }
            }
        )
    } else {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Immobili") }, navigationIcon = { IconButton(onClick = onBack) { Text("<") } }) },
            floatingActionButton = { FloatingActionButton(onClick = { showForm = true }) { Text("+") } }
        ) { pad ->
            LazyColumn(Modifier.padding(pad).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items) { imm ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (imm.fotoPath != null) {
                                AsyncImage(model = imm.fotoPath, contentDescription = imm.nome, modifier = Modifier.size(64.dp), contentScale = ContentScale.Crop)
                                Spacer(Modifier.width(12.dp))
                            }
                            Column {
                                Text(imm.nome, style = MaterialTheme.typography.titleMedium)
                                imm.indirizzo?.let { Text(it) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ImmobileForm(onCancel: () -> Unit, onSave: (String, String?, String?, String?) -> Unit) {
    var nome by remember { mutableStateOf("") }
    var indirizzo by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var fotoUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> fotoUri = uri }

    Scaffold(topBar = { TopAppBar(title = { Text("Nuovo immobile") }) }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome") }, singleLine = true)
            OutlinedTextField(value = indirizzo, onValueChange = { indirizzo = it }, label = { Text("Indirizzo") })
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { launcher.launch("image/*") }) { Text("Seleziona foto") }
                if (fotoUri != null) Text("Foto selezionata")
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onCancel) { Text("Annulla") }
                Button(onClick = { onSave(nome, indirizzo.ifBlank { null }, note.ifBlank { null }, fotoUri?.toString()) }, enabled = nome.isNotBlank()) {
                    Text("Salva")
                }
            }
        }
    }
}