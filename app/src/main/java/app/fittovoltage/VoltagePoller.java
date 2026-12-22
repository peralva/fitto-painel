package app.fittovoltage;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/** Consulta a fonte periodicamente em uma thread de fundo e entrega o resultado na thread principal. */
public final class VoltagePoller {

    public interface Listener {
        void onReading(Reading reading);
    }

    private static final long INTERVAL_MS = 1000;

    private final RawVoltageSource source;
    private final Listener listener;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ScheduledExecutorService executor;
    private ScheduledFuture<?> task;

    public VoltagePoller(RawVoltageSource source, Listener listener) {
        this.source = source;
        this.listener = listener;
    }

    private void pollOnce() {
        final Reading reading = Reading.read(source);
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                listener.onReading(reading);
            }
        });
    }

    public synchronized void start() {
        if (task != null) {
            return;
        }
        executor = Executors.newSingleThreadScheduledExecutor();
        task = executor.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                pollOnce();
            }
        }, 0, INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    public synchronized void stop() {
        if (task == null) {
            return;
        }
        task.cancel(false);
        executor.shutdownNow();
        task = null;
        executor = null;
    }
}
