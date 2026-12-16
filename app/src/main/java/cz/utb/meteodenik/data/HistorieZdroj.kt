package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random

/**
 * Dispatcher je PARAMETR, ne konstanta v těle. Google: "Don't hardcode Dispatchers
 * when creating new coroutines or calling withContext." V aplikaci ho dodá Hilt
 * (DispatcherModul), v testu mu podstrčíte StandardTestDispatcher.
 */
class HistorieZdroj @Inject constructor(
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {

    /**
     * Main-safe: smíte ji zavolat i z hlavního vlákna. Přepnutí kontextu je ODPOVĚDNOSTÍ
     * této funkce, protože blokující kód je uvnitř ní.
     *
     * Thread.sleep tu ZŮSTÁVÁ záměrně — zastupuje blokující knihovnu třetí strany
     * (JDBC ovladač, cizí SDK), kterou v praxi přepsat nemůžete.
     */
    suspend fun tydenniHistorie(nazevMesta: String): List<Double> = withContext(ioDispatcher) {
        Log.d(
            TAG,
            "tydenniHistorie($nazevMesta) uvnitr withContext -> ${Thread.currentThread().name}"
        )
        Thread.sleep(2000)
        if (Random.nextInt(4) == 0) error("Historie není k dispozici")
        List(7) { Random.nextDouble(-5.0, 28.0) }
    }

    companion object {
        const val TAG = "HistorieZdroj"
    }
}
