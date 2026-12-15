package local.termica.wear;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

import java.util.List;

final class TrendChart extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path line = new Path();
    private final Path fill = new Path();
    private final List<ThermalStore.Reading> readings;
    private final float[] x;
    private final float[] y;
    private final float density;
    private float top;
    private float bottom;
    private Shader shade;

    TrendChart(Context context, List<ThermalStore.Reading> newestFirst) {
        super(context);
        readings = List.copyOf(newestFirst.reversed());
        x = new float[readings.size()];
        y = new float[readings.size()];
        density = getResources().getDisplayMetrics().density;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        float left = 8 * density;
        float right = width - left;
        top = 6 * density;
        bottom = height - top;
        if (bottom <= top) return;
        double low = readings.stream().mapToDouble(ThermalStore.Reading::celsius).min().orElseThrow();
        double high = readings.stream().mapToDouble(ThermalStore.Reading::celsius).max().orElseThrow();
        double span = Math.max(high - low, 1.0);
        double lowerBound = (high + low - span) / 2;

        line.rewind();
        for (int i = 0; i < readings.size(); i++) {
            x[i] = left + i * (right - left) / (readings.size() - 1);
            y[i] = (float) (bottom - (readings.get(i).celsius() - lowerBound) / span * (bottom - top));
            if (i == 0) line.moveTo(x[i], y[i]);
            else line.lineTo(x[i], y[i]);
        }

        fill.set(line);
        fill.lineTo(right, bottom);
        fill.lineTo(left, bottom);
        fill.close();
        shade = new LinearGradient(0, top, 0, bottom, 0x66ffa992, 0x00ffa992,
                Shader.TileMode.CLAMP);
    }

    @Override protected void onDraw(Canvas canvas) {
        if (bottom <= top) return;
        paint.setColor(0xff513d4d);
        paint.setStrokeWidth(density);
        for (int i = 0; i <= 2; i++) {
            float grid = top + (bottom - top) * i / 2;
            canvas.drawLine(x[0], grid, x[x.length - 1], grid, paint);
        }

        paint.setShader(shade);
        canvas.drawPath(fill, paint);
        paint.setShader(null);
        paint.setColor(0xffffc393);
        paint.setStrokeWidth(2 * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawPath(line, paint);
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < readings.size(); i++) {
            canvas.drawCircle(x[i], y[i], (i == readings.size() - 1 ? 3 : 2) * density, paint);
        }
    }
}
