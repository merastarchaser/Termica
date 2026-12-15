package local.termica.wear;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.view.View;
import android.view.animation.LinearInterpolator;

final class ThermalDial extends View {
    private static final int TRACK = 0xff4a3547;
    private static final int PEACH = 0xffffc393;
    private static final int ROSE = 0xffff8295;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean scanning;
    private final boolean complete;
    private float progress = -1;
    private float phase;
    private ValueAnimator spin;
    private Shader glow;
    private Shader gradient;

    ThermalDial(Context context, boolean scanning, boolean complete) {
        super(context);
        this.scanning = scanning;
        this.complete = complete;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void showProgress(float value) {
        progress = value;
        invalidate();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (scanning && ValueAnimator.areAnimatorsEnabled()) {
            spin = ValueAnimator.ofFloat(0, 360);
            spin.setDuration(1600);
            spin.setInterpolator(new LinearInterpolator());
            spin.setRepeatCount(ValueAnimator.INFINITE);
            spin.addUpdateListener(animation -> {
                phase = (float) animation.getAnimatedValue();
                if (progress < 0) invalidate();
            });
            spin.start();
        }
    }

    @Override protected void onDetachedFromWindow() {
        if (spin != null) {
            spin.cancel();
            spin = null;
        }
        super.onDetachedFromWindow();
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        float radius = Math.min(w, h) * 0.5f;
        glow = new RadialGradient(w / 2f, h / 2f, radius, 0xff322332, 0x00322332,
                Shader.TileMode.CLAMP);
        gradient = new SweepGradient(w / 2f, h / 2f,
                new int[] {ROSE, PEACH, 0xffc7a6fa, ROSE}, null);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float x = getWidth() / 2f;
        float y = getHeight() / 2f;
        float size = Math.min(x, y);
        float radius = size * 0.94f;

        paint.setStyle(Paint.Style.FILL);
        paint.setShader(glow);
        canvas.drawCircle(x, y, size, paint);
        paint.setShader(null);
        paint.setStrokeWidth(size * 0.025f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(TRACK);
        for (int index = 0; index < 36; index++) {
            double angle = index * Math.PI / 18;
            float dx = (float) Math.cos(angle);
            float dy = (float) Math.sin(angle);
            float inner = radius * (index % 3 == 0 ? 0.79f : 0.83f);
            canvas.drawLine(x + dx * inner, y + dy * inner,
                    x + dx * radius * 0.88f, y + dy * radius * 0.88f, paint);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(size * 0.045f);
        canvas.drawCircle(x, y, radius, paint);

        paint.setColor(Color.WHITE);
        paint.setShader(gradient);
        float sweep = complete ? 360 : scanning && progress >= 0 ? Math.max(4, progress * 360) : 76;
        float start = scanning && progress < 0 ? phase - 90 : -90;
        canvas.drawArc(x - radius, y - radius, x + radius, y + radius, start, sweep, false, paint);
        if (!scanning && !complete) {
            canvas.drawArc(x - radius, y - radius, x + radius, y + radius, 127, 32, false, paint);
        }
        paint.setShader(null);
    }
}
