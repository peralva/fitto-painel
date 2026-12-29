package app.fittopainel

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.IBinder
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast

/**
 * Serviço em primeiro plano que mantém os selos sempre visíveis sobre qualquer tela:
 * tensão e velocidade (sempre), ACC (com o carro ligado), ré (com a ré engatada) e luzes (com as
 * luzes do carro ligadas).
 */
class OverlayService : Service() {

    private lateinit var voltageBadge: Badge
    private lateinit var speedBadge: Badge
    private lateinit var accBadge: Badge
    private lateinit var reverseBadge: Badge
    private lateinit var lightsBadge: Badge
    private lateinit var gps: GpsTracker
    private lateinit var prefs: Prefs
    private var vehicleState = VehicleState(accOn = null, reverseOn = null, lightsOn = null)
    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> updateVisibility() }
    private var voltagePoller: VoltagePoller? = null
    private var statePoller: Poller<VehicleState>? = null
    private var updateWatcher: UpdateWatcher? = null
    private var lastShown: Reading? = null
    private var gpsStarted = false
    private var created = false

    private fun buildNotification(): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Painel Fitto", NotificationManager.IMPORTANCE_MIN),
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Painel Fitto ativo")
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .build()
    }

    private fun openSettingsScreen() {
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    /** Só avisa: o instalador não é aberto sozinho para não cobrir a tela de quem está dirigindo. */
    private fun announceUpdate(release: Release) {
        val text = "Painel Fitto: versão ${release.version} disponível. Segure um selo para atualizar."
        Toast.makeText(this, text, Toast.LENGTH_LONG).show()
    }

    private fun createBadge(windowManager: WindowManager, id: BadgeId, prefs: Prefs): Badge =
        Badge(this, windowManager, id, prefs) { openSettingsScreen() }

    private fun showReading(reading: Reading) {
        if (reading.sameDisplayAs(lastShown)) {
            return
        }
        lastShown = reading
        voltageBadge.setContent(reading.label(), colorFor(reading.level()))
    }

    private fun applyVisibility(badge: Badge, id: BadgeId) {
        badge.setVisible(BadgeVisibility.isVisible(id, prefs.isEnabled(id), vehicleState))
    }

    /** Mostra ou esconde cada selo conforme a opção ativada e o estado do carro. */
    private fun updateVisibility() {
        applyVisibility(voltageBadge, BadgeId.VOLTAGE)
        applyVisibility(speedBadge, BadgeId.SPEED)
        applyVisibility(accBadge, BadgeId.ACC)
        applyVisibility(reverseBadge, BadgeId.REVERSE)
        applyVisibility(lightsBadge, BadgeId.LIGHTS)
    }

    private fun showGps(status: GpsStatus, metersPerSecond: Float?) {
        val known = status == GpsStatus.OK && metersPerSecond != null
        speedBadge.setContent(
            GpsSpeedFormatter.badgeText(status, metersPerSecond),
            if (known) SPEED_COLOR else UNKNOWN_COLOR,
        )
    }

    /** Liga o GPS assim que a permissão existir; chamado de novo se ela for concedida depois. */
    private fun ensureGps() {
        if (gpsStarted) {
            return
        }
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            showGps(GpsStatus.NO_PERMISSION, null)
            return
        }
        gpsStarted = gps.start()
    }

    /** Chamado a cada leitura do MCU, o que também repete a tentativa de ligar o GPS se ela falhou. */
    private fun showState(state: VehicleState) {
        vehicleState = state
        updateVisibility()
        ensureGps()
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        startForeground(NOTIFICATION_ID, buildNotification())
        val windowManager = getSystemService(WindowManager::class.java)

        voltageBadge = createBadge(windowManager, BadgeId.VOLTAGE, prefs)
        voltageBadge.setContent(VoltageParser.format(Double.NaN), colorFor(VoltageLevel.UNKNOWN))
        speedBadge = createBadge(windowManager, BadgeId.SPEED, prefs)
        speedBadge.setContent(GpsSpeedFormatter.badgeText(GpsStatus.WAITING_FIX, null), UNKNOWN_COLOR)
        accBadge = createBadge(windowManager, BadgeId.ACC, prefs)
        accBadge.setContent("ACC", ACC_COLOR)
        reverseBadge = createBadge(windowManager, BadgeId.REVERSE, prefs)
        reverseBadge.setContent("RÉ", REVERSE_COLOR)
        lightsBadge = createBadge(windowManager, BadgeId.LIGHTS, prefs)
        lightsBadge.setIcon(R.drawable.ic_lights, LIGHTS_COLOR)

        gps = GpsTracker(this) { status, speed -> showGps(status, speed) }
        created = true
        updateVisibility()
        prefs.registerOnChange(prefsListener)
        ensureGps()

        val newVoltagePoller = VoltagePoller(McuVoltageSource()) { showReading(it) }
        voltagePoller = newVoltagePoller
        newVoltagePoller.start()

        val stateReader = VehicleStateReader(McuClient())
        val newStatePoller = Poller({ stateReader.read() }) { showState(it) }
        statePoller = newStatePoller
        newStatePoller.start()

        val newUpdateWatcher = UpdateWatcher(this, AppVersion.of(this)) { announceUpdate(it) }
        updateWatcher = newUpdateWatcher
        newUpdateWatcher.start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (created) {
            ensureGps()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        voltagePoller?.stop()
        statePoller?.stop()
        updateWatcher?.stop()
        if (created) {
            prefs.unregisterOnChange(prefsListener)
            if (gpsStarted) {
                gps.stop()
            }
            voltageBadge.destroy()
            speedBadge.destroy()
            accBadge.destroy()
            reverseBadge.destroy()
            lightsBadge.destroy()
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "fitto_painel"
        private const val NOTIFICATION_ID = 1
        private val SPEED_COLOR = Color.parseColor("#0D47A1")
        private val ACC_COLOR = Color.parseColor("#00695C")
        private val REVERSE_COLOR = Color.parseColor("#6A1B9A")
        private val LIGHTS_COLOR = Color.parseColor("#121212")
        private val UNKNOWN_COLOR = Color.parseColor("#424242")

        private fun colorFor(level: VoltageLevel): Int = when (level) {
            VoltageLevel.LOW -> Color.parseColor("#E65100")
            VoltageLevel.HIGH -> Color.parseColor("#B71C1C")
            VoltageLevel.NORMAL -> Color.parseColor("#1B5E20")
            VoltageLevel.UNKNOWN -> UNKNOWN_COLOR
        }

        fun start(context: Context) {
            context.startForegroundService(Intent(context, OverlayService::class.java))
        }
    }
}
