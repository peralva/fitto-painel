package app.fittovoltage

/** Regras do tamanho do texto do indicador (em sp): limites, passo e valor padrão. */
object TextSizeScale {

    const val MIN_SP = 12
    const val MAX_SP = 72
    const val DEFAULT_SP = 18
    const val STEP_SP = 2

    fun clamp(sizeSp: Int): Int = sizeSp.coerceIn(MIN_SP, MAX_SP)

    fun increase(sizeSp: Int): Int = clamp(clamp(sizeSp) + STEP_SP)

    fun decrease(sizeSp: Int): Int = clamp(clamp(sizeSp) - STEP_SP)
}
