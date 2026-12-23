package app.fittovoltage

import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

/** Executa [produce] a cada segundo em uma thread de fundo e entrega o resultado na thread principal. */
open class Poller<T>(
    private val produce: () -> T,
    private val listener: (T) -> Unit,
) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var executor: ScheduledExecutorService? = null
    private var task: ScheduledFuture<*>? = null

    private fun pollOnce() {
        val result = produce()
        mainHandler.post { listener(result) }
    }

    @Synchronized
    fun start() {
        if (task != null) {
            return
        }
        val newExecutor = Executors.newSingleThreadScheduledExecutor()
        executor = newExecutor
        task = newExecutor.scheduleWithFixedDelay({ pollOnce() }, 0, INTERVAL_MS, TimeUnit.MILLISECONDS)
    }

    @Synchronized
    fun stop() {
        task?.cancel(false)
        executor?.shutdownNow()
        task = null
        executor = null
    }

    private companion object {
        const val INTERVAL_MS = 1000L
    }
}
