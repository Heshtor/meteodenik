package cz.utb.meteodenik.data.local

import androidx.room.TypeConverter
import java.time.LocalDateTime

class Prevodniky {

    /** Ukládáme jako ISO-8601 text: "2026-08-31T14:05:00".
     *  Tento formát se lexikograficky řadí stejně jako chronologicky,
     *  takže ORDER BY zmereno_v funguje správně i nad textem. */
    @TypeConverter
    fun casNaText(cas: LocalDateTime?): String? = cas?.toString()

    @TypeConverter
    fun textNaCas(text: String?): LocalDateTime? = text?.let(LocalDateTime::parse)
}
