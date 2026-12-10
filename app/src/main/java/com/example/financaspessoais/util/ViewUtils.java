package com.example.financaspessoais.util;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.widget.TextView;

/** Utilitários de interface reutilizados pelas telas. */
public final class ViewUtils {

    private ViewUtils() {
    }

    public static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }

    public static GradientDrawable circle(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);
        return drawable;
    }

    /** Mostra a inicial do nome dentro de um círculo colorido. */
    public static void bindAvatar(TextView view, String name, int color) {
        view.setBackground(circle(color));
        String initial = (name == null || name.isEmpty()) ? "?" : name.substring(0, 1).toUpperCase(Formatters.PT_BR);
        view.setText(initial);
    }
}
