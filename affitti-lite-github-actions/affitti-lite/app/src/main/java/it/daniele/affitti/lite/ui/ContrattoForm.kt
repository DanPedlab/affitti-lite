package it.daniele.affitti.lite.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import it.daniele.affitti.lite.data.*
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContrattoFormScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val repo = remember { Repository.get(ctx) }
    var immobili by remember { mutableStateOf<List<Immobile>>(emptyList()) }
    var inquilini by remember { mutableStateOf<List<Inquilino>>(emptyList()) }
    var selectedImmobile by remember { mutableStateOf<Immobile?>(null) }
    var selectedInquilino by remember { mutableStateOf<Inquilino?>(null) }

    var inizio by remember { mutableStateOf("") } // yyyy-mm-dd
    var fine by remember { mutableStateOf("") }
    var canone by remember { mutableStateOf("") }
    var giorno by remember { mutableStateOf("1") }

    LaunchedEffect(true) {
        immobili = repo.listImmobili()
        inquilini = repo.listInquilini()
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Nuovo contratto") }, navigationIcon = { IconButton(onClick = onBack) { Text("<") } }) }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

            var immExp by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = immExp, onExpandedChange = { immExp = !immExp }) {
                OutlinedTextField(
                    value = selectedImmobile?.nome ?: "",
                    onValueChange = {},
                    label = { Text("Immobile") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().menuAnchor().clickable { immExp = true }
                )
                ExposedDropdownMenu(expanded = immExp, onDismissRequest = { immExp = false }) {
                    immobili.forEach { imm ->
                        DropdownMenuItem(text = { Text(imm.nome) }, onClick = { selectedImmobile = imm; immExp = false })
                    }
                }
            }

            var inqExp by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = inqExp, onExpandedChange = { inqExp = !inqExp }) {
                OutlinedTextField(
                    value = selectedInquilino?.nome ?: "",
                    onValueChange = {},
                    label = { Text("Inquilino") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().menuAnchor().clickable { inqExp = true }
                )
                ExposedDropdownMenu(expanded = inqExp, onDismissRequest = { inqExp = false }) {
                    inquilini.forEach { q ->
                        DropdownMenuItem(text = { Text(q.nome) }, onClick = { selectedInquilino = q; inqExp = false })
                    }
                }
            }

            OutlinedTextField(value = inizio, onValueChange = { inizio = it }, label = { Text("Data inizio (YYYY-MM-DD)") })
            OutlinedTextField(value = fine, onValueChange = { fine = it }, label = { Text("Data fine (opzionale)") })
            OutlinedTextField(value = canone, onValueChange = { canone = it }, label = { Text("Canone mensile (€)") })
            OutlinedTextField(value = giorno, onValueChange = { giorno = it }, label = { Text("Giorno scadenza (1-28)") })

            val scope = rememberCoroutineScope()
            Button(
                onClick = {
                    val imm = selectedImmobile
                    val inq = selectedInquilino
                    if (imm != null && inq != null && inizio.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) && canone.isNotBlank()) {
                        val inizioLd = LocalDate.parse(inizio)
                        val fineLd = if (fine.isNotBlank()) LocalDate.parse(fine) else null
                        val cents = (canone.replace(",", ".").toDouble() * 100).toLong()
                        val g = giorno.toIntOrNull() ?: 1
                        scope.launch {
                            repo.creaContratto(imm, inq, inizioLd, fineLd, cents, g)
                            onBack()
                        }
                    }
                },
                enabled = selectedImmobile != null && selectedInquilino != null && inizio.isNotBlank() && canone.isNotBlank()
            ) { Text("Crea contratto") }
        }
    }
}