package app.fittovoltage

import java.io.IOException

/** Leitura de valores do MCU por código de chamada, sem argumentos. Só consulta, nunca altera o MCU. */
interface McuTransport {
    @Throws(IOException::class)
    fun readInt(code: Int): Int

    @Throws(IOException::class)
    fun readBoolean(code: Int): Boolean

    @Throws(IOException::class)
    fun readString(code: Int): String
}
