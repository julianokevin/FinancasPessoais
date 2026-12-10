package com.example.financaspessoais.ui.charts;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.financaspessoais.R;
import com.example.financaspessoais.util.Formatters;

import java.util.ArrayList;
import java.util.List;

/** Gráfico de barras agrupadas (receitas x despesas por mês) desenhado com Canvas. */
public class BarChartView extends View {

    public static class Group {
        final String label;
        final long income;
        final long expense;

        public Group(String label, long income, long expense) {
            this.label = label;
            this.income = income;
            this.expense = expense;
        }
    }

    private final List<Group> groups = new ArrayList<>();
    private final Paint incomePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint expensePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float progress = 1f;

    public BarChartView(Context context) {
        super(context);
        init();
    }

    public BarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        incomePaint.setColor(ContextCompat.getColor(getContext(), R.color.income));
        expensePaint.setColor(ContextCompat.getColor(getContext(), R.color.expense));

        gridPaint.setColor(Color.parseColor("#E0E0E0"));
        gridPaint.setStrokeWidth(dp(1));

        labelPaint.setColor(Color.parseColor("#616161"));
        labelPaint.setTextSize(sp(12));
        labelPaint.setTextAlign(Paint.Align.CENTER);

        axisTextPaint.setColor(Color.parseColor("#9E9E9E"));
        axisTextPaint.setTextSize(sp(10));
    }

    public void setData(List<Group> data) {
        groups.clear();
        groups.addAll(data);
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
        if (groups.isEmpty()) return;

        float left = getPaddingLeft();
        float right = getWidth() - getPaddingRight();
        float top = getPaddingTop() + sp(16);
        float bottom = getHeight() - getPaddingBottom() - sp(20);
        float chartHeight = bottom - top;
        if (chartHeight <= 0) return;

        long max = 0;
        for (Group g : groups) {
            max = Math.max(max, Math.max(g.income, g.expense));
        }

        // linhas de grade
        for (int i = 0; i <= 4; i++) {
            float y = bottom - chartHeight * i / 4f;
            canvas.drawLine(left, y, right, y, gridPaint);
        }
        if (max > 0) {
            canvas.drawText(Formatters.compactMoney(max), left, top - sp(4), axisTextPaint);
        } else {
            max = 1;
        }

        float groupWidth = (right - left) / groups.size();
        float barWidth = groupWidth * 0.28f;
        float gap = groupWidth * 0.06f;
        float radius = dp(4);

        for (int i = 0; i < groups.size(); i++) {
            Group g = groups.get(i);
            float cx = left + groupWidth * (i + 0.5f);

            float incomeH = chartHeight * g.income / max * progress;
            float expenseH = chartHeight * g.expense / max * progress;

            float incomeLeft = cx - gap / 2f - barWidth;
            canvas.drawRoundRect(incomeLeft, bottom - incomeH, incomeLeft + barWidth, bottom,
                    radius, radius, incomePaint);

            float expenseLeft = cx + gap / 2f;
            canvas.drawRoundRect(expenseLeft, bottom - expenseH, expenseLeft + barWidth, bottom,
                    radius, radius, expensePaint);

            canvas.drawText(g.label, cx, bottom + sp(16), labelPaint);
        }
    }

    private float dp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    private float sp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, getResources().getDisplayMetrics());
    }
}
