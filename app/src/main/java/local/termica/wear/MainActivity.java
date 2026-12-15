package local.termica.wear;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.sqlite.SQLiteException;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.window.OnBackInvokedDispatcher;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import static local.termica.wear.ThermalUi.ACCENT;
import static local.termica.wear.ThermalUi.MUTED;
import static local.termica.wear.ThermalUi.TEXT;

public final class MainActivity extends Activity implements WristCapture.Callback {
    private static final int REQUEST_SENSOR = 10;
    private static final int PAGE_SIZE = 20;
    private static final int HOME_DIAL_SIZE = 104;
    private static final Locale SPANISH = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM uuuu", SPANISH);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss", SPANISH);

    private enum Screen { HOME, GUIDE, CAPTURE, RESULT, HISTORY, DETAIL, INFO, NOTICE }
    private ThermalUi ui;
    private ThermalStore store;
    private WristCapture capture;
    private Screen screen;
    private ThermalDial captureDial;
    private TextView captureNumber;
    private TextView captureCaption;
    private boolean startAfterPermission;
    private long readingId;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setTurnScreenOn(true);
        ui = new ThermalUi(this);
        store = new ThermalStore(this);
        capture = new WristCapture(getSystemService(SensorManager.class), this);
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::goBack);

        Screen saved = state == null ? Screen.HOME : Screen.valueOf(state.getString("screen"));
        switch (saved) {
            case GUIDE, CAPTURE -> showGuide();
            case HISTORY -> showHistory();
            case RESULT, DETAIL -> {
                ThermalStore.Reading reading = store.find(state.getLong("readingId"));
                if (reading == null) showHome();
                else showReading(reading, saved == Screen.RESULT);
            }
            case INFO -> showInfo();
            default -> showHome();
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putString("screen", screen.name());
        state.putLong("readingId", readingId);
        super.onSaveInstanceState(state);
    }

    @Override protected void onPause() {
        if (screen == Screen.CAPTURE) {
            releaseCapture();
            showGuide();
        }
        super.onPause();
    }

    @Override protected void onDestroy() {
        capture.stop();
        store.close();
        super.onDestroy();
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && startAfterPermission && screen == Screen.GUIDE) {
            startAfterPermission = false;
            startCapture();
        }
    }

    private void showHome() {
        List<ThermalStore.Reading> recent = store.page(null, 1);
        LinearLayout page = ui.page(0, 8);
        page.setGravity(Gravity.CENTER);
        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER);
        // Balance the empty space after the icon so the visible heading is centered.
        heading.setPaddingRelative(ui.dp(14), 0, 0, 0);
        TextView title = ui.text("Térmica", 21, TEXT, "sans-serif-medium");
        title.setAccessibilityHeading(true);
        heading.addView(title);
        ImageButton info = new ImageButton(this);
        info.setImageResource(R.drawable.ic_info);
        info.setScaleType(ImageView.ScaleType.CENTER);
        info.setContentDescription("Acerca de");
        info.setTooltipText("Acerca de");
        info.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33ffffff), null,
                ui.shape(Color.WHITE, 24, 0)));
        info.setPadding(0, 0, 0, 0);
        info.setOnClickListener(view -> showInfo());
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(ui.dp(48), ui.dp(48));
        infoParams.setMarginStart(-ui.dp(10));
        heading.addView(info, infoParams);
        page.addView(heading, new LinearLayout.LayoutParams(-2, -2));
        FrameLayout gauge;
        if (recent.isEmpty()) {
            gauge = dial(HOME_DIAL_SIZE, false, false);
            ImageView icon = new ImageView(this);
            icon.setImageResource(R.drawable.ic_termica);
            gauge.addView(icon, new FrameLayout.LayoutParams(ui.dp(48), ui.dp(48), Gravity.CENTER));
        } else {
            gauge = valueDial(recent.getFirst(), HOME_DIAL_SIZE, "ÚLTIMA");
        }
        ui.add(page, gauge, HOME_DIAL_SIZE, HOME_DIAL_SIZE, 0);
        ui.pair(page, "Medir", this::showGuide, "Historial", this::showHistory);
        present(Screen.HOME, page);
    }

    private void showGuide() {
        LinearLayout page = ui.page(0, 0);
        page.setGravity(Gravity.CENTER);
        ui.eyebrow(page, "CAPTURA MANUAL");
        ui.title(page, "Prepara la muñeca", 2);
        ui.caption(page, "Ajusta la correa y mantén la muñeca quieta.", 4);
        ui.button(page, "Iniciar", true, 8, this::requestCapture);
        ui.add(page, ui.button("Volver", false, this::goBack), 108, -1, 5);
        present(Screen.GUIDE, page);
    }

    private void requestCapture() {
        if (!capture.available()) {
            failed("Este reloj no expone el sensor de muñeca compatible.");
        } else if (checkSelfPermission(WristCapture.PERMISSION) == PackageManager.PERMISSION_GRANTED) {
            startCapture();
        } else {
            requestPermissions(new String[] {WristCapture.PERMISSION}, REQUEST_SENSOR);
        }
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] grants) {
        super.onRequestPermissionsResult(code, permissions, grants);
        if (code != REQUEST_SENSOR || screen != Screen.GUIDE) return;
        if (grants.length > 0 && grants[0] == PackageManager.PERMISSION_GRANTED) {
            if (hasWindowFocus()) startCapture();
            else startAfterPermission = true;
        } else if (grants.length > 0) {
            notice("Permiso de temperatura",
                    "Activa el acceso a la temperatura de la piel en los permisos de Térmica.",
                    "Abrir ajustes", () -> {
                        showGuide();
                        startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", getPackageName(), null)));
                    });
        }
    }

    private void startCapture() {
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        LinearLayout page = ui.page(0, 10);
        page.setGravity(Gravity.CENTER);
        ui.eyebrow(page, "EN MEDICIÓN");
        FrameLayout gauge = dial(104, true, false);
        captureDial = (ThermalDial) gauge.getChildAt(0);
        LinearLayout label = ui.page(0, 0);
        label.setGravity(Gravity.CENTER);
        captureNumber = ui.text("···", 29, TEXT, "sans-serif-light");
        label.addView(captureNumber);
        gauge.addView(label, new FrameLayout.LayoutParams(-1, -1));
        ui.add(page, gauge, 104, 104, 3);
        captureCaption = ui.text("Preparando el sensor…", 13, MUTED, "sans-serif");
        captureCaption.setLines(2);
        ui.add(page, captureCaption, -1, 3);
        ui.add(page, ui.button("Cancelar", false, this::goBack), 100, -1, 3);
        present(Screen.CAPTURE, page);
        capture.start();
    }

    @Override public void waiting(String message) {
        if (screen != Screen.CAPTURE) return;
        captureDial.showProgress(-1);
        if (!"···".contentEquals(captureNumber.getText())) captureNumber.setText("···");
        setCaptureCaption(message);
    }

    @Override public void progress(float fraction, int remaining) {
        if (screen != Screen.CAPTURE) return;
        captureDial.showProgress(fraction);
        String label = remaining + " s";
        if (!label.contentEquals(captureNumber.getText())) captureNumber.setText(label);
        setCaptureCaption("Mantén la muñeca quieta");
    }

    private void setCaptureCaption(String label) {
        if (!label.contentEquals(captureCaption.getText())) captureCaption.setText(label);
    }

    @Override public void finished(double celsius, Instant capturedAt) {
        releaseCapture();
        ThermalStore.Reading reading;
        try {
            reading = store.add(celsius, capturedAt, ZoneId.systemDefault().getRules().getOffset(capturedAt));
        } catch (SQLiteException exception) {
            notice("Lectura sin guardar", temperature(celsius) + " · No se pudo escribir en el historial.",
                    "Volver a medir", this::showGuide);
            return;
        }
        showReading(reading, true);
        getWindow().getDecorView().performHapticFeedback(HapticFeedbackConstants.CONFIRM);
    }

    @Override public void failed(String message) {
        releaseCapture();
        notice("Medición no disponible", message, "Volver a medir", this::showGuide);
    }

    private void releaseCapture() {
        capture.stop();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private void showReading(ThermalStore.Reading reading, boolean newReading) {
        readingId = reading.id();
        LinearLayout page = ui.page(26, 31);
        ui.eyebrow(page, newReading ? "LECTURA GUARDADA" : "DETALLE DE LECTURA");
        ui.add(page, valueDial(reading, 106, "PIEL"), 106, 106, 3);
        TextView date = ui.text(DATE.format(reading.time()), 15, TEXT, "sans-serif-medium");
        ui.add(page, date, -1, 2);
        ui.caption(page, timeWithOffset(reading), 0);
        ui.button(page, newReading ? "Historial" : "Volver al historial", true, 7, this::showHistory);
        if (newReading) ui.button(page, "Inicio", false, 5, this::showHome);
        present(newReading ? Screen.RESULT : Screen.DETAIL, page);
    }

    private void showHistory() {
        LinearLayout page = ui.page(31, 29);
        ui.eyebrow(page, "TUS REGISTROS");
        ui.title(page, "Historial", 1);
        List<ThermalStore.Reading> recent = store.page(null, 7);
        if (recent.isEmpty()) {
            ui.caption(page, "Tu primera lectura aparecerá aquí con su fecha y hora.", 9);
            ui.button(page, "Medir", true, 13, this::showGuide);
            ui.button(page, "Inicio", false, 5, this::showHome);
        } else {
            if (recent.size() >= 2) {
                ui.caption(page, "Últimas " + recent.size() + " lecturas", 4);
                ui.add(page, new TrendChart(this, recent), 150, 40, 3);
            }
            appendHistory(page, null);
        }
        present(Screen.HISTORY, page);
    }

    private void appendHistory(LinearLayout page, ThermalStore.Reading before) {
        List<ThermalStore.Reading> readings = store.page(before, PAGE_SIZE + 1);
        int count = Math.min(PAGE_SIZE, readings.size());
        for (int i = 0; i < count; i++) {
            ThermalStore.Reading reading = readings.get(i);
            TextView card = ui.button(temperature(reading.celsius()) + "\n"
                    + DATE.format(reading.time()) + " · " + TIME.format(reading.time()),
                    false, () -> showReading(reading, false));
            card.setPadding(ui.dp(6), ui.dp(8), ui.dp(6), ui.dp(8));
            ui.add(page, card, -1, 5);
        }
        if (readings.size() > count) {
            TextView more = ui.button("Ver anteriores", false, () -> {
                page.removeViewAt(page.getChildCount() - 2);
                page.removeViewAt(page.getChildCount() - 1);
                appendHistory(page, readings.get(count - 1));
            });
            ui.add(page, more, 154, -1, 7);
        }
        ui.button(page, "Inicio", false, 7, this::showHome);
    }

    private void showInfo() {
        LinearLayout page = ui.page(32, 34);
        ui.eyebrow(page, "TÉRMICA");
        ui.title(page, "Sobre la lectura", 2);
        ui.caption(page, "Mide la superficie de la piel en la muñeca. El ajuste de la correa y el ambiente influyen en la lectura.", 6);
        ui.caption(page, "El valor resume 10 s de muestras. Úsalo para observar tendencias personales.", 6);
        ui.caption(page, "Las lecturas se guardan solo en este reloj.", 6);
        ui.button(page, "Inicio", true, 9, this::showHome);
        present(Screen.INFO, page);
    }

    private void notice(String title, String detail, String action, Runnable callback) {
        LinearLayout page = ui.page(31, 34);
        ui.eyebrow(page, "TÉRMICA");
        ui.title(page, title, 4);
        ui.caption(page, detail, 6);
        ui.button(page, action, true, 9, callback);
        ui.button(page, "Inicio", false, 5, this::showHome);
        present(Screen.NOTICE, page);
    }

    private FrameLayout dial(int size, boolean scanning, boolean complete) {
        FrameLayout frame = new FrameLayout(this);
        frame.addView(new ThermalDial(this, scanning, complete),
                new FrameLayout.LayoutParams(ui.dp(size), ui.dp(size)));
        return frame;
    }

    private FrameLayout valueDial(ThermalStore.Reading reading, int size, String tag) {
        FrameLayout frame = dial(size, false, true);
        LinearLayout label = ui.page(0, 0);
        label.setGravity(Gravity.CENTER);
        String number = String.format(SPANISH, "%.1f", reading.celsius());
        label.addView(ui.text(number, 33, TEXT, "sans-serif-light"));
        TextView unit = ui.text("°C  ·  " + tag, 9, ACCENT, "sans-serif-medium");
        unit.setLetterSpacing(0.08f);
        label.addView(unit);
        label.setContentDescription(temperature(reading.celsius()) + ", " + tag);
        label.setScreenReaderFocusable(true);
        frame.addView(label, new FrameLayout.LayoutParams(-1, -1));
        return frame;
    }

    private void present(Screen next, LinearLayout page) {
        screen = next;
        View content = switch (next) {
            case HOME, GUIDE, CAPTURE -> page;
            default -> ui.scroll(page);
        };
        content.setBackgroundColor(ThermalUi.BACKGROUND);
        content.setFocusableInTouchMode(true);
        setContentView(content);
        content.requestFocus();
        ui.enter(page);
    }

    private void goBack() {
        startAfterPermission = false;
        switch (screen) {
            case HOME -> finish();
            case CAPTURE -> {
                releaseCapture();
                showGuide();
            }
            case DETAIL -> showHistory();
            case NOTICE -> showGuide();
            default -> showHome();
        }
    }

    private static String temperature(double value) {
        return String.format(SPANISH, "%.1f °C", value);
    }

    private static String timeWithOffset(ThermalStore.Reading reading) {
        String offset = reading.time().getOffset().getId();
        return TIME.format(reading.time()) + (offset.equals("Z") ? " UTC" : " UTC" + offset);
    }
}
