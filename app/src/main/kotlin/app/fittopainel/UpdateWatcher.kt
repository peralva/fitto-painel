package app.fittopainel

import android.os.Handler
import android.os.Looper
import java.io.IOException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Procura de tempos em tempos uma versão mais nova que [currentVersion] e avisa [listener] na thread
 * principal, uma vez por versão. Só avisa: baixar e instalar ficam com a tela de configurações.
 */
class UpdateWatcher(
    private val currentVersion: String,
    private val listener: (Release) -> Unit,
) {

    private val client = UpdateClient()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadScheduledExecutor()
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
        if (!executor.isShutdown) {
            executor.schedule({ checkAndReschedule() }, delay, TimeUnit.MILLISECONDS)
        }
    }

    fun start() {
        executor.schedule({ checkAndReschedule() }, UpdateSchedule.FIRST_DELAY_MS, TimeUnit.MILLISECONDS)
    }

    fun stop() {
        executor.shutdownNow()
    }
}
