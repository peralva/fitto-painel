package app.fittovoltage

import android.content.Context

/** Preferências simples: início automático, posição e tamanho do overlay. */
class Prefs(context: Context) {

    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    var autostart: Boolean
        get() = prefs.getBoolean(KEY_AUTOSTART, false)
        set(value) = prefs.edit().putBoolean(KEY_AUTOSTART, value).apply()

    var textSizeSp: Int
        get() = TextSizeScale.clamp(prefs.getInt(KEY_TEXT_SIZE, TextSizeScale.DEFAULT_SP))
        set(value) = prefs.edit().putInt(KEY_TEXT_SIZE, TextSizeScale.clamp(value)).apply()

    val x: Int
        get() = prefs.getInt(KEY_X, DEFAULT_X)

    val y: Int
        get() = prefs.getInt(KEY_Y, DEFAULT_Y)

    fun setPosition(x: Int, y: Int) {
        prefs.edit().putInt(KEY_X, x).putInt(KEY_Y, y).apply()
    }

    private companion object {
        const val FILE = "fitto_voltage"
        const val KEY_AUTOSTART = "autostart"
        const val KEY_X = "x"
        const val KEY_Y = "y"
        const val KEY_TEXT_SIZE = "text_size_sp"
        const val DEFAULT_X = 24
        const val DEFAULT_Y = 8
    }
}
