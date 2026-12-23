package app.fittovoltage

import android.content.Context
import android.content.SharedPreferences

/** Preferências simples: início automático e, para cada selo, posição e tamanho. */
class Prefs(context: Context) {

    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    var autostart: Boolean
        get() = prefs.getBoolean(KEY_AUTOSTART, false)
        set(value) = prefs.edit().putBoolean(KEY_AUTOSTART, value).apply()

    /** Selos começam ativados, inclusive para quem atualiza de uma versão anterior. */
    fun isEnabled(badge: BadgeId): Boolean = prefs.getBoolean(PrefKeys.enabled(badge), true)

    fun setEnabled(badge: BadgeId, value: Boolean) {
        prefs.edit().putBoolean(PrefKeys.enabled(badge), value).apply()
    }

    fun registerOnChange(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterOnChange(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }

    fun textSizeSp(badge: BadgeId): Int =
        TextSizeScale.clamp(prefs.getInt(PrefKeys.textSize(badge), TextSizeScale.DEFAULT_SP))

    fun setTextSizeSp(badge: BadgeId, value: Int) {
        prefs.edit().putInt(PrefKeys.textSize(badge), TextSizeScale.clamp(value)).apply()
    }

    fun x(badge: BadgeId): Int = prefs.getInt(PrefKeys.x(badge), DEFAULT_X)

    fun y(badge: BadgeId): Int = prefs.getInt(PrefKeys.y(badge), badge.defaultY)

    fun setPosition(badge: BadgeId, x: Int, y: Int) {
        prefs.edit().putInt(PrefKeys.x(badge), x).putInt(PrefKeys.y(badge), y).apply()
    }

    private companion object {
        const val FILE = "fitto_voltage"
        const val KEY_AUTOSTART = "autostart"
        const val DEFAULT_X = 24
    }
}
