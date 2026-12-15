package local.termica.wear;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

final class ThermalUi {
    static final int BACKGROUND = 0xff110e16;
    static final int PANEL = 0xff251d2b;
    static final int BORDER = 0xff433447;
    static final int TEXT = 0xfffcf1f6;
    static final int MUTED = 0xffcbbcc9;
    static final int ACCENT = 0xffffc393;
    static final int INK = 0xff301b14;
    private final Context context;
    private final int width;

    ThermalUi(Context context) {
        this.context = context;
        width = Math.min(182, context.getResources().getConfiguration().screenWidthDp - 44);
    }

    int dp(float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    ScrollView scroll(LinearLayout content) {
        ScrollView scroll = new ScrollView(context) {
            @Override public boolean onGenericMotionEvent(MotionEvent event) {
                if (event.isFromSource(InputDevice.SOURCE_ROTARY_ENCODER)
                        && event.getActionMasked() == MotionEvent.ACTION_SCROLL) {
                    scrollBy(0, Math.round(-event.getAxisValue(MotionEvent.AXIS_SCROLL) * dp(28)));
                    return true;
                }
                return super.onGenericMotionEvent(event);
            }
        };
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFocusableInTouchMode(true);
        scroll.setClipToPadding(false);
        scroll.setBackgroundColor(BACKGROUND);
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    LinearLayout page(int top, int bottom) {
        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        page.setPadding(0, dp(top), 0, dp(bottom));
        return page;
    }

    TextView text(CharSequence value, float size, int color, String family) {
        TextView view = new TextView(context);
        view.setGravity(Gravity.CENTER);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.create(family, Typeface.NORMAL));
        return view;
    }

    void add(LinearLayout parent, View child, int height, int gap) {
        add(parent, child, width, height, gap);
    }

    void add(LinearLayout parent, View child, int width, int height, int gap) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(width),
                height < 0 ? ViewGroup.LayoutParams.WRAP_CONTENT : dp(height));
        params.topMargin = dp(gap);
        parent.addView(child, params);
    }

    void eyebrow(LinearLayout parent, String title) {
        TextView label = text(title, 10, ACCENT, "sans-serif-medium");
        label.setLetterSpacing(0.15f);
        add(parent, label, -1, 0);
    }

    void title(LinearLayout parent, String title, int gap) {
        TextView header = text(title, 21, TEXT, "sans-serif-medium");
        header.setAccessibilityHeading(true);
        add(parent, header, -1, gap);
    }

    void caption(LinearLayout parent, String value, int gap) {
        TextView caption = text(value, 13, MUTED, "sans-serif");
        caption.setLineSpacing(dp(1), 1);
        add(parent, caption, -1, gap);
    }

    TextView button(String label, boolean primary, Runnable action) {
        TextView button = text(label, 14, primary ? INK : TEXT, "sans-serif-medium");
        button.setPadding(dp(7), dp(5), dp(7), dp(5));
        button.setMinHeight(dp(48));
        button.setFocusable(true);
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(primary ? 0x33301b14 : 0x33ffffff),
                shape(primary ? ACCENT : PANEL, 24, primary ? 0 : BORDER), null));
        button.setOnClickListener(view -> action.run());
        button.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host,
                    android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Button");
            }
        });
        return button;
    }

    void button(LinearLayout page, String label, boolean primary, int gap, Runnable action) {
        add(page, button(label, primary, action), 154, -1, gap);
    }

    void pair(LinearLayout page, String primary, Runnable first, String secondary, Runnable second) {
        LinearLayout row = new LinearLayout(context);
        TextView left = button(primary, true, first);
        TextView right = button(secondary, false, second);
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(0, -1, 1);
        leftParams.rightMargin = dp(6);
        row.addView(left, leftParams);
        row.addView(right, new LinearLayout.LayoutParams(0, -1, 1));
        add(page, row, Math.min(width, 148), -1, 2);
    }

    GradientDrawable shape(int color, float radius, int stroke) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        if (stroke != 0) shape.setStroke(dp(1), stroke);
        return shape;
    }

    void enter(View content) {
        if (!ValueAnimator.areAnimatorsEnabled()) return;
        content.setAlpha(0.2f);
        content.setTranslationY(dp(5));
        content.animate().alpha(1).translationY(0).setDuration(180).start();
    }
}
