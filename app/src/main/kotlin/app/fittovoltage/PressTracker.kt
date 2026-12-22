package app.fittovoltage

/** Resultado de soltar o dedo: um toque simples ou nada (arrasto, segurar, ou gesto cancelado). */
enum class PressResult {
    NONE,
    TAP,
}

/**
 * Decide se um gesto no indicador é um toque simples ou um segurar.
 *
 * É um toque quando o dedo é solto sem ter arrastado e antes de o tempo de segurar ser atingido.
 * Segurar dispara uma única vez, no fim do tempo, e só se o dedo não tiver arrastado.
 */
class PressTracker {

    private var pressed = false
    private var moved = false
    private var longPressed = false

    fun onDown() {
        pressed = true
        moved = false
        longPressed = false
    }

    /** Chamado quando o dedo passa da folga do toque e o gesto vira um arrasto. */
    fun onMoveBeyondSlop() {
        moved = true
    }

    /** Chamado quando o tempo de segurar termina. Devolve true se o segurar deve disparar agora. */
    fun onLongPressTimeout(): Boolean {
        if (!pressed || moved || longPressed) {
            return false
        }
        longPressed = true
        return true
    }

    fun onUp(): PressResult {
        val isTap = pressed && !moved && !longPressed
        pressed = false
        return if (isTap) PressResult.TAP else PressResult.NONE
    }

    fun onCancel() {
        pressed = false
    }

    companion object {
        /** Tempo que o usuário precisa segurar para abrir a tela de configurações. */
        const val LONG_PRESS_MS = 1000L
    }
}
