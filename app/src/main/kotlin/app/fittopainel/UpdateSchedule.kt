package app.fittopainel

/** Quando o serviço volta a procurar atualização. */
object UpdateSchedule {

    /** Primeira procura caso o aviso de internet disponível não chegue. */
    const val FALLBACK_DELAY_MS = 60_000L
    const val SUCCESS_DELAY_MS = 6 * 60 * 60_000L
    private const val RETRY_DELAY_MS = 60_000L
    private const val MAX_RETRY_DELAY_MS = 30 * 60_000L

    /** Sem falhas, espera o intervalo normal; a cada falha seguida, dobra a espera até o limite. */
    fun nextDelayMs(consecutiveFailures: Int): Long {
        if (consecutiveFailures <= 0) {
            return SUCCESS_DELAY_MS
        }
        val doublings = minOf(consecutiveFailures - 1, 10)
        return minOf(RETRY_DELAY_MS shl doublings, MAX_RETRY_DELAY_MS)
    }
}
