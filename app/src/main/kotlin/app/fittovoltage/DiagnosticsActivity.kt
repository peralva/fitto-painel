package app.fittovoltage

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Mostra ao vivo o que o MCU da multimídia informa e a velocidade do GPS, para ver o que o carro envia. */
class DiagnosticsActivity : Activity() {

    private lateinit var summary: TextView
    private lateinit var values: TextView
    private lateinit var poller: Poller<List<SignalReading>>
    private lateinit var gps: GpsTracker

    private var readings: List<SignalReading> = emptyList()
    private var gpsLine: String = GpsSpeedFormatter.describe(GpsStatus.WAITING_FIX, null)
    private var askedForLocation = false

    private fun hasLocationPermission(): Boolean =
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun render() {
        summary.text = DiagnosticsFormatter.summary(readings)
        values.text = DiagnosticsFormatter.format(readings) + "\n" + gpsLine
    }

    private fun showReadings(newReadings: List<SignalReading>) {
        readings = newReadings
        render()
    }

    private fun showGps(status: GpsStatus, metersPerSecond: Float?) {
        gpsLine = GpsSpeedFormatter.describe(status, metersPerSecond)
        render()
    }

    private fun startGps() {
        if (hasLocationPermission()) {
            gps.start()
            return
        }
        showGps(GpsStatus.NO_PERMISSION, null)
        if (!askedForLocation) {
            askedForLocation = true
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), REQUEST_LOCATION)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(48, 48, 48, 48)

        val title = TextView(this)
        title.textSize = 22f
        title.text = "Diagnóstico do MCU"
        root.addView(title)

        val hint = TextView(this)
        hint.textSize = 14f
        hint.setPadding(0, 8, 0, 16)
        hint.text = "Atualiza a cada segundo. Ré, freio e luzes só mudam se o fio correspondente " +
            "estiver ligado no chicote do carro. Ligue e desligue cada função para ver a mudança. " +
            "A velocidade vem do GPS, não do MCU."
        root.addView(hint)

        summary = TextView(this)
        summary.textSize = 16f
        summary.setPadding(0, 0, 0, 16)
        root.addView(summary)

        values = TextView(this)
        values.textSize = 18f
        values.typeface = Typeface.MONOSPACE
        val scroll = ScrollView(this)
        scroll.addView(values)
        root.addView(scroll)

        setContentView(root)
        val reader = DiagnosticsReader(McuClient())
        poller = Poller({ reader.readAll() }) { showReadings(it) }
        gps = GpsTracker(this) { status, speed -> showGps(status, speed) }
        render()
    }

    override fun onResume() {
        super.onResume()
        poller.start()
        startGps()
    }

    override fun onPause() {
        gps.stop()
        poller.stop()
        super.onPause()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_LOCATION && hasLocationPermission()) {
            gps.start()
        }
    }

    private companion object {
        const val REQUEST_LOCATION = 1
    }
}
