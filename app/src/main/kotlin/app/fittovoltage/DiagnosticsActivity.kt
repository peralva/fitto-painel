package app.fittovoltage

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Mostra ao vivo o que o MCU da multimídia informa, para ver quais sinais o carro realmente envia. */
class DiagnosticsActivity : Activity() {

    private lateinit var summary: TextView
    private lateinit var values: TextView
    private lateinit var poller: Poller<List<SignalReading>>

    private fun show(readings: List<SignalReading>) {
        summary.text = DiagnosticsFormatter.summary(readings)
        values.text = DiagnosticsFormatter.format(readings)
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
            "estiver ligado no chicote do carro. Ligue e desligue cada função para ver a mudança."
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
        poller = Poller({ reader.readAll() }) { show(it) }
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
