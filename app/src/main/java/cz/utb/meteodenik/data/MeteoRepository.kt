package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow

interface MeteoRepository {

    /** ČTENÍ: živý pohled do databáze. Nikdy nevolá síť. */
    fun sledujMesta(): Flow<List<MestoSPocasim>>

    /** OBNOVA: zavolá síť a výsledek ZAPÍŠE do databáze.
     *  Vrací null při úspěchu, jinak důvod selhání. Data nevrací - ta přijdou Flow-em. */
    suspend fun obnovPocasi(vynutit: Boolean = false): DuvodSelhani?

    suspend fun pridejMesto(nalezene: NalezeneMesto)
    suspend fun smazMesto(mesto: Mesto)
    suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>>
}
