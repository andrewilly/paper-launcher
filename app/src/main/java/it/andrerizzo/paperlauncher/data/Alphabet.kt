package it.andrerizzo.paperlauncher.data

/**
 * Funzioni pure per l'ordinamento alfabetico: nessuna dipendenza Android,
 * così sono coperte dai test JVM (`./gradlew testDebugUnitTest`).
 */
object Alphabet {

    /** Lettera di sezione per un'etichetta app: 'A'..'Z' oppure '#' per cifre/simboli/altri alfabeti. */
    fun sectionOf(label: String): Char {
        val first = label.firstOrNull { it.isLetterOrDigit() } ?: return '#'
        val upper = first.uppercaseChar()
        return if (upper in 'A'..'Z') upper else '#'
    }

    /**
     * Costruisce l'indice laterale A–Z: coppie (lettera, indice della prima app di quella sezione).
     * Presuppone che le sezioni siano già in ordine alfabetico, come garantisce AppRepository.
     */
    fun buildIndex(sections: List<Char>): List<Pair<Char, Int>> {
        val out = ArrayList<Pair<Char, Int>>()
        sections.forEachIndexed { index, letter ->
            if (out.isEmpty() || out.last().first != letter) out.add(letter to index)
        }
        return out
    }

    /** Ricerca Instant senza distinzione di maiuscole; query vuota accetta tutto. */
    fun matchesQuery(label: String, query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        return label.contains(q, ignoreCase = true)
    }
}
