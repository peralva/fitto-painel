package app.fittopainel

/** Percebe o momento em que a internet passa a estar disponível. */
class InternetState {

    private var available = false

    /** Verdadeiro só na mudança de sem internet para com internet, não a cada aviso da rede. */
    fun becameAvailable(validated: Boolean): Boolean {
        val changed = validated && !available
        available = validated
        return changed
    }

    fun lost() {
        available = false
    }
}
