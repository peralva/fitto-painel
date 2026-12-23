package app.fittovoltage

/** Monta o texto da tela de diagnóstico a partir das leituras. */
object DiagnosticsFormatter {

    private fun line(reading: SignalReading): String =
        if (reading.ok) {
            "${reading.signal.label}: ${reading.value}"
        } else {
            "${reading.signal.label}: sem leitura (${reading.error})"
        }

    fun format(readings: List<SignalReading>): String = readings.joinToString("\n") { line(it) }

    fun summary(readings: List<SignalReading>): String =
        "Sinais lidos: ${readings.count { it.ok }} de ${readings.size}"
}
