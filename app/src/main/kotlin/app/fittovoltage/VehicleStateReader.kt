package app.fittovoltage

import java.io.IOException

/** Lê ACC e ré do MCU; a falha de uma leitura não afeta a outra. */
class VehicleStateReader(private val transport: McuTransport) {

    private fun readFlag(signal: McuSignal): Boolean? {
        try {
            return transport.readBoolean(signal.code)
        } catch (e: IOException) {
            return null
        } catch (e: RuntimeException) {
            return null
        }
    }

    fun read(): VehicleState =
        VehicleState(readFlag(McuSignal.ACC_ON), readFlag(McuSignal.REVERSE_ON))
}
