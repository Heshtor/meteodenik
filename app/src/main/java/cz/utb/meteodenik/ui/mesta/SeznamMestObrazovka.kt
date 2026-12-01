package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

// Stavová obálka: jediná funkce, která zná ViewModel.
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    viewModel: MestaViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    SeznamMestObsah(
        stav = stav,
        onMestoKliknuto = { id ->
            viewModel.vyberMesto(id)       // id do SavedStateHandle
            onMestoKliknuto(id)            // a o navigaci rozhodne NavHost
        },
        onPridejMesto = viewModel::pridejMesto
    )
}

// Bezstavový obsah: dostane hotový stav a lambdy, ViewModel nezná.
@Composable
private fun SeznamMestObsah(
    stav: MestaUiState,
    onMestoKliknuto: (Int) -> Unit,
    onPridejMesto: (String) -> Unit
) {
    // Rozepsaný text NENÍ ve ViewModelu záměrně: je to stav jednoho prvku UI,
    // žádná business logika s ním nepracuje, a rememberSaveable ho udrží
    // přes rotaci i smrt procesu za nulovou cenu.
    var rozepsanyNazev by rememberSaveable { mutableStateOf("") }

    Scaffold { insety ->
        Column(
            modifier = Modifier
                .padding(insety)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.seznam_titulek),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = rozepsanyNazev,
                    onValueChange = { novaHodnota -> rozepsanyNazev = novaHodnota },
                    label = { Text(stringResource(R.string.nove_mesto)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        onPridejMesto(rozepsanyNazev)
                        rozepsanyNazev = ""
                    },
                    enabled = rozepsanyNazev.isNotBlank()
                ) {
                    Text(stringResource(R.string.pridat))
                }
            }

            LazyColumn(modifier = Modifier.padding(top = 12.dp)) {
                items(items = stav.mesta, key = { mesto -> mesto.id }) { mesto ->
                    RadekMesta(
                        mesto = mesto,
                        vybrane = mesto.id == stav.vybraneMestoId,
                        onKlik = { onMestoKliknuto(mesto.id) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun RadekMesta(
    mesto: Mesto,
    vybrane: Boolean,
    onKlik: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKlik),
        // vybrané město dostane rámeček v barvě tématu
        border = if (vybrane) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = mesto.nazev,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = if (mesto.teplotaC != null) {
                    stringResource(R.string.teplota_format, mesto.teplotaC)
                } else {
                    stringResource(R.string.teplota_chybi)
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SeznamMestNahled() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(
                mesta = listOf(
                    Mesto(1, "Zlín", 21.4),
                    Mesto(2, "Brno", 23.1),
                    Mesto(3, "Nové Mesto", null)
                ),
                vybraneMestoId = 2
            ),
            onMestoKliknuto = {},
            onPridejMesto = {}
        )
    }
}
