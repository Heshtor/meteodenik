package cz.utb.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

/**
 * Worker si vytváří WorkManager (klidně po restartu telefonu), ne vy. Díky @HiltWorker
 * ho vytvoří přes HiltWorkerFactory z MeteoAplikace: Context a WorkerParameters
 * (@Assisted) dodá WorkManager, HistorieZdroj z cvičení 9.1 dodá Hilt.
 *
 * doWork() běží podle dokumentace na Dispatchers.Default (NE na Executoru
 * z Configuration). Blokující práci proto pošlete přes withContext — u nás
 * to za nás dělá HistorieZdroj, protože je main-safe.
 */
@HiltWorker
class HistorieWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parametry: WorkerParameters,
    private val zdroj: HistorieZdroj
) : CoroutineWorker(context, parametry) {

    override suspend fun doWork(): Result {
        val mesto = inputData.getString(KLIC_MESTO) ?: return Result.failure(
            workDataOf(KLIC_CHYBA to "Chybí vstupní parametr $KLIC_MESTO")
        )
        return try {
            val hodnoty = zdroj.tydenniHistorie(mesto)
            Log.i(
                TAG, "Aktualizováno $mesto: ${hodnoty.size} dnů, " +
                        "průměr %.1f °C".format(hodnoty.average())
            )
            Result.success(
                workDataOf(
                    KLIC_POCET_DNU to hodnoty.size,
                    KLIC_PRUMER to hodnoty.average()
                )
            )
        } catch (e: CancellationException) {
            throw e                               // zrušení úlohy (Cancel, ztráta podmínek)
        } catch (e: Exception) {
            Log.w(TAG, "Pokus ${runAttemptCount + 1} selhal: ${e.message}")
            if (runAttemptCount < MAX_OPAKOVANI) Result.retry()   // pokusy 0–2 retry, 4. failure
            else Result.failure(workDataOf(KLIC_CHYBA to (e.message ?: "chyba")))
        }
    }

    companion object {
        const val TAG = "HistorieWorker"
        const val MAX_OPAKOVANI = 3                // stejně jako zadání: runAttemptCount < 3
        const val KLIC_MESTO = "mesto"
        const val KLIC_POCET_DNU = "pocetDnu"
        const val KLIC_PRUMER = "prumer"
        const val KLIC_CHYBA = "chyba"
    }
}
