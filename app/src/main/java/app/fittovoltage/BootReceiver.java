package app.fittovoltage;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

/** Reabre o overlay quando a multimídia liga, se o usuário o deixou ativado. */
public final class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }
        if (new Prefs(context).autostart() && Settings.canDrawOverlays(context)) {
            OverlayService.start(context);
        }
    }
}
