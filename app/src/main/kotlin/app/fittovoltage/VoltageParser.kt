package app.fittovoltage

import java.util.Locale

/**
 * Converte o valor bruto devolvido por IMcuManager.getPowerVoltage() em volts.
 *
 * O firmware não documenta a unidade do inteiro (0,1 V, 0,01 V ou mV). Como uma bateria de
 * 12/24 V fica entre 6 e 36 V, os três intervalos possíveis (60-360, 600-3600 e 6000-36000)
 * não se sobrepõem, então a unidade pode ser deduzida sem ambiguidade pela magnitude.
 */
object VoltageParser {

    const val MIN_VOLTS = 6.0
    const val MAX_VOLTS = 36.0

    /** Abaixo disso a bateria está fraca (motor desligado ou carga baixa). */
    const val LOW_THRESHOLD_VOLTS = 11.8

    /** Acima disso o alternador/regulador está em sobretensão. */
    const val HIGH_THRESHOLD_VOLTS = 15.0

    private val DIVISORS = doubleArrayOf(10.0, 100.0, 1000.0)

    /** Devolve a tensão em volts, ou [Double.NaN] se o valor bruto não for plausível. */
    fun toVolts(raw: Int): Double {
        if (raw <= 0) {
            return Double.NaN
        }
        for (divisor in DIVISORS) {
            val volts = raw / divisor
            if (volts in MIN_VOLTS..MAX_VOLTS) {
                return volts
            }
        }
        return Double.NaN
    }

    fun format(volts: Double): String {
        if (volts.isNaN()) {
            return "-- V"
        }
        return String.format(Locale.ROOT, "%.1f V", volts)
    }

    fun levelOf(volts: Double): VoltageLevel {
        if (volts.isNaN()) {
            return VoltageLevel.UNKNOWN
        }
        if (volts < LOW_THRESHOLD_VOLTS) {
            return VoltageLevel.LOW
        }
        if (volts > HIGH_THRESHOLD_VOLTS) {
            return VoltageLevel.HIGH
        }
        return VoltageLevel.NORMAL
    }
}
