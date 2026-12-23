package app.fittovoltage

/** Resultado da leitura de um sinal: o texto do valor ou o erro, nunca os dois. */
class SignalReading private constructor(
    val signal: McuSignal,
    val value: String?,
    val error: String?,
) {
    val ok: Boolean get() = error == null

    companion object {
        fun success(signal: McuSignal, value: String): SignalReading = SignalReading(signal, value, null)

        fun failure(signal: McuSignal, error: String): SignalReading = SignalReading(signal, null, error)
    }
}
