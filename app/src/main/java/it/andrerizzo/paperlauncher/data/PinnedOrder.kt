package it.andrerizzo.paperlauncher.data

/**
 * Operazioni pure sull'ordine delle app fissate in home.
 * L'ordine è una lista di package name persistita com'è (la posizione è l'indice).
 */
object PinnedOrder {

    /** Aggiunge in coda se assente, rimuove se presente. */
    fun withToggle(order: List<String>, packageName: String): List<String> =
        if (packageName in order) order - packageName else order + packageName

    /**
     * Sposta [packageName] di [delta] posizioni (negativo = a sinistra, positivo = a destra),
     * fermandosi ai bordi. Se il package non è in lista restituisce la lista invariata.
     */
    fun move(order: List<String>, packageName: String, delta: Int): List<String> {
        val from = order.indexOf(packageName)
        if (from < 0 || delta == 0) return order
        val to = (from + delta).coerceIn(0, order.lastIndex)
        if (to == from) return order
        val out = order.toMutableList()
        val item = out.removeAt(from)
        out.add(to, item)
        return out
    }
}
