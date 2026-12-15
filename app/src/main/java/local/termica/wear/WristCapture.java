package local.termica.wear;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

final class WristCapture implements SensorEventListener {
    static final String PERMISSION = "android.permission.health.READ_SKIN_TEMPERATURE";
    private static final int WRIST_TYPE = 69815;
    private static final String WRIST_TYPE_NAME = "com.google.wear.sensor.w_temperature";
    private static final long CAPTURE_NS = TimeUnit.SECONDS.toNanos(10);
    private static final long MAX_GAP_NS = TimeUnit.SECONDS.toNanos(2);
    private static final long TIMEOUT_MS = 32_000;

    interface Callback {
        void waiting(String message);
        void progress(float progress, int secondsLeft);
        void finished(double celsius, Instant capturedAt);
        void failed(String message);
    }

    private final SensorManager manager;
    private final Sensor thermal;
    private final Sensor contact;
    private final Callback callback;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable timeout = this::timedOut;
    private final List<Float> samples = new ArrayList<>();
    private boolean active;
    private boolean onWrist;
    private long startedAt;
    private long firstSample;
    private long lastSample;

    WristCapture(SensorManager manager, Callback callback) {
        this.manager = manager;
        this.callback = callback;
        Sensor candidate = manager.getDefaultSensor(WRIST_TYPE);
        thermal = candidate != null && WRIST_TYPE_NAME.equals(candidate.getStringType())
                ? candidate : null;
        contact = manager.getDefaultSensor(Sensor.TYPE_LOW_LATENCY_OFFBODY_DETECT);
    }

    boolean available() {
        return thermal != null && contact != null;
    }

    void start() {
        if (active) return;
        if (!available()) {
            callback.failed("Este reloj no expone el sensor de muñeca compatible.");
            return;
        }
        active = true;
        startedAt = SystemClock.elapsedRealtimeNanos();
        try {
            if (manager.registerListener(this, contact, SensorManager.SENSOR_DELAY_NORMAL)
                    && manager.registerListener(this, thermal, 200_000)) {
                handler.postDelayed(timeout, TIMEOUT_MS);
                return;
            }
        } catch (SecurityException ignored) {
            // Wear OS puede revocar el permiso o suspender el acceso en segundo plano.
        }
        stop();
        callback.failed("Wear OS no dio acceso al sensor. Revisa el permiso de Térmica y vuelve a intentarlo.");
    }

    void stop() {
        manager.unregisterListener(this);
        handler.removeCallbacks(timeout);
        active = false;
        onWrist = false;
        resetSamples();
    }

    @Override public void onSensorChanged(SensorEvent event) {
        if (!active || event.values.length == 0) return;
        if (event.sensor.getType() == Sensor.TYPE_LOW_LATENCY_OFFBODY_DETECT) {
            onWrist = event.values[0] >= 0.5f;
            if (!onWrist) {
                resetSamples();
                callback.waiting("Ajusta el reloj a tu muñeca");
            } else if (samples.isEmpty()) {
                callback.waiting("Preparando el sensor…");
            }
            return;
        }

        if (!onWrist || event.timestamp < startedAt || event.timestamp <= lastSample) return;
        float value = event.values[0];
        if (event.accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE
                || !Float.isFinite(value) || value < 10 || value > 50) {
            resetSamples();
            callback.waiting("Esperando una señal estable…");
            return;
        }

        if (event.timestamp - lastSample > MAX_GAP_NS) resetSamples();
        if (samples.isEmpty()) firstSample = event.timestamp;
        lastSample = event.timestamp;
        samples.add(value);
        long elapsed = lastSample - firstSample;
        float progress = Math.min(1f, (float) elapsed / CAPTURE_NS);
        int remaining = (int) Math.max(1, Math.ceil((CAPTURE_NS - elapsed) / 1_000_000_000.0));
        callback.progress(progress, remaining);
        if (elapsed >= CAPTURE_NS && samples.size() >= 15) {
            finish();
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private void finish() {
        Collections.sort(samples);
        int middle = samples.size() / 2;
        double median = samples.size() % 2 == 0
                ? (samples.get(middle - 1) + samples.get(middle)) / 2.0
                : samples.get(middle);
        long delay = Math.max(0, SystemClock.elapsedRealtimeNanos() - lastSample);
        Instant timestamp = Instant.now().minusNanos(delay);
        stop();
        callback.finished(median, timestamp);
    }

    private void timedOut() {
        String message = onWrist
                ? "No se recibió una señal estable. Ajusta la correa e inténtalo de nuevo."
                : "El reloj no detectó contacto con la muñeca. Ajusta la correa e inténtalo de nuevo.";
        stop();
        callback.failed(message);
    }

    private void resetSamples() {
        samples.clear();
        firstSample = 0;
        lastSample = 0;
    }
}
