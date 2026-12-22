package app.fittovoltage;

import java.io.IOException;

/** Resultado imutável de uma leitura de tensão. */
public final class Reading {

    public final boolean ok;
    public final int raw;
    public final double volts;
    public final String error;

    private Reading(boolean ok, int raw, double volts, String error) {
        this.ok = ok;
        this.raw = raw;
        this.volts = volts;
        this.error = error;
    }

    public static Reading success(int raw) {
        double volts = VoltageParser.toVolts(raw);
        if (Double.isNaN(volts)) {
            return new Reading(false, raw, volts, "Valor bruto fora do intervalo plausível: " + raw);
        }
        return new Reading(true, raw, volts, null);
    }

    public static Reading failure(String error) {
        return new Reading(false, 0, Double.NaN, error);
    }

    /** Lê a fonte e converte qualquer falha em um {@link Reading} de erro. */
    public static Reading read(RawVoltageSource source) {
        try {
            return success(source.readRaw());
        } catch (IOException e) {
            return failure(e.getMessage());
        } catch (RuntimeException e) {
            return failure(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    public String label() {
        return VoltageParser.format(volts);
    }

    public VoltageLevel level() {
        return VoltageParser.levelOf(volts);
    }

    /** Verdadeiro se as duas leituras produzem o mesmo texto e a mesma cor no indicador. */
    public boolean sameDisplayAs(Reading other) {
        return other != null && label().equals(other.label()) && level() == other.level();
    }
}
