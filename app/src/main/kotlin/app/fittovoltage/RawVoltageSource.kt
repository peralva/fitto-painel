package app.fittovoltage

import java.io.IOException

/** Origem do valor bruto de tensão (na prática, o serviço do MCU; nos testes, um falso). */
fun interface RawVoltageSource {

    @Throws(IOException::class)
    fun readRaw(): Int
}
