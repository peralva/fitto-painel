package app.fittopainel

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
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
 * Um selo flutuante sobre qualquer tela, com tamanho e posição próprios.
 *
 * Gestos: tocar abre as opções de tamanho (botões - e +) e tocar de novo as fecha; segurar por
 * 1 segundo chama [onLongPress]; arrastar move o selo.
 */
class Badge(
    private val context: Context,
    private val windowManager: WindowManager,
    private val id: BadgeId,
    private val prefs: Prefs,
    private val onLongPress: () -> Unit,
) {

    private val handler = Handler(Looper.getMainLooper())
    private val exitEditMode = Runnable { setEditing(false) }
    private val pressTracker = PressTracker()
    private val longPressAction = Runnable {
        if (pressTracker.onLongPressTimeout()) {
            onLongPress()
        }
    }
    private val dragTracker = DragTracker(ViewConfiguration.get(context).scaledTouchSlop)
    private val layoutParams = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT,
    )
    private val root = LinearLayout(context)
    private val background = GradientDrawable()
    private lateinit var minusView: TextView
    private lateinit var valueView: TextView
    private lateinit var plusView: TextView

    private var textSizeSp = prefs.textSizeSp(id)
    private var editing = false
    private var attached = false
    private var shownText: String? = null
    private var shownColor: Int? = null
    private var icon: Drawable? = null

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            context.resources.displayMetrics,
        ).roundToInt()

    private fun label(text: String): TextView {
        val textView = TextView(context)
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

    /** Ajusta a altura do ícone ao tamanho do texto, mantendo a proporção. */
    private fun applyIconSize(drawable: Drawable) {
        val height = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP,
            textSizeSp.toFloat(),
            context.resources.displayMetrics,
        ).roundToInt()
        val width = height * drawable.intrinsicWidth / drawable.intrinsicHeight
        drawable.setBounds(0, 0, width, height)
        valueView.setCompoundDrawables(drawable, null, null, null)
    }

    private fun applySize() {
        val size = textSizeSp.toFloat()
        minusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
        plusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
        icon?.let { applyIconSize(it) }
    }

    private fun refreshLayout() {
        if (attached) {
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
        prefs.setTextSizeSp(id, newSizeSp)
        applySize()
        refreshLayout()
        scheduleEditTimeout()
    }

    private fun setEditing(value: Boolean) {
        editing = value
        val visibility = if (value) View.VISIBLE else View.GONE
        minusView.visibility = visibility
        plusView.visibility = visibility
        background.setStroke(if (value) dp(2) else 0, Color.WHITE)
        refreshLayout()
        scheduleEditTimeout()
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
            prefs.setPosition(id, layoutParams.x, layoutParams.y)
        }
        dragTracker.onUp()
        if (pressTracker.onUp() == PressResult.TAP) {
            setEditing(!editing)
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

    private fun build() {
        root.orientation = LinearLayout.HORIZONTAL
        root.gravity = Gravity.CENTER_VERTICAL
        root.setPadding(dp(8), dp(3), dp(8), dp(3))

        minusView = editButton("-") { changeSize(TextSizeScale.decrease(textSizeSp)) }
        valueView = label("")
        valueView.setPadding(dp(6), 0, dp(6), 0)
        plusView = editButton("+") { changeSize(TextSizeScale.increase(textSizeSp)) }

        root.addView(minusView)
        root.addView(valueView)
        root.addView(plusView)

        background.cornerRadius = dp(10).toFloat()
        root.background = background

        root.setOnTouchListener { _, event ->
            handleTouch(event)
            true
        }
        layoutParams.gravity = Gravity.TOP or Gravity.START
        applySize()
    }

    init {
        build()
    }

    /** Troca o texto e a cor do selo; não faz nada se nada mudou. */
    fun setContent(text: String, color: Int) {
        if (text == shownText && color == shownColor) {
            return
        }
        shownText = text
        shownColor = color
        valueView.text = text
        background.setColor(color)
    }

    /** Mostra um ícone no lugar do texto, sobre a cor de fundo dada. */
    fun setIcon(iconRes: Int, color: Int) {
        val drawable = requireNotNull(context.getDrawable(iconRes))
        icon = drawable
        background.setColor(color)
        applyIconSize(drawable)
    }

    /** Mostra ou esconde o selo; ao mostrar, usa a posição salva. */
    fun setVisible(visible: Boolean) {
        if (visible == attached) {
            return
        }
        if (visible) {
            layoutParams.x = prefs.x(id)
            layoutParams.y = prefs.y(id)
            windowManager.addView(root, layoutParams)
            attached = true
        } else {
            cancelPress()
            handler.removeCallbacks(exitEditMode)
            setEditing(false)
            windowManager.removeView(root)
            attached = false
        }
    }

    fun destroy() {
        setVisible(false)
    }

    private companion object {
        const val EDIT_TIMEOUT_MS = 8000L
    }
}
