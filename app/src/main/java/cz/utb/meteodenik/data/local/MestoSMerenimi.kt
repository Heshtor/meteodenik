package cz.utb.meteodenik.data.local

import androidx.room.Embedded
import androidx.room.Relation

/**
 * NENÍ @Entity - je to jen tvar výsledku dotazu.
 * @Embedded  = "rozbal sloupce města sem"
 * @Relation  = "a k nim dohledej řádky z druhé tabulky"
 */
data class MestoSMerenimi(
    @Embedded
    val mesto: MestoEntity,

    @Relation(
        parentColumn = "id",          // sloupec v MestoEntity
        entityColumn = "mesto_id"     // sloupec v ZaznamEntity
    )
    val mereni: List<ZaznamEntity>
)
