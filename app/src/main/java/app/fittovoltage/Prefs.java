package app.fittovoltage;

import android.content.Context;
import android.content.SharedPreferences;

/** Preferências simples: início automático e posição do overlay. */
final class Prefs {

    private static final String FILE = "fitto_voltage";
    private static final String KEY_AUTOSTART = "autostart";
    private static final String KEY_X = "x";
    private static final String KEY_Y = "y";
    private static final String KEY_TEXT_SIZE = "text_size_sp";

    private final SharedPreferences prefs;

    Prefs(Context context) {
        prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    boolean autostart() {
        return prefs.getBoolean(KEY_AUTOSTART, false);
    }

    void setAutostart(boolean value) {
        prefs.edit().putBoolean(KEY_AUTOSTART, value).apply();
    }

    int x() {
        return prefs.getInt(KEY_X, 24);
    }

    int y() {
        return prefs.getInt(KEY_Y, 8);
    }

    int textSizeSp() {
        return TextSizeScale.clamp(prefs.getInt(KEY_TEXT_SIZE, TextSizeScale.DEFAULT_SP));
    }

    void setTextSizeSp(int sizeSp) {
        prefs.edit().putInt(KEY_TEXT_SIZE, TextSizeScale.clamp(sizeSp)).apply();
    }

    void setPosition(int x, int y) {
        prefs.edit().putInt(KEY_X, x).putInt(KEY_Y, y).apply();
    }
}
