package app.fittopainel

/** Versões no formato "2.1.0", com ou sem o "v" das tags do GitHub. */
object Version {

    private val FORMAT = Regex("""v?(\d{1,9}(?:\.\d{1,9})*)""")

    private fun parts(version: String): List<Int>? =
        FORMAT.matchEntire(version.trim())?.groupValues?.get(1)?.split('.')?.map { it.toInt() }

    /** Compara número a número; um formato não reconhecido nunca conta como versão nova. */
    fun isNewer(candidate: String, current: String): Boolean {
        val new = parts(candidate) ?: return false
        val old = parts(current) ?: return false
        for (index in 0 until maxOf(new.size, old.size)) {
            val difference = new.getOrElse(index) { 0 }.compareTo(old.getOrElse(index) { 0 })
            if (difference != 0) {
                return difference > 0
            }
        }
        return false
    }
}
