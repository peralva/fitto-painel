package app.fittovoltage;

import java.util.Locale;

/**
 * Converte o valor bruto devolvido por IMcuManager.getPowerVoltage() em volts.
 *
 * O firmware não documenta a unidade do inteiro (0,1 V, 0,01 V ou mV). Como uma bateria de
 * 12/24 V fica entre 6 e 36 V, os três intervalos possíveis (60-360, 600-3600 e 6000-36000)
 * não se sobrepõem, então a unidade pode ser deduzida sem ambiguidade pela magnitude.
 */
public final class VoltageParser {

    public static final double MIN_VOLTS = 6.0;
    public static final double MAX_VOLTS = 36.0;

    /** Abaixo disso a bateria está fraca (motor desligado ou carga baixa). */
    public static final double LOW_THRESHOLD_VOLTS = 11.8;

    /** Acima disso o alternador/regulador está em sobretensão. */
    public static final double HIGH_THRESHOLD_VOLTS = 15.0;

    private static final double[] DIVISORS = {10.0, 100.0, 1000.0};

    private VoltageParser() {
    }

    /** Devolve a tensão em volts, ou {@link Double#NaN} se o valor bruto não for plausível. */
    public static double toVolts(int raw) {
        if (raw <= 0) {
            return Double.NaN;
        }
        for (double divisor : DIVISORS) {
            double volts = raw / divisor;
            if (volts >= MIN_VOLTS && volts <= MAX_VOLTS) {
                return volts;
            }
        }
        return Double.NaN;
    }

    public static String format(double volts) {
        if (Double.isNaN(volts)) {
            return "-- V";
        }
        return String.format(Locale.ROOT, "%.1f V", volts);
    }

    public static VoltageLevel levelOf(double volts) {
        if (Double.isNaN(volts)) {
            return VoltageLevel.UNKNOWN;
        }
        if (volts < LOW_THRESHOLD_VOLTS) {
            return VoltageLevel.LOW;
        }
        if (volts > HIGH_THRESHOLD_VOLTS) {
            return VoltageLevel.HIGH;
        }
        return VoltageLevel.NORMAL;
    }
}
