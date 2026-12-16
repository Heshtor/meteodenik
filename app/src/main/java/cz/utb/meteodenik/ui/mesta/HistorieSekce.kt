package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HistorieSekce(
    modifier: Modifier = Modifier,
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()

    Column(modifier = modifier) {
        Button(onClick = { viewModel.nactiHistorii() }, enabled = !stav.nacitaSe) {
            Text(if (stav.nacitaSe) "Načítám…" else "Načti historii")
        }
        Spacer(Modifier.height(8.dp))
        when {
            stav.nacitaSe -> CircularProgressIndicator()
            stav.chyba != null -> Text(
                text = "Chyba: ${stav.chyba}",
                color = MaterialTheme.colorScheme.error
            )

            stav.hodnoty.isNotEmpty() -> stav.hodnoty.forEachIndexed { den, teplota ->
                Text("Den ${den + 1}: %.1f °C".format(teplota))
            }
        }
    }
}
