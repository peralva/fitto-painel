package app.fittopainel

import java.io.IOException

/** Lê ACC, ré e luzes do MCU; a falha de uma leitura não afeta as outras. */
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
        VehicleState(
            accOn = readFlag(McuSignal.ACC_ON),
            reverseOn = readFlag(McuSignal.REVERSE_ON),
            lightsOn = readFlag(McuSignal.LIGHT_ON),
        )
}
