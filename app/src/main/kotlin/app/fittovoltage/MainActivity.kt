package app.fittovoltage

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** Tela de controle: concede a permissão, liga/desliga o overlay e mostra a leitura bruta para diagnóstico. */
class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var poller: VoltagePoller
    private lateinit var prefs: Prefs

    private fun button(text: String, onClick: () -> Unit): Button {
        val button = Button(this)
        button.text = text
        button.setOnClickListener { onClick() }
        return button
    }

    private fun requestOverlayPermission() {
        startActivity(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")),
        )
    }

    private fun startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            requestOverlayPermission()
            return
        }
        prefs.autostart = true
        OverlayService.start(this)
    }

    private fun stopOverlay() {
        prefs.autostart = false
        OverlayService.stop(this)
    }

    private fun showReading(reading: Reading) {
        val permission = if (Settings.canDrawOverlays(this)) {
            "Permissão de sobreposição: concedida"
        } else {
            "Permissão de sobreposição: NÃO concedida"
        }
        val detail = if (reading.ok) {
            "Tensão: ${reading.label()}\nValor bruto do MCU: ${reading.raw}"
        } else {
            "Sem leitura válida\n${reading.error}"
        }
        status.text = "$detail\n\n$permission"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(48, 48, 48, 48)

        status = TextView(this)
        status.textSize = 20f
        root.addView(status)

        val hint = TextView(this)
        hint.textSize = 16f
        hint.setPadding(0, 16, 0, 16)
        hint.text = "No indicador: toque para ajustar o tamanho (toque de novo para fechar), " +
            "segure por 1 segundo para abrir esta tela e arraste para mover."
        root.addView(hint)

        root.addView(button("Conceder permissão de sobreposição") { requestOverlayPermission() })
        root.addView(button("Mostrar tensão na tela") { startOverlay() })
        root.addView(button("Ocultar tensão") { stopOverlay() })
        root.addView(button("Diagnóstico do MCU") { startActivity(Intent(this, DiagnosticsActivity::class.java)) })

        setContentView(root)
        poller = VoltagePoller(McuVoltageSource()) { showReading(it) }
    }

    override fun onResume() {
        super.onResume()
        poller.start()
    }

    override fun onPause() {
        poller.stop()
        super.onPause()
    }
}
