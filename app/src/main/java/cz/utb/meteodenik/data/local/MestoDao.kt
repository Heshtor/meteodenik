package cz.utb.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MestoDao {

    /** ČTENÍ = Flow. Room sám znovu vystřelí novou hodnotu po každé změně tabulek. */
    @Transaction
    @Query("SELECT * FROM mesta ORDER BY nazev")
    fun sledujMestaSMerenimi(): Flow<List<MestoSMerenimi>>

    /** Jednorázové čtení (např. při obnově v Repository nebo v testu) = suspend. */
    @Query("SELECT * FROM mesta ORDER BY nazev")
    suspend fun nactiMesta(): List<MestoEntity>

    /** ZÁPIS = suspend. IGNORE: pokus o duplicitní název tiše nic neudělá. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozMesto(mesto: MestoEntity): Long

    /** Upsert = vlož, nebo přepiš, pokud už řádek s tímto klíčem existuje. */
    @Upsert
    suspend fun ulozZaznam(zaznam: ZaznamEntity)

    @Delete
    suspend fun smazMesto(mesto: MestoEntity)

    @Query("DELETE FROM zaznamy WHERE zmereno_v < :hranice")
    suspend fun smazStarsiNez(hranice: String): Int
}
