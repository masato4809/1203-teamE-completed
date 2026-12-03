package jp.co.jri.internship.fintech_sample1;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class Main2Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // レイアウト（activity_main2.xml）を表示する
        setContentView(R.layout.activity_main2);

        // intentに格納されている遷移元のボタン名（buttonName）を受け取る
        Intent intent = getIntent();
        String buttonName = intent.getStringExtra("ButtonName");

        // アダプタ(TapPagerAdapter)を用いてタブ切り替え時のViewPager2の内容表示を制御する.
        // 遷移元のボタン名（buttonName）もアダプタに受け渡す
        ViewPager2 pager = (ViewPager2)findViewById(R.id.pager);
        TapPagerAdapter adapter = new TapPagerAdapter(this,buttonName);
        pager.setAdapter(adapter);

        // TabLayoutとViewPager2を関連付ける（押下されたタブと内容表示を関連付ける）
        TabLayout tabs = (TabLayout)findViewById(R.id.tab_layout);
        new TabLayoutMediator(
                tabs,
                pager,
                (tab, position) -> tab.setText("TAB" + (position + 1))
        ).attach();

        addPieChart();
    }

    private void addPieChart() {
        // setContentView() で表示中の画面を取得
        android.view.ViewGroup root =
                findViewById(android.R.id.content);

        android.view.View chartView = new android.view.View(this) {

            final String[] labels = {
                    "生活費", "遊興費", "貯蓄", "投資"
            };

            // 項目の順に金額や割合を設定
            final float[] values = {
                    50f, 20f, 20f, 10f
            };

            final int[] colors = {
                    android.graphics.Color.rgb(66, 165, 245),
                    android.graphics.Color.rgb(255, 167, 38),
                    android.graphics.Color.rgb(102, 187, 106),
                    android.graphics.Color.rgb(171, 71, 188)
            };

            final android.graphics.Paint paint =
                    new android.graphics.Paint(
                            android.graphics.Paint.ANTI_ALIAS_FLAG
                    );

            @Override
            protected void onDraw(android.graphics.Canvas canvas) {
                super.onDraw(canvas);

                float width = getWidth();
                float height = getHeight();
                float density = getResources().getDisplayMetrics().density;
                float scaledDensity =
                        getResources().getDisplayMetrics().scaledDensity;

                float total = 0f;
                for (float value : values) {
                    total += value;
                }

                if (total <= 0f) {
                    return;
                }

                // 画面の上から約1/4〜1/2に円グラフを配置
                float diameter = Math.min(
                        height * 0.25f,
                        width - 32f * density
                );

                float centerX = width / 2f;
                float centerY = height * 0.375f;

                android.graphics.RectF bounds = new android.graphics.RectF(
                        centerX - diameter / 2f,
                        centerY - diameter / 2f,
                        centerX + diameter / 2f,
                        centerY + diameter / 2f
                );

                float startAngle = -90f;

                for (int i = 0; i < values.length; i++) {
                    float sweepAngle = 360f * values[i] / total;

                    paint.setStyle(android.graphics.Paint.Style.FILL);
                    paint.setColor(colors[i]);

                    canvas.drawArc(bounds, startAngle, sweepAngle, true, paint);

                    startAngle += sweepAngle;
                }

                // 円グラフの下に凡例を表示
                float legendX =
                        Math.max(24f * density, centerX - 100f * density);
                float legendY = bounds.bottom + 24f * density;
                float boxSize = 16f * density;
                float rowHeight = 32f * density;

                paint.setTextSize(16f * scaledDensity);
                paint.setTextAlign(android.graphics.Paint.Align.LEFT);

                for (int i = 0; i < labels.length; i++) {
                    float y = legendY + i * rowHeight;

                    paint.setColor(colors[i]);
                    canvas.drawRect(
                            legendX, y,
                            legendX + boxSize, y + boxSize,
                            paint
                    );

                    float percentage = values[i] / total * 100f;
                    String text = labels[i] + "  "
                            + String.format(
                            java.util.Locale.JAPAN,
                            "%.0f%%",
                            percentage
                    );

                    paint.setColor(android.graphics.Color.DKGRAY);
                    canvas.drawText(
                            text,
                            legendX + boxSize + 12f * density,
                            y + boxSize,
                            paint
                    );
                }
            }
        };

        root.addView(
                chartView,
                new android.view.ViewGroup.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
        );
    }
}

