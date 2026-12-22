package app.fittovoltage

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.roundToInt

/**
 * Serviço em primeiro plano que mantém a tensão sempre visível sobre qualquer tela.
 *
 * Gestos no indicador: tocar abre as opções de tamanho (botões - e +, com OK para sair);
 * segurar por 1 segundo abre a tela de configurações do app; arrastar move o indicador.
 */
class OverlayService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private val exitEditMode = Runnable { setEditing(false) }
    private val pressTracker = PressTracker()
    private val longPressAction = Runnable {
        if (pressTracker.onLongPressTimeout()) {
            openSettingsScreen()
        }
    }

    private lateinit var windowManager: WindowManager
    private lateinit var layoutParams: WindowManager.LayoutParams
    private lateinit var root: LinearLayout
    private lateinit var minusView: TextView
    private lateinit var valueView: TextView
    private lateinit var plusView: TextView
    private lateinit var okView: TextView
    private lateinit var background: GradientDrawable
    private lateinit var prefs: Prefs
    private lateinit var dragTracker: DragTracker
    private var poller: VoltagePoller? = null
    private var textSizeSp = TextSizeScale.DEFAULT_SP
    private var editing = false
    private var lastShown: Reading? = null
    private var viewAdded = false

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics,
        ).roundToInt()

    private fun buildNotification(): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Tensão da bateria", NotificationManager.IMPORTANCE_MIN),
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Tensão Fitto ativa")
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .build()
    }

    private fun label(text: String): TextView {
        val textView = TextView(this)
        textView.text = text
        textView.setTextColor(Color.WHITE)
        textView.typeface = Typeface.DEFAULT_BOLD
        textView.gravity = Gravity.CENTER
        return textView
    }

    private fun editButton(text: String, onClick: () -> Unit): TextView {
        val button = label(text)
        button.setPadding(dp(14), dp(4), dp(14), dp(4))
        button.visibility = View.GONE
        button.setOnClickListener { onClick() }
        return button
    }

    private fun applySize() {
        val size = textSizeSp.toFloat()
        minusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
        plusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
        okView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
    }

    private fun refreshLayout() {
        if (viewAdded) {
            windowManager.updateViewLayout(root, layoutParams)
        }
    }

    private fun scheduleEditTimeout() {
        handler.removeCallbacks(exitEditMode)
        if (editing) {
            handler.postDelayed(exitEditMode, EDIT_TIMEOUT_MS)
        }
    }

    private fun changeSize(newSizeSp: Int) {
        textSizeSp = newSizeSp
        prefs.textSizeSp = newSizeSp
        applySize()
        refreshLayout()
        scheduleEditTimeout()
    }

    private fun setEditing(value: Boolean) {
        editing = value
        val visibility = if (value) View.VISIBLE else View.GONE
        minusView.visibility = visibility
        plusView.visibility = visibility
        okView.visibility = visibility
        background.setStroke(if (value) dp(2) else 0, Color.WHITE)
        refreshLayout()
        scheduleEditTimeout()
    }

    private fun openSettingsScreen() {
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun moveTo(position: Position) {
        layoutParams.x = position.x
        layoutParams.y = position.y
        refreshLayout()
    }

    private fun startPress(event: MotionEvent) {
        dragTracker.onDown(layoutParams.x, layoutParams.y, event.rawX, event.rawY)
        pressTracker.onDown()
        handler.postDelayed(longPressAction, PressTracker.LONG_PRESS_MS)
    }

    private fun movePress(event: MotionEvent) {
        val position = dragTracker.onMove(event.rawX, event.rawY) ?: return
        pressTracker.onMoveBeyondSlop()
        handler.removeCallbacks(longPressAction)
        moveTo(position)
    }

    private fun endPress() {
        handler.removeCallbacks(longPressAction)
        if (dragTracker.isDragging) {
            prefs.setPosition(layoutParams.x, layoutParams.y)
        }
        dragTracker.onUp()
        if (pressTracker.onUp() == PressResult.TAP && !editing) {
            setEditing(true)
        }
    }

    private fun cancelPress() {
        handler.removeCallbacks(longPressAction)
        dragTracker.onUp()
        pressTracker.onCancel()
    }

    private fun handleTouch(event: MotionEvent) {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> startPress(event)
            MotionEvent.ACTION_MOVE -> movePress(event)
            MotionEvent.ACTION_UP -> endPress()
            MotionEvent.ACTION_CANCEL -> cancelPress()
        }
    }

    private fun buildView() {
        root = LinearLayout(this)
        root.orientation = LinearLayout.HORIZONTAL
        root.gravity = Gravity.CENTER_VERTICAL
        root.setPadding(dp(8), dp(3), dp(8), dp(3))

        minusView = editButton("-") { changeSize(TextSizeScale.decrease(textSizeSp)) }
        valueView = label(VoltageParser.format(Double.NaN))
        valueView.setPadding(dp(6), 0, dp(6), 0)
        plusView = editButton("+") { changeSize(TextSizeScale.increase(textSizeSp)) }
        okView = editButton("OK") { setEditing(false) }

        root.addView(minusView)
        root.addView(valueView)
        root.addView(plusView)
        root.addView(okView)

        background = GradientDrawable()
        background.cornerRadius = dp(10).toFloat()
        background.setColor(colorFor(VoltageLevel.UNKNOWN))
        root.background = background

        dragTracker = DragTracker(ViewConfiguration.get(this).scaledTouchSlop)
        root.setOnTouchListener { _, event ->
            handleTouch(event)
            true
        }
        applySize()
    }

    private fun addToWindow() {
        layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        )
        layoutParams.gravity = Gravity.TOP or Gravity.START
        layoutParams.x = prefs.x
        layoutParams.y = prefs.y
        windowManager.addView(root, layoutParams)
        viewAdded = true
    }

    private fun showReading(reading: Reading) {
        if (reading.sameDisplayAs(lastShown)) {
            return
        }
        lastShown = reading
        valueView.text = reading.label()
        background.setColor(colorFor(reading.level()))
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        startForeground(NOTIFICATION_ID, buildNotification())
        windowManager = getSystemService(WindowManager::class.java)
        textSizeSp = prefs.textSizeSp
        buildView()
        addToWindow()
        val newPoller = VoltagePoller(McuVoltageSource()) { showReading(it) }
        poller = newPoller
        newPoller.start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        handler.removeCallbacks(exitEditMode)
        handler.removeCallbacks(longPressAction)
        poller?.stop()
        if (viewAdded) {
            windowManager.removeView(root)
            viewAdded = false
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "fitto_voltage"
        private const val NOTIFICATION_ID = 1
        private const val EDIT_TIMEOUT_MS = 8000L

        private fun colorFor(level: VoltageLevel): Int = when (level) {
            VoltageLevel.LOW -> Color.parseColor("#E65100")
            VoltageLevel.HIGH -> Color.parseColor("#B71C1C")
            VoltageLevel.NORMAL -> Color.parseColor("#1B5E20")
            VoltageLevel.UNKNOWN -> Color.parseColor("#424242")
        }

        fun start(context: Context) {
            context.startForegroundService(Intent(context, OverlayService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, OverlayService::class.java))
        }
    }
}
