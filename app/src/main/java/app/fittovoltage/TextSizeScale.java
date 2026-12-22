package app.fittovoltage;

/** Regras do tamanho do texto do indicador (em sp): limites, passo e valor padrão. */
public final class TextSizeScale {

    public static final int MIN_SP = 12;
    public static final int MAX_SP = 72;
    public static final int DEFAULT_SP = 18;
    public static final int STEP_SP = 2;

    private TextSizeScale() {
    }

    public static int clamp(int sizeSp) {
        return Math.max(MIN_SP, Math.min(MAX_SP, sizeSp));
    }

    public static int increase(int sizeSp) {
        return clamp(clamp(sizeSp) + STEP_SP);
    }

    public static int decrease(int sizeSp) {
        return clamp(clamp(sizeSp) - STEP_SP);
    }
}
