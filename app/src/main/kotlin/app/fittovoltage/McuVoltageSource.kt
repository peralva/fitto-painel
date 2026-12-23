package app.fittovoltage

import java.io.IOException

/** Lê a tensão de alimentação medida pelo MCU: IMcuManager.getPowerVoltage(), código 32. */
class McuVoltageSource(private val transport: McuTransport = McuClient()) : RawVoltageSource {

    @Throws(IOException::class)
    override fun readRaw(): Int = transport.readInt(McuSignal.POWER_VOLTAGE.code)
}
