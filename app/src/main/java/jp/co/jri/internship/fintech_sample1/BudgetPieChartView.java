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

public class BudgetPieChartView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();

    private final String[] labels = {
            "生活費",
            "遊興費",
            "貯蓄",
            "投資"
    };

    private final int[] colors = {
            Color.rgb(66, 165, 245),  // 生活費
            Color.rgb(255, 167, 38),  // 遊興費
            Color.rgb(102, 187, 106), // 貯蓄
            Color.rgb(171, 71, 188)   // 投資
    };

    // ダミーのおすすめ金額。単位は円
    private final long[] values = {
            50000L,
            20000L,
            30000L,
            10000L
    };

    private final NumberFormat numberFormat =
            NumberFormat.getIntegerInstance(Locale.JAPAN);

    public BudgetPieChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * 既存の呼び出し元との互換用。
     *
     * 今回はダミー金額を表示するため、
     * 予算入力画面からこのメソッドを呼び出さないでください。
     */
    public void setValues(float[] newValues) {
        if (newValues == null || newValues.length != values.length) {
            return;
        }

        for (float value : newValues) {
            if (Float.isNaN(value)
                    || Float.isInfinite(value)
                    || value < 0f
                    || value > Integer.MAX_VALUE) {
                return;
            }
        }

        for (int i = 0; i < values.length; i++) {
            values[i] = Math.round(newValues[i]);
        }

        invalidate();
    }

    // 金額を「50,000円」の形式にする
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

        // グラフの下に4行分の一覧のスペースを確保
        float topPadding = 12f * density;
        float bottomPadding = 12f * density;
        float gap = 16f * density;
        float rowHeight = Math.max(
                32f * density,
                20f * scaledDensity
        );
        float legendHeight = rowHeight * labels.length;

        // 円の大きさは以前の計算のまま
        float diameter = Math.min(
                width - 32f * density,
                height - topPadding - bottomPadding - gap - legendHeight
        );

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

        // 全ジャンルのおすすめ金額を合計
        long total = 0L;

        for (long value : values) {
            total += value;
        }

        if (total <= 0L) {
            paint.setColor(Color.DKGRAY);
            paint.setTextSize(16f * scaledDensity);
            paint.setTextAlign(Paint.Align.CENTER);

            canvas.drawText(
                    "表示する金額がありません",
                    centerX,
                    height / 2f,
                    paint
            );

            return;
        }

        // 各ジャンルの円グラフを描画
        float startAngle = -90f;

        for (int i = 0; i < values.length; i++) {
            if (values[i] <= 0L) {
                continue;
            }

            float sweepAngle = (float) (360.0 * values[i] / total);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(colors[i]);

            canvas.drawArc(
                    bounds,
                    startAngle,
                    sweepAngle,
                    true,
                    paint
            );

            startAngle += sweepAngle;
        }

        // 中央に白い円を描いてドーナツ型にする
        float holeRadius = radius * 0.65f;

        paint.setColor(Color.WHITE);
        canvas.drawCircle(centerX, centerY, holeRadius, paint);

        // グラフの外に表示する項目を左右に分ける
        List<Callout> leftCallouts = new ArrayList<>();
        List<Callout> rightCallouts = new ArrayList<>();

        startAngle = -90f;

        for (int i = 0; i < values.length; i++) {
            if (values[i] <= 0L) {
                continue;
            }

            float sweepAngle = (float) (360.0 * values[i] / total);

            double middleAngle = Math.toRadians(
                    startAngle + sweepAngle / 2f
            );

            float cos = (float) Math.cos(middleAngle);
            float sin = (float) Math.sin(middleAngle);

            String amountText = formatYen(values[i]);

            // 扇形の中に文字が収まるかを大まかに判定
            float textSize = 10f * scaledDensity;

            paint.setTextSize(textSize);
            paint.setFakeBoldText(true);

            float textWidth = Math.max(
                    paint.measureText(labels[i]),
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
                // 収まる場合は扇形の中に表示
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
                        labels[i],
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
                // 収まらない場合は外側に表示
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

        // 左側の引き出し線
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

        // 右側の引き出し線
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

        // 中央にタイトルを表示
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(Color.DKGRAY);
        paint.setTextSize(10f * scaledDensity);
        paint.setFakeBoldText(false);

        canvas.drawText(
                "おすすめ予算",
                centerX,
                centerY - 5f * density,
                paint
        );

        // 中央におすすめ金額の合計を表示
        String totalText = formatYen(total);
        float totalTextSize = 14f * scaledDensity;

        paint.setFakeBoldText(true);
        paint.setTextSize(totalTextSize);

        // 中央の円からはみ出さないように調整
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

        // グラフの下にジャンルと金額の一覧を表示
        float legendTop = topPadding + diameter + gap;

        float legendLeft = Math.max(
                16f * density,
                centerX - 130f * density
        );

        float legendRight = Math.min(
                width - 16f * density,
                centerX + 130f * density
        );

        float boxSize = 14f * density;

        paint.setTextSize(15f * scaledDensity);

        for (int i = 0; i < labels.length; i++) {
            float rowTop = legendTop + i * rowHeight;

            float baseline = rowTop + rowHeight / 2f
                    - (paint.ascent() + paint.descent()) / 2f;

            // ジャンルの色
            paint.setColor(colors[i]);

            canvas.drawRect(
                    legendLeft,
                    rowTop + (rowHeight - boxSize) / 2f,
                    legendLeft + boxSize,
                    rowTop + (rowHeight + boxSize) / 2f,
                    paint
            );

            // ジャンル名
            paint.setColor(Color.DKGRAY);
            paint.setTextAlign(Paint.Align.LEFT);

            canvas.drawText(
                    labels[i],
                    legendLeft + boxSize + 8f * density,
                    baseline,
                    paint
            );

            // おすすめ金額
            paint.setTextAlign(Paint.Align.RIGHT);

            canvas.drawText(
                    formatYen(values[i]),
                    legendRight,
                    baseline,
                    paint
            );
        }
    }

    // 引き出し線を表示する項目の情報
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

    // 円の片側に引き出し線と文字を描画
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

        // 上側の項目から順に並べる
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
            // 外側に余白がない場合は下の一覧で確認できる
            return;
        }

        float textSize = 10f * scaledDensity;

        // 同じ側の項目を縦に並べる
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

            // 扇形から外側へ線を引く
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(colors[callout.index]);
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

            String label = labels[callout.index];
            String amount = formatYen(values[callout.index]);

            // 余白に入るよう文字サイズを調整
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