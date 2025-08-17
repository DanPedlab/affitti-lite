package it.daniele.affitti.lite.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import it.daniele.affitti.lite.data.Rata
import it.daniele.affitti.lite.data.Repository
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HomeScreen(
    onOpenImmobili: () -> Unit,
    onOpenInquilini: () -> Unit,
    onOpenContratto: () -> Unit,
    vm: HomeVm = viewModel()
) {
    val ui by vm.state.collectAsState()
    Column(Modifier.padding(16.dp)) {
        Text("Affitti Lite", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onOpenImmobili) { Text("Immobili") }
            Button(onClick = onOpenInquilini) { Text("Inquilini") }
            Button(onClick = onOpenContratto) { Text("Nuovo contratto") }
        }
        Spacer(Modifier.height(16.dp))
        Text("Prossime scadenze", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        LazyColumn {
            items(ui.rate) { r ->
                Card(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${r.competenzaMese}/${r.competenzaAnno} - Scade: ${r.scadenza}")
                        Text("Importo: €${r.importo/100}.${(r.importo%100).toString().padStart(2,'0')}")
                        Text("Stato: ${r.stato}")
                    }
                }
            }
        }
    }
}

class HomeVm: ViewModel() {
    data class Ui(val rate: List<Rata> = emptyList())
    private val _state = mutableStateOf(Ui())
    val state: State<Ui> = _state

    @Composable private fun repo() = Repository.get(LocalContext.current)

    @Composable
    private fun load() {
        val r = repo()
        LaunchedEffect(true) {
            val list = r.listProssimeRate()
            _state.value = Ui(list)
        }
    }
}