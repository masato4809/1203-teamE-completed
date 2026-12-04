package jp.co.jri.internship.fintech_sample1;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class ExpensePieChartView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();

    private final List<String> labels = new ArrayList<>();
    private final List<Long> values = new ArrayList<>();

    private final int[] colors = {
            Color.rgb(66, 165, 245),   // ブルー
            Color.rgb(255, 167, 38),   // オレンジ
            Color.rgb(102, 187, 106),  // グリーン
            Color.rgb(239, 83, 80),    // レッド
            Color.rgb(171, 71, 188),   // パープル
            Color.rgb(38, 198, 218),   // シアン
            Color.rgb(255, 202, 40),   // アンバー
            Color.rgb(141, 110, 99),   // ブラウン
            Color.rgb(120, 144, 156),  // ブルーグレー
            Color.rgb(236, 64, 122)    // ピンク
    };

    private final NumberFormat numberFormat =
            NumberFormat.getIntegerInstance(Locale.JAPAN);

    public ExpensePieChartView(Context context) {
        super(context);
    }

    public ExpensePieChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setData(List<String> newLabels, List<Long> newValues) {
        labels.clear();
        values.clear();
        if (newLabels != null && newValues != null) {
            int size = Math.min(newLabels.size(), newValues.size());
            for (int i = 0; i < size; i++) {
                labels.add(newLabels.get(i));
                values.add(newValues.get(i));
            }
        }
        requestLayout();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        float density = getResources().getDisplayMetrics().density;

        int desiredHeight;
        if (labels.isEmpty()) {
            desiredHeight = (int) (120f * density);
        } else {
            // 円グラフ領域＋上下余白のみの高さを確保
            float circleArea = 240f * density;
            float padding = (12f + 12f) * density;
            desiredHeight = (int) (circleArea + padding);
        }

        int resolvedHeight = resolveSize(desiredHeight, heightMeasureSpec);
        setMeasuredDimension(width, resolvedHeight);
    }

    private String formatYen(long amount) {
        return numberFormat.format(amount) + "円";
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float density = getResources().getDisplayMetrics().density;
        float scaledDensity = getResources().getDisplayMetrics().scaledDensity;

        float width = getWidth();
        float height = getHeight();

        long total = 0L;
        for (long value : values) {
            total += value;
        }

        if (labels.isEmpty() || total <= 0L) {
            paint.setColor(Color.DKGRAY);
            paint.setTextSize(16f * scaledDensity);
            paint.setTextAlign(Paint.Align.CENTER);

            canvas.drawText(
                    "表示する支出データがありません",
                    width / 2f,
                    height / 2f,
                    paint
            );
            return;
        }

        float topPadding = 12f * density;
        float bottomPadding = 12f * density;

        float diameter = Math.min(
                width - 32f * density,
                height - topPadding - bottomPadding
        );

        float minDiameter = 120f * density;
        if (diameter < minDiameter) {
            diameter = Math.min(width - 32f * density, minDiameter);
        }

        if (diameter <= 0f) {
            return;
        }

        float centerX = width / 2f;
        float centerY = topPadding + diameter / 2f;
        float radius = diameter / 2f;

        bounds.set(
                centerX - radius,
                centerY - radius,
                centerX + radius,
                centerY + radius
        );

        float startAngle = -90f;

        for (int i = 0; i < values.size(); i++) {
            long value = values.get(i);
            if (value <= 0L) {
                continue;
            }

            float sweepAngle = (float) (360.0 * value / total);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(colors[i % colors.length]);

            canvas.drawArc(
                    bounds,
                    startAngle,
                    sweepAngle,
                    true,
                    paint
            );

            startAngle += sweepAngle;
        }

        float holeRadius = radius * 0.65f;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(centerX, centerY, holeRadius, paint);

        List<Callout> leftCallouts = new ArrayList<>();
        List<Callout> rightCallouts = new ArrayList<>();

        startAngle = -90f;

        for (int i = 0; i < values.size(); i++) {
            long value = values.get(i);
            if (value <= 0L) {
                continue;
            }

            float sweepAngle = (float) (360.0 * value / total);

            double middleAngle = Math.toRadians(
                    startAngle + sweepAngle / 2f
            );

            float cos = (float) Math.cos(middleAngle);
            float sin = (float) Math.sin(middleAngle);

            String amountText = formatYen(value);

            float textSize = 10f * scaledDensity;
            paint.setTextSize(textSize);
            paint.setFakeBoldText(true);

            float textWidth = Math.max(
                    paint.measureText(labels.get(i)),
                    paint.measureText(amountText)
            );

            float lineHeight = paint.descent() - paint.ascent();
            float labelRadius = radius * 0.825f;
            float ringThickness = radius - holeRadius;

            float availableArcWidth = (float) (
                    2.0 * labelRadius
                            * Math.sin(
                            Math.toRadians(
                                    Math.min(sweepAngle, 180f) / 2f
                            )
                    )
            );

            boolean fitsInside =
                    sweepAngle >= 25f
                            && textWidth + 8f * density <= availableArcWidth
                            && lineHeight * 2f <= ringThickness;

            if (fitsInside) {
                float x = centerX + labelRadius * cos;
                float y = centerY + labelRadius * sin;

                paint.setColor(Color.WHITE);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setShadowLayer(
                        2f * density,
                        0f,
                        density,
                        Color.DKGRAY
                );

                canvas.drawText(
                        labels.get(i),
                        x,
                        y - 2f * density,
                        paint
                );

                canvas.drawText(
                        amountText,
                        x,
                        y + lineHeight,
                        paint
                );

                paint.clearShadowLayer();

            } else {
                Callout callout = new Callout(
                        i,
                        centerX + radius * cos,
                        centerY + radius * sin
                );

                if (cos >= 0f) {
                    rightCallouts.add(callout);
                } else {
                    leftCallouts.add(callout);
                }
            }

            startAngle += sweepAngle;
        }

        paint.clearShadowLayer();
        paint.setFakeBoldText(false);

        drawCallouts(
                canvas,
                leftCallouts,
                false,
                centerX,
                centerY,
                radius,
                width,
                density,
                scaledDensity
        );

        drawCallouts(
                canvas,
                rightCallouts,
                true,
                centerX,
                centerY,
                radius,
                width,
                density,
                scaledDensity
        );

        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(Color.DKGRAY);
        paint.setTextSize(10f * scaledDensity);
        paint.setFakeBoldText(false);

        canvas.drawText(
                "支出合計",
                centerX,
                centerY - 5f * density,
                paint
        );

        String totalText = formatYen(total);
        float totalTextSize = 20f * scaledDensity;

        paint.setFakeBoldText(true);
        paint.setTextSize(totalTextSize);

        float maxTextWidth = holeRadius * 1.75f;
        float measuredWidth = paint.measureText(totalText);

        if (measuredWidth > maxTextWidth && measuredWidth > 0f) {
            paint.setTextSize(
                    totalTextSize * maxTextWidth / measuredWidth
            );
        }

        paint.setTextSize(paint.getTextSize() * 0.75f);

        canvas.drawText(
                totalText,
                centerX,
                centerY + 20f * density,
                paint
        );

        paint.setFakeBoldText(false);
    }

    private static class Callout {
        final int index;
        final float startX;
        final float startY;

        Callout(int index, float startX, float startY) {
            this.index = index;
            this.startX = startX;
            this.startY = startY;
        }
    }

    private void drawCallouts(
            Canvas canvas,
            List<Callout> callouts,
            boolean rightSide,
            float centerX,
            float centerY,
            float radius,
            float viewWidth,
            float density,
            float scaledDensity
    ) {
        if (callouts.isEmpty()) {
            return;
        }

        Collections.sort(
                callouts,
                (a, b) -> Float.compare(a.startY, b.startY)
        );

        float circleEdgeX = rightSide
                ? centerX + radius
                : centerX - radius;

        float textEdgeX = rightSide
                ? viewWidth - 4f * density
                : 4f * density;

        float availableWidth = rightSide
                ? textEdgeX - circleEdgeX - 6f * density
                : circleEdgeX - textEdgeX - 6f * density;

        if (availableWidth <= 0f) {
            return;
        }

        float textSize = 10f * scaledDensity;

        float spacing = Math.min(
                30f * density,
                radius * 2f / callouts.size()
        );

        float firstY = centerY
                - spacing * (callouts.size() - 1) / 2f;

        for (int i = 0; i < callouts.size(); i++) {
            Callout callout = callouts.get(i);

            float labelY = firstY + i * spacing;

            float lineEndX = rightSide
                    ? circleEdgeX + 3f * density
                    : circleEdgeX - 3f * density;

            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(colors[callout.index % colors.length]);
            paint.setStrokeWidth(1.5f * density);

            canvas.drawLine(
                    callout.startX,
                    callout.startY,
                    lineEndX,
                    labelY,
                    paint
            );

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.DKGRAY);
            paint.setTextSize(textSize);

            String label = labels.get(callout.index);
            String amount = formatYen(values.get(callout.index));

            float requiredWidth = Math.max(
                    paint.measureText(label),
                    paint.measureText(amount)
            );

            if (requiredWidth > availableWidth && requiredWidth > 0f) {
                paint.setTextSize(
                        textSize * availableWidth / requiredWidth
                );
            }

            float lineHeight = paint.descent() - paint.ascent();
            float textX;

            if (rightSide) {
                paint.setTextAlign(Paint.Align.LEFT);
                textX = lineEndX + 3f * density;
            } else {
                paint.setTextAlign(Paint.Align.RIGHT);
                textX = lineEndX - 3f * density;
            }

            canvas.drawText(
                    label,
                    textX,
                    labelY - 2f * density,
                    paint
            );

            canvas.drawText(
                    amount,
                    textX,
                    labelY + lineHeight,
                    paint
            );
        }
    }
}