package it.andrerizzo.paperlauncher.updates

/** Confronto di versioni "X.Y.Z" (eventuale prefisso "v" ignorato). Puro Kotlin, testato in JVM. */
object VersionCompare {

    fun parse(version: String): List<Int> =
        version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .split('.', '-', ' ')
            .mapNotNull { it.toIntOrNull() }

    /** true se [remote] è più recente di [current]; confronto numerico segmento per segmento. */
    fun isNewer(remote: String, current: String): Boolean {
        val r = parse(remote)
        val c = parse(current)
        val n = maxOf(r.size, c.size)
        for (i in 0 until n) {
            val a = r.getOrElse(i) { 0 }
            val b = c.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return false
    }
}
