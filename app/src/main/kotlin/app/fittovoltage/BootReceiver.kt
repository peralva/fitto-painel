package app.fittovoltage

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

/** Reabre o overlay quando a multimídia liga, se o usuário o deixou ativado. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }
        if (Prefs(context).autostart && Settings.canDrawOverlays(context)) {
            OverlayService.start(context)
        }
    }
}
