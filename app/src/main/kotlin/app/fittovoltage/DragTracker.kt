package app.fittovoltage

import kotlin.math.hypot
import kotlin.math.roundToInt

/** Posição de uma janela na tela, em pixels. */
data class Position(val x: Int, val y: Int)

/**
 * Calcula a posição de uma janela arrastada pelo dedo.
 *
 * A posição vem do deslocamento total desde o toque inicial, medido em coordenadas da tela. Usar o
 * deslocamento entre eventos em coordenadas da própria janela faz o cálculo se realimentar (a
 * janela se move sob o dedo), o que causa tremor e impede a janela de alcançar o dedo.
 */
class DragTracker(private val slopPx: Int) {

    private var startX = 0
    private var startY = 0
    private var downRawX = 0f
    private var downRawY = 0f

    var isDragging = false
        private set

    fun onDown(windowX: Int, windowY: Int, rawX: Float, rawY: Float) {
        startX = windowX
        startY = windowY
        downRawX = rawX
        downRawY = rawY
        isDragging = false
    }

    /** Devolve a nova posição da janela, ou null enquanto o dedo ainda não passou da folga do toque. */
    fun onMove(rawX: Float, rawY: Float): Position? {
        val dx = rawX - downRawX
        val dy = rawY - downRawY
        if (!isDragging && hypot(dx, dy) <= slopPx) {
            return null
        }
        isDragging = true
        return Position(startX + dx.roundToInt(), startY + dy.roundToInt())
    }

    fun onUp() {
        isDragging = false
    }
}
