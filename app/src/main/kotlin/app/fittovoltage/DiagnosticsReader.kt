package app.fittovoltage

import java.io.IOException

/** Lê todos os sinais do MCU; a falha de um sinal não impede a leitura dos demais. */
class DiagnosticsReader(private val transport: McuTransport) {

    private fun describe(signal: McuSignal): String = when (signal.kind) {
        SignalKind.FLAG -> signal.describeFlag(transport.readBoolean(signal.code))
        SignalKind.NUMBER -> signal.describeNumber(transport.readInt(signal.code))
        SignalKind.TEXT -> transport.readString(signal.code).ifEmpty { "(vazio)" }
    }

    private fun readOne(signal: McuSignal): SignalReading {
        try {
            return SignalReading.success(signal, describe(signal))
        } catch (e: IOException) {
            return SignalReading.failure(signal, e.message ?: e.toString())
        } catch (e: RuntimeException) {
            return SignalReading.failure(signal, e.toString())
        }
    }

    fun readAll(): List<SignalReading> = McuSignal.values().map { readOne(it) }
}
