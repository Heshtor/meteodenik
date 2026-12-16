package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.mesta.popisId
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val FORMAT_CASU: DateTimeFormatter = DateTimeFormatter.ofPattern("d. M. yyyy H:mm")

@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    DetailObsah(mesto = stav.mesto, pocasi = stav.pocasi, onZpet = onZpet)
}

@Composable
private fun DetailObsah(
    mesto: Mesto?,
    pocasi: MeteoZaznam?,
    onZpet: () -> Unit
) {
    Scaffold { insety ->
        Column(
            modifier = Modifier
                .padding(insety)
                .padding(16.dp)
        ) {
            Text(
                text = mesto?.nazev ?: stringResource(R.string.mesto_nezname),
                style = MaterialTheme.typography.headlineMedium
            )
            if (pocasi == null) {
                Text(
                    text = stringResource(R.string.teplota_chybi),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            } else {
                Text(
                    text = stringResource(R.string.teplota_format, pocasi.teplotaC) +
                            " · " + stringResource(pocasi.stav.popisId()),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(stringResource(R.string.detail_vlhkost, pocasi.vlhkostProcent))
                Text(stringResource(R.string.detail_vitr, pocasi.rychlostVetruKmH))
                Text(stringResource(R.string.detail_cas_mereni, pocasi.cas.format(FORMAT_CASU)))
            }
            Button(
                onClick = onZpet,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Text(stringResource(R.string.zpet))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailNahled() {
    MeteoDenikTheme {
        DetailObsah(
            mesto = Mesto(1, "Zlín", 49.2265, 17.6683),
            pocasi = MeteoZaznam(
                cas = LocalDateTime.of(2026, 9, 22, 14, 0),
                teplotaC = 21.4,
                vlhkostProcent = 55,
                rychlostVetruKmH = 12.0,
                stav = StavPocasi.POLOJASNO
            ),
            onZpet = {}
        )
    }
}

@Preview(showBackground = true, name = "Neznámé město")
@Composable
private fun DetailNahledPrazdny() {
    MeteoDenikTheme {
        DetailObsah(mesto = null, pocasi = null, onZpet = {})
    }
}
