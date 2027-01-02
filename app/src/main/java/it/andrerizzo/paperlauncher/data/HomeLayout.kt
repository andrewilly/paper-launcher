package it.andrerizzo.paperlauncher.data

/**
 * Dimensioni della griglia della home: capacità in app e numero di app mostrate di default.
 * Puro Kotlin, così è coperto dai test JVM (un bug qui bloccava le fissate a 9 anche in 4×4).
 */
object HomeLayout {

    /** Colonne ammesse: 3 o 4 (coerente con il selettore in Aspetto). */
    fun normalize(raw: Int): Int = raw.coerceIn(3, 4)

    /** Slot totali della griglia: 9 per 3×3, 16 per 4×4. */
    fun slots(rawColumns: Int): Int {
        val cols = normalize(rawColumns)
        return cols * cols
    }

    /** App mostrate quando non ci sono app fissate: due righe piene (6 in 3×3, 8 in 4×4). */
    fun defaultCount(rawColumns: Int): Int = normalize(rawColumns) * 2
}
