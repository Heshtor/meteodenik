package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val mesto: Mesto? = null,
    val pocasi: MeteoZaznam? = null      // null = data zatím nejsou (nebo se nepovedla)
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val argumenty: Detail = savedStateHandle.toRoute()

    // Dočasně přes singleton, stejně jako v MestaViewModel. V lekci 12 to udělá Hilt.
    private val repository: MeteoRepository = Repozitare.meteo

    private val _uiState = MutableStateFlow(
        DetailUiState(mesto = MestaZdroj.podleId(argumenty.mestoId))
    )
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        val mesto = _uiState.value.mesto
        if (mesto != null) {
            viewModelScope.launch {
                // Obvykle odpoví in-memory cache Repository; po smrti procesu jde na síť.
                val vysledek = repository.aktualniPocasi(mesto)
                if (vysledek is VysledekSite.Uspech) {
                    _uiState.update { it.copy(pocasi = vysledek.data) }
                }
            }
        }
    }
}
