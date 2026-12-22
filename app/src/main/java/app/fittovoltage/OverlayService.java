package app.fittovoltage;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Serviço em primeiro plano que mantém a tensão sempre visível sobre qualquer tela.
 *
 * Gestos no indicador: tocar abre a tela do app; segurar entra no modo de ajuste de tamanho
 * (botões - e +, com OK para sair); arrastar move o indicador.
 */
public final class OverlayService extends Service {

    private static final String CHANNEL_ID = "fitto_voltage";
    private static final int NOTIFICATION_ID = 1;
    private static final long EDIT_TIMEOUT_MS = 8000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable exitEditMode = new Runnable() {
        @Override
        public void run() {
            setEditing(false);
        }
    };

    private WindowManager windowManager;
    private WindowManager.LayoutParams layoutParams;
    private LinearLayout root;
    private TextView minusView;
    private TextView valueView;
    private TextView plusView;
    private TextView okView;
    private GradientDrawable background;
    private VoltagePoller poller;
    private Prefs prefs;
    private int textSizeSp;
    private boolean editing;
    private Reading lastShown;

    public static void start(Context context) {
        context.startForegroundService(new Intent(context, OverlayService.class));
    }

    public static void stop(Context context) {
        context.stopService(new Intent(context, OverlayService.class));
    }

    private static int colorFor(VoltageLevel level) {
        switch (level) {
            case LOW:
                return Color.parseColor("#E65100");
            case HIGH:
                return Color.parseColor("#B71C1C");
            case NORMAL:
                return Color.parseColor("#1B5E20");
            default:
                return Color.parseColor("#424242");
        }
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private Notification buildNotification() {
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(
                new NotificationChannel(CHANNEL_ID, "Tensão da bateria", NotificationManager.IMPORTANCE_MIN));
        return new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Tensão Fitto ativa")
                .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
                .build();
    }

    private TextView label(String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextColor(Color.WHITE);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(Gravity.CENTER);
        return textView;
    }

    private TextView editButton(String text, View.OnClickListener onClick) {
        TextView button = label(text);
        button.setPadding(dp(14), dp(4), dp(14), dp(4));
        button.setVisibility(View.GONE);
        button.setOnClickListener(onClick);
        return button;
    }

    private void buildView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setPadding(dp(8), dp(3), dp(8), dp(3));

        minusView = editButton("-", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeSize(TextSizeScale.decrease(textSizeSp));
            }
        });
        valueView = label(VoltageParser.format(Double.NaN));
        valueView.setPadding(dp(6), 0, dp(6), 0);
        plusView = editButton("+", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeSize(TextSizeScale.increase(textSizeSp));
            }
        });
        okView = editButton("OK", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setEditing(false);
            }
        });

        root.addView(minusView);
        root.addView(valueView);
        root.addView(plusView);
        root.addView(okView);

        background = new GradientDrawable();
        background.setCornerRadius(dp(10));
        background.setColor(colorFor(VoltageLevel.UNKNOWN));
        root.setBackground(background);

        final GestureDetector detector = new GestureDetector(this, new OverlayGestures());
        root.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                boolean handled = detector.onTouchEvent(event);
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    prefs.setPosition(layoutParams.x, layoutParams.y);
                }
                return handled;
            }
        });
        applySize();
    }

    private void applySize() {
        float size = textSizeSp;
        minusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        plusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        okView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
    }

    private void refreshLayout() {
        if (root.isAttachedToWindow()) {
            windowManager.updateViewLayout(root, layoutParams);
        }
    }

    private void scheduleEditTimeout() {
        handler.removeCallbacks(exitEditMode);
        if (editing) {
            handler.postDelayed(exitEditMode, EDIT_TIMEOUT_MS);
        }
    }

    private void changeSize(int newSizeSp) {
        textSizeSp = newSizeSp;
        prefs.setTextSizeSp(newSizeSp);
        applySize();
        refreshLayout();
        scheduleEditTimeout();
    }

    private void setEditing(boolean value) {
        editing = value;
        int visibility = value ? View.VISIBLE : View.GONE;
        minusView.setVisibility(visibility);
        plusView.setVisibility(visibility);
        okView.setVisibility(visibility);
        background.setStroke(value ? dp(2) : 0, Color.WHITE);
        refreshLayout();
        scheduleEditTimeout();
    }

    private void openSettingsScreen() {
        startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    private void addToWindow() {
        layoutParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        layoutParams.gravity = Gravity.TOP | Gravity.START;
        layoutParams.x = prefs.x();
        layoutParams.y = prefs.y();
        windowManager.addView(root, layoutParams);
    }

    private void showReading(Reading reading) {
        if (reading.sameDisplayAs(lastShown)) {
            return;
        }
        lastShown = reading;
        valueView.setText(reading.label());
        background.setColor(colorFor(reading.level()));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = new Prefs(this);
        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }
        startForeground(NOTIFICATION_ID, buildNotification());
        windowManager = getSystemService(WindowManager.class);
        textSizeSp = prefs.textSizeSp();
        buildView();
        addToWindow();
        poller = new VoltagePoller(new McuVoltageSource(), new VoltagePoller.Listener() {
            @Override
            public void onReading(Reading reading) {
                showReading(reading);
            }
        });
        poller.start();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(exitEditMode);
        if (poller != null) {
            poller.stop();
        }
        if (root != null) {
            windowManager.removeView(root);
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /** Interpreta os gestos no indicador: toque, segurar e arrastar. */
    private final class OverlayGestures extends GestureDetector.SimpleOnGestureListener {

        @Override
        public boolean onDown(MotionEvent e) {
            return true;
        }

        @Override
        public boolean onSingleTapUp(MotionEvent e) {
            if (!editing) {
                openSettingsScreen();
            }
            return true;
        }

        @Override
        public void onLongPress(MotionEvent e) {
            if (!editing) {
                setEditing(true);
            }
        }

        @Override
        public boolean onScroll(MotionEvent start, MotionEvent current, float distanceX, float distanceY) {
            layoutParams.x -= Math.round(distanceX);
            layoutParams.y -= Math.round(distanceY);
            refreshLayout();
            return true;
        }
    }
}
