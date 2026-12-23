package app.fittovoltage

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

/** Abre os selos quando a multimídia liga, se a permissão de sobreposição estiver concedida. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }
        if (Settings.canDrawOverlays(context)) {
            OverlayService.start(context)
        }
    }
}
