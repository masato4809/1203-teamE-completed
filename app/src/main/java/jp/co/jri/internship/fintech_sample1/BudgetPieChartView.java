package jp.co.jri.internship.fintech_sample1;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import java.util.Locale;

public class BudgetPieChartView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String[] labels = {"生活費", "遊興費", "貯蓄", "投資"};
    private final int[] colors = {
            Color.rgb(66, 165, 245), Color.rgb(255, 167, 38),
            Color.rgb(102, 187, 106), Color.rgb(171, 71, 188)
    };
    private final float[] values = {50f, 20f, 20f, 10f};

    public BudgetPieChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setValues(float[] newValues) {
        if (newValues.length != values.length) return;
        System.arraycopy(newValues, 0, values, 0, values.length);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float density = getResources().getDisplayMetrics().density;
        float scaledDensity = getResources().getDisplayMetrics().scaledDensity;
        float diameter = Math.min(getHeight() - 24f * density, getWidth() - 32f * density);
        if (diameter <= 0f) return;
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        RectF bounds = new RectF(centerX - diameter / 2f, centerY - diameter / 2f,
                centerX + diameter / 2f, centerY + diameter / 2f);
        float total = 0f;
        for (float value : values) total += value;
        if (total <= 0f) return;

        float startAngle = -90f;
        float labelSize = Math.min(14f * scaledDensity, diameter / 14f);
        for (int i = 0; i < values.length; i++) {
            if (values[i] <= 0f) continue;
            float sweepAngle = 360f * values[i] / total;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(colors[i]);
            canvas.drawArc(bounds, startAngle, sweepAngle, true, paint);

            double middleAngle = Math.toRadians(startAngle + sweepAngle / 2f);
            float labelRadius = diameter * 0.31f;
            float x = centerX + labelRadius * (float) Math.cos(middleAngle);
            float y = centerY + labelRadius * (float) Math.sin(middleAngle);
            paint.setColor(Color.WHITE);
            paint.setTextSize(labelSize);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setShadowLayer(2f * density, 0f, density, Color.DKGRAY);
            canvas.drawText(labels[i], x, y - labelSize * 0.15f, paint);
            canvas.drawText(String.format(Locale.JAPAN, "%.0f%%", values[i] / total * 100f),
                    x, y + labelSize * 0.95f, paint);
            paint.clearShadowLayer();
            startAngle += sweepAngle;
        }
    }
}
