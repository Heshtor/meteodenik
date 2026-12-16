package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Vlastní ViewModel, ne další funkce v MestaViewModel: konstruktor MestaViewModel
 * volá test z lekce 12 (MestaViewModel(fake, FakeNastaveni())) a třetí parametr by ho rozbil.
 */
@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {

    private val _stav = MutableStateFlow(HistorieUiState())
    val stav: StateFlow<HistorieUiState> = _stav.asStateFlow()

    fun nactiHistorii(nazevMesta: String = "Zlín") {
        viewModelScope.launch {
            Log.d(TAG, "pred volanim -> ${Thread.currentThread().name}")
            _stav.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                // Žádné withContext tady! Funkce je main-safe a řeší si to sama.
                val hodnoty = zdroj.tydenniHistorie(nazevMesta)
                _stav.update { it.copy(nacitaSe = false, hodnoty = hodnoty) }
            } catch (e: CancellationException) {
                throw e                       // 1) NIKDY nespolknout — jinak se rozpadne
                //    strukturovaná souběžnost
            } catch (e: Exception) {          // 2) až tady chybový stav
                _stav.update {
                    it.copy(nacitaSe = false, chyba = e.message ?: "Neznámá chyba")
                }
            }
            Log.d(TAG, "po volani  -> ${Thread.currentThread().name}")
        }
    }

    companion object {
        const val TAG = "HistorieViewModel"
    }
}
