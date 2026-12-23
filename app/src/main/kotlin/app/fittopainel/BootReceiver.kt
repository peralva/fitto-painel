package app.fittopainel

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

/** Abre os selos quando a multimídia liga ou o app é atualizado, se a sobreposição estiver permitida. */
class BootReceiver : BroadcastReceiver() {

    companion object {
        fun startsOverlay(action: String?): Boolean =
            action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (!startsOverlay(intent.action)) {
            return
        }
        if (Settings.canDrawOverlays(context)) {
            OverlayService.start(context)
        }
    }
}
