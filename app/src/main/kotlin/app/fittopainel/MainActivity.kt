package app.fittopainel

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** Tela de configurações: concede a permissão, escolhe os selos e mostra a leitura bruta para diagnóstico. */
class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var poller: VoltagePoller
    private lateinit var prefs: Prefs
    private lateinit var updatePanel: UpdatePanel
    private var askedForLocation = false
    private var askedForBackground = false
    private var askedForOverlay = false

    private fun button(text: String, onClick: () -> Unit): Button {
        val button = Button(this)
        button.text = text
        button.setOnClickListener { onClick() }
        return button
    }

    private fun badgeToggle(id: BadgeId): CheckBox {
        val box = CheckBox(this)
        box.text = "Selo: ${id.title}"
        box.isChecked = prefs.isEnabled(id)
        box.setOnCheckedChangeListener { _, checked -> prefs.setEnabled(id, checked) }
        return box
    }

    /** Abre a tela do Android para conceder a sobreposição; só uma vez por abertura, para não repetir em laço. */
    private fun requestOverlayPermissionOnce() {
        if (askedForOverlay) {
            return
        }
        askedForOverlay = true
        startActivity(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")),
        )
    }

    private fun isGranted(permission: String): Boolean =
        checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    /** O Android 11 não oferece "o tempo todo" no diálogo: só na tela do app nas configurações. */
    private fun openAppSettings() {
        Toast.makeText(
            this,
            "Para ver a velocidade: Permissões > Local > Permitir o tempo todo",
            Toast.LENGTH_LONG,
        ).show()
        startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")),
        )
    }

    /** O selo de velocidade usa o GPS; sem a permissão ele mostra "-- km/h". Pede só uma vez por abertura. */
    private fun requestLocationIfNeeded() {
        val step = LocationAccess.nextStep(
            Build.VERSION.SDK_INT,
            isGranted(Manifest.permission.ACCESS_FINE_LOCATION),
            isGranted(Manifest.permission.ACCESS_BACKGROUND_LOCATION),
        )
        if (step == LocationStep.REQUEST_PERMISSION && !askedForLocation) {
            askedForLocation = true
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), REQUEST_LOCATION)
        } else if (step == LocationStep.ALLOW_ALL_THE_TIME && !askedForBackground) {
            askedForBackground = true
            openAppSettings()
        }
    }

    /** Com a permissão de sobreposição, os selos ficam ativos sempre que o app é aberto; sem ela, ela é pedida. */
    private fun startOverlayIfAllowed() {
        if (!Settings.canDrawOverlays(this)) {
            requestOverlayPermissionOnce()
            return
        }
        OverlayService.start(this)
        requestLocationIfNeeded()
    }

    private fun showReading(reading: Reading) {
        val permission = if (Settings.canDrawOverlays(this)) {
            "Permissão de sobreposição: concedida"
        } else {
            "Permissão de sobreposição: NÃO concedida (feche e abra o app para pedir de novo)"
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

        updatePanel = UpdatePanel(this)
        root.addView(updatePanel)

        val hint = TextView(this)
        hint.textSize = 16f
        hint.setPadding(0, 16, 0, 16)
        hint.text = "O app pede a permissão de sobreposição ao abrir; com ela, os selos aparecem sozinhos. " +
            "Tensão e velocidade ficam na tela; ACC aparece com o carro ligado, RÉ com a ré " +
            "engatada e o ícone das luzes com as luzes ligadas. Desmarque abaixo os que não quiser ver. Em cada selo, toque para ajustar o " +
            "tamanho (toque de novo para fechar), segure por 1 segundo para abrir esta tela e " +
            "arraste para mover."
        root.addView(hint)

        for (id in BadgeId.values()) {
            root.addView(badgeToggle(id))
        }

        root.addView(button("Diagnóstico do MCU") { startActivity(Intent(this, DiagnosticsActivity::class.java)) })

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
        poller = VoltagePoller(McuVoltageSource()) { showReading(it) }
    }

    override fun onResume() {
        super.onResume()
        poller.start()
        startOverlayIfAllowed()
        updatePanel.checkIfNothingDownloaded()
    }

    override fun onPause() {
        poller.stop()
        super.onPause()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        val granted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
        if (requestCode == REQUEST_LOCATION && granted) {
            // O serviço já está rodando: o novo start faz o selo de velocidade ligar o GPS.
            OverlayService.start(this)
        }
    }

    private companion object {
        const val REQUEST_LOCATION = 1
    }
}
