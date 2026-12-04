package jp.co.jri.internship.fintech_sample1;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.Locale;

public class SavingFragment extends Fragment {

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_saving, container, false);

        BarChart barChart =
                view.findViewById(R.id.barChart);

        TextView tvTwoMonthsAgo =
                view.findViewById(R.id.tvTwoMonthsAgo);

        TextView tvLastMonth =
                view.findViewById(R.id.tvLastMonth);

        TextView tvThisMonth =
                view.findViewById(R.id.tvThisMonth);

        TextView tvSavingMessage =
                view.findViewById(R.id.tvSavingMessage);

        // 仮の支出データ
        long twoMonthsAgoExpense = 100000;
        long lastMonthExpense = 90000;
        long thisMonthExpense = 70000;

        // 節約額を計算
        long lastMonthSaving =
                twoMonthsAgoExpense - lastMonthExpense;

        long thisMonthSaving =
                lastMonthExpense - thisMonthExpense;

        // 各月の支出額を表示
        tvTwoMonthsAgo.setText(
                "2カ月前の支出：" + formatYen(twoMonthsAgoExpense));

        tvLastMonth.setText(
                "先月の支出：" + formatYen(lastMonthExpense));

        tvThisMonth.setText(
                "今月の支出：" + formatYen(thisMonthExpense));

        // 棒グラフを描画
        drawBarChart(
                barChart,
                lastMonthSaving,
                thisMonthSaving);

        // 節約状況のメッセージ
        if (thisMonthSaving > 0) {

            tvSavingMessage.setText(
                    "先月より" + formatYen(thisMonthSaving)
                            + "節約できています。");

            tvSavingMessage.setTextColor(Color.BLUE);

        } else if (thisMonthSaving < 0) {

            tvSavingMessage.setText(
                    "先月より" + formatYen(-thisMonthSaving)
                            + "支出が増えています。");

            tvSavingMessage.setTextColor(Color.RED);

        } else {

            tvSavingMessage.setText(
                    "先月と支出額は同じです。");
        }

        return view;
    }

    // 棒グラフを描画するメソッド
    private void drawBarChart(
            BarChart barChart,
            long lastMonthSaving,
            long thisMonthSaving) {

        // 棒グラフのデータ
        ArrayList<BarEntry> entries = new ArrayList<>();

        entries.add(new BarEntry(0f, lastMonthSaving));
        entries.add(new BarEntry(1f, thisMonthSaving));

        // データセットの作成
        BarDataSet dataSet =
                new BarDataSet(entries, "節約額");

        // 正の値は青色、負の値は赤色
        dataSet.setColors(
                lastMonthSaving >= 0
                        ? Color.rgb(66, 133, 212)
                        : Color.rgb(217, 83, 83),

                thisMonthSaving >= 0
                        ? Color.rgb(66, 133, 212)
                        : Color.rgb(217, 83, 83)
        );

        // 棒の上に表示する金額
        dataSet.setValueTextSize(14f);

        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return formatYen((long) value);
            }
        });

        // グラフにデータを設定
        BarData barData = new BarData(dataSet);

        barData.setBarWidth(0.5f);

        barChart.setData(barData);

        // X軸の設定
        XAxis xAxis = barChart.getXAxis();

        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);

        xAxis.setValueFormatter(
                new IndexAxisValueFormatter(
                        new String[]{"先月", "今月"}));

        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        xAxis.setTextSize(14f);

        // Y軸の設定
        barChart.getAxisRight().setEnabled(false);

        barChart.getAxisLeft().setDrawZeroLine(true);

        barChart.getAxisLeft().setValueFormatter(
                new ValueFormatter() {
                    @Override
                    public String getFormattedValue(float value) {
                        return formatYen((long) value);
                    }
                });

        // 0円を含む表示範囲にする
        float min = Math.min(
                0, Math.min(lastMonthSaving, thisMonthSaving));

        float max = Math.max(
                0, Math.max(lastMonthSaving, thisMonthSaving));

        float padding = Math.max(
                1000f, (max - min) * 0.2f);

        barChart.getAxisLeft().setAxisMinimum(
                min < 0 ? min - padding : 0);

        barChart.getAxisLeft().setAxisMaximum(
                max + padding);

        // 不要な表示を無効化
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);

        // 拡大縮小を無効化
        barChart.setScaleEnabled(false);
        barChart.setDragEnabled(false);
        barChart.setDoubleTapToZoomEnabled(false);

        barChart.setFitBars(true);

        // グラフの表示を更新
        barChart.invalidate();

        // アニメーション
        barChart.animateY(800);
    }

    // 金額の表示形式
    private String formatYen(long amount) {
        return String.format(
                Locale.JAPAN, "%,d円", amount);
    }
}
