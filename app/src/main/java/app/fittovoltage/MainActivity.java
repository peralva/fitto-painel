package app.fittovoltage;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Tela de controle: concede a permissão, liga/desliga o overlay e mostra a leitura bruta para diagnóstico. */
public final class MainActivity extends Activity {

    private TextView status;
    private VoltagePoller poller;
    private Prefs prefs;

    private Button button(String text, View.OnClickListener onClick) {
        Button button = new Button(this);
        button.setText(text);
        button.setOnClickListener(onClick);
        return button;
    }

    private void requestOverlayPermission() {
        startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())));
    }

    private void startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            requestOverlayPermission();
            return;
        }
        prefs.setAutostart(true);
        OverlayService.start(this);
    }

    private void stopOverlay() {
        prefs.setAutostart(false);
        OverlayService.stop(this);
    }

    private void showReading(Reading reading) {
        String permission = Settings.canDrawOverlays(this)
                ? "Permissão de sobreposição: concedida"
                : "Permissão de sobreposição: NÃO concedida";
        String detail = reading.ok
                ? "Tensão: " + reading.label() + "\nValor bruto do MCU: " + reading.raw
                : "Sem leitura válida\n" + reading.error;
        status.setText(detail + "\n\n" + permission);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 48, 48, 48);

        status = new TextView(this);
        status.setTextSize(20);
        root.addView(status);

        TextView hint = new TextView(this);
        hint.setTextSize(16);
        hint.setPadding(0, 16, 0, 16);
        hint.setText("No indicador: toque para abrir esta tela, segure para ajustar o tamanho "
                + "e arraste para mover.");
        root.addView(hint);

        root.addView(button("Conceder permissão de sobreposição", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestOverlayPermission();
            }
        }));
        root.addView(button("Mostrar tensão na tela", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startOverlay();
            }
        }));
        root.addView(button("Ocultar tensão", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopOverlay();
            }
        }));

        setContentView(root);
        poller = new VoltagePoller(new McuVoltageSource(), new VoltagePoller.Listener() {
            @Override
            public void onReading(Reading reading) {
                showReading(reading);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        poller.start();
    }

    @Override
    protected void onPause() {
        poller.stop();
        super.onPause();
    }
}
