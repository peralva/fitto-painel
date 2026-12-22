package app.fittovoltage

import java.io.IOException

/** Resultado imutável de uma leitura de tensão. */
class Reading private constructor(
    val ok: Boolean,
    val raw: Int,
    val volts: Double,
    val error: String?,
) {

    fun label(): String = VoltageParser.format(volts)

    fun level(): VoltageLevel = VoltageParser.levelOf(volts)

    /** Verdadeiro se as duas leituras produzem o mesmo texto e a mesma cor no indicador. */
    fun sameDisplayAs(other: Reading?): Boolean =
        other != null && label() == other.label() && level() == other.level()

    companion object {

        fun success(raw: Int): Reading {
            val volts = VoltageParser.toVolts(raw)
            if (volts.isNaN()) {
                return Reading(false, raw, volts, "Valor bruto fora do intervalo plausível: $raw")
            }
            return Reading(true, raw, volts, null)
        }

        fun failure(error: String?): Reading = Reading(false, 0, Double.NaN, error)

        /** Lê a fonte e converte qualquer falha em um [Reading] de erro. */
        fun read(source: RawVoltageSource): Reading {
            return try {
                success(source.readRaw())
            } catch (e: IOException) {
                failure(e.message)
            } catch (e: RuntimeException) {
                failure("${e.javaClass.simpleName}: ${e.message}")
            }
        }
    }
}
