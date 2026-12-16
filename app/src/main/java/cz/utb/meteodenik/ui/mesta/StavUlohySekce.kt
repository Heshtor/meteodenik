package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkInfo
import androidx.work.WorkManager
import cz.utb.meteodenik.prace.Planovac

/**
 * Context bereme z kompozice (LocalContext.current), NE z ViewModelu.
 * Pravidlo z lekce 08: ViewModel nikdy nedrží Context ani View.
 */
@Composable
fun StavUlohySekce(mesto: String = "Zlín", modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val workManager = remember(context) { WorkManager.getInstance(context) }

    val infa: List<WorkInfo> = workManager
        .getWorkInfosForUniqueWorkFlow(Planovac.JMENO_HISTORIE)
        .collectAsStateWithLifecycle(initialValue = emptyList())
        .value

    val stavText = infa.firstOrNull()?.state?.name ?: "NENAPLÁNOVÁNO"

    Column(modifier = modifier) {
        Text("Stav úlohy: $stavText")
        Row {
            Button(onClick = { Planovac.naplanujHistorii(context, mesto) }) {
                Text("Naplánovat historii")
            }
            Button(onClick = { Planovac.historieHned(context, mesto) }) {
                Text("Hned")
            }
            Button(onClick = { Planovac.zrusHistorii(context) }) { Text("Zrušit") }
        }
    }
}
