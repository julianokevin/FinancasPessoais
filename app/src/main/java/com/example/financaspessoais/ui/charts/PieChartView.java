package com.example.financaspessoais.ui.charts;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Gráfico de rosca (donut) desenhado com Canvas, com animação de entrada. */
public class PieChartView extends View {

    public static class Slice {
        final long value;
        final int color;

        public Slice(long value, int color) {
            this.value = value;
            this.color = color;
        }
    }

    private final List<Slice> slices = new ArrayList<>();
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subtitlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private String centerTitle = "";
    private String centerSubtitle = "";
    private float progress = 1f;
    private float baseTitleSize;

    public PieChartView(Context context) {
        super(context);
        init();
    }

    public PieChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PieChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.BUTT);

        baseTitleSize = sp(18);
        titlePaint.setTextAlign(Paint.Align.CENTER);
        titlePaint.setColor(Color.parseColor("#212121"));
        titlePaint.setTypeface(Typeface.DEFAULT_BOLD);
        titlePaint.setTextSize(baseTitleSize);

        subtitlePaint.setTextAlign(Paint.Align.CENTER);
        subtitlePaint.setColor(Color.parseColor("#757575"));
        subtitlePaint.setTextSize(sp(12));
    }

    public void setData(List<Slice> data, String title, String subtitle) {
        slices.clear();
        slices.addAll(data);
        centerTitle = title;
        centerSubtitle = subtitle;
        animateIn();
    }

    private void animateIn() {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(800);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            progress = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        float availableW = getWidth() - getPaddingLeft() - getPaddingRight();
        float availableH = getHeight() - getPaddingTop() - getPaddingBottom();
        float size = Math.min(availableW, availableH);
        if (size <= 0) return;

        float stroke = size * 0.17f;
        float left = getPaddingLeft() + (availableW - size) / 2f + stroke / 2f;
        float top = getPaddingTop() + (availableH - size) / 2f + stroke / 2f;
        rect.set(left, top, left + size - stroke, top + size - stroke);
        arcPaint.setStrokeWidth(stroke);

        long total = 0;
        for (Slice s : slices) total += s.value;

        if (total <= 0) {
            arcPaint.setColor(Color.parseColor("#E0E0E0"));
            canvas.drawOval(rect, arcPaint);
        } else {
            float start = -90f;
            for (Slice s : slices) {
                float sweep = 360f * s.value / total * progress;
                arcPaint.setColor(s.color);
                canvas.drawArc(rect, start, sweep, false, arcPaint);
                start += sweep;
            }
        }

        // Texto central (reduz a fonte se não couber no "furo" da rosca)
        float innerDiameter = size - 2 * stroke;
        titlePaint.setTextSize(baseTitleSize);
        float textWidth = titlePaint.measureText(centerTitle);
        if (textWidth > innerDiameter * 0.85f) {
            titlePaint.setTextSize(baseTitleSize * (innerDiameter * 0.85f) / textWidth);
        }
        float cx = rect.centerX();
        float cy = rect.centerY();
        canvas.drawText(centerTitle, cx, cy, titlePaint);
        canvas.drawText(centerSubtitle, cx, cy + sp(18), subtitlePaint);
    }

    private float sp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, getResources().getDisplayMetrics());
    }
}
