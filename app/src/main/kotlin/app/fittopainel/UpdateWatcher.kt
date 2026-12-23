package app.fittopainel

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import java.io.IOException
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

/**
 * Procura uma versão mais nova que [currentVersion] assim que há internet e depois de tempos em tempos,
 * e avisa [listener] na thread principal, uma vez por versão.
 * Só avisa: baixar e instalar ficam com a tela de configurações.
 */
class UpdateWatcher(
    context: Context,
    private val currentVersion: String,
    private val listener: (Release) -> Unit,
) {

    private val client = UpdateClient()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadScheduledExecutor()
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    private val internet = InternetState()
    private var pending: ScheduledFuture<*>? = null
    private var failures = 0
    private var announced: String? = null

    private fun check() {
        try {
            val release = client.latestRelease()
            failures = 0
            if (Version.isNewer(release.version, currentVersion) && release.version != announced) {
                announced = release.version
                mainHandler.post { listener(release) }
            }
        } catch (e: IOException) {
            failures++
        }
    }

    private fun checkAndReschedule() {
        check()
        val delay = UpdateSchedule.nextDelayMs(failures)
        pending?.cancel(false)
        if (!executor.isShutdown) {
            pending = executor.schedule({ checkAndReschedule() }, delay, TimeUnit.MILLISECONDS)
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            val validated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            if (internet.becameAvailable(validated)) {
                executor.execute { checkAndReschedule() }
            }
        }

        override fun onLost(network: Network) {
            internet.lost()
        }
    }

    /** A procura agendada é a reserva para o caso de o Android nunca confirmar que há internet. */
    fun start() {
        pending = executor.schedule({ checkAndReschedule() }, UpdateSchedule.FALLBACK_DELAY_MS, TimeUnit.MILLISECONDS)
        // O aviso de rede chega na thread principal, a mesma de stop(): nada é agendado depois de parar.
        connectivity.registerDefaultNetworkCallback(networkCallback, mainHandler)
    }

    fun stop() {
        connectivity.unregisterNetworkCallback(networkCallback)
        executor.shutdownNow()
    }
}
