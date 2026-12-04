package jp.co.jri.internship.fintech_sample1;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.Locale;

public class SavingFragment extends Fragment {

    // グラフとタイトル
    private BarChart barChart;
    private TextView tvChartTitle;

    // 予算・支出・節約額
    private long lastMonthBudget;
    private long lastMonthExpense;
    private long lastMonthSaving;

    private long thisMonthBudget;
    private long thisMonthExpense;
    private long thisMonthSaving;

    // グラフの色
    private static final int BLUE = Color.rgb(66, 133, 212);
    private static final int ORANGE = Color.rgb(237, 155, 69);
    private static final int RED = Color.rgb(217, 83, 83);

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_saving,
                container,
                false);

        // XMLの各部品を取得
        Spinner spinnerChart =
                view.findViewById(R.id.spinnerChart);

        barChart =
                view.findViewById(R.id.barChart);

        tvChartTitle =
                view.findViewById(R.id.tvChartTitle);

        // 予算・支出データを取得
        loadData();

        // 下部のテキストを表示
        displaySummary(view);

        // グラフの共通設定
        setupChart();

        // ドロップダウンの選択肢
        String[] chartItems = {
                "予算と支出の比較",
                "節約額の推移"
        };

        // ドロップダウン用Adapter
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        chartItems
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerChart.setAdapter(adapter);

        // 選択された項目に応じてグラフを変更
        spinnerChart.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View selectedView,
                            int position,
                            long id) {

                        switch (position) {

                            case 0:
                                drawBudgetComparisonChart();
                                break;

                            case 1:
                                drawSavingChart();
                                break;
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                });

        return view;
    }

    // ========================================
    // 予算・支出データの取得
    // ========================================
    private void loadData() {

        // 仮の予算データ
        lastMonthBudget = 120000;
        thisMonthBudget = 120000;

        // 仮の支出データ
        lastMonthExpense = 105000;
        thisMonthExpense = 95000;

        // 節約額の計算
        lastMonthSaving =
                lastMonthBudget - lastMonthExpense;

        thisMonthSaving =
                thisMonthBudget - thisMonthExpense;
    }

    // ========================================
    // 下部のテキスト表示
    // ========================================
    private void displaySummary(View view) {

        TextView tvLastMonthBudget =
                view.findViewById(R.id.tvLastMonthBudget);

        TextView tvLastMonthExpense =
                view.findViewById(R.id.tvLastMonthExpense);

        TextView tvLastMonthSaving =
                view.findViewById(R.id.tvLastMonthSaving);

        TextView tvThisMonthBudget =
                view.findViewById(R.id.tvThisMonthBudget);

        TextView tvThisMonthExpense =
                view.findViewById(R.id.tvThisMonthExpense);

        TextView tvThisMonthSaving =
                view.findViewById(R.id.tvThisMonthSaving);

        // 先月
        tvLastMonthBudget.setText(
                "先月の予算：" + formatYen(lastMonthBudget));

        tvLastMonthExpense.setText(
                "先月の支出：" + formatYen(lastMonthExpense));

        tvLastMonthSaving.setText(
                "先月の節約額：" + formatYen(lastMonthSaving));

        // 今月
        tvThisMonthBudget.setText(
                "今月の予算：" + formatYen(thisMonthBudget));

        tvThisMonthExpense.setText(
                "今月の支出：" + formatYen(thisMonthExpense));

        tvThisMonthSaving.setText(
                "今月の節約額：" + formatYen(thisMonthSaving));

        // 節約額が負の場合は赤色
        tvLastMonthSaving.setTextColor(
                lastMonthSaving >= 0 ? BLUE : RED);

        tvThisMonthSaving.setTextColor(
                thisMonthSaving >= 0 ? BLUE : RED);
    }

    // ========================================
    // グラフの共通設定
    // ========================================
    private void setupChart() {

        // 不要な説明文を非表示
        barChart.getDescription().setEnabled(false);

        // 右側のY軸を非表示
        barChart.getAxisRight().setEnabled(false);

        // グラフのタッチ操作を無効化
        barChart.setTouchEnabled(false);

        // X軸の設定
        XAxis xAxis = barChart.getXAxis();

        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextSize(13f);

        // X軸のラベル
        xAxis.setValueFormatter(
                new IndexAxisValueFormatter(
                        new String[]{"先月", "今月"}));

        // Y軸の設定
        YAxis yAxis = barChart.getAxisLeft();

        yAxis.setTextSize(10f);
        yAxis.setDrawZeroLine(true);

        // Y軸の金額表示
        yAxis.setValueFormatter(new ValueFormatter() {

            @Override
            public String getFormattedValue(float value) {
                return formatYen((long) value);
            }
        });

        // グラフの余白
        barChart.setExtraOffsets(8f, 12f, 8f, 8f);
    }

    // ========================================
    // ① 予算と支出の比較
    // ========================================
    private void drawBudgetComparisonChart() {

        tvChartTitle.setText("予算と支出の比較");

        barChart.clear();

        // 予算のデータ
        ArrayList<BarEntry> budgetEntries =
                new ArrayList<>();

        budgetEntries.add(
                new BarEntry(0f, lastMonthBudget));

        budgetEntries.add(
                new BarEntry(1f, thisMonthBudget));

        // 支出のデータ
        ArrayList<BarEntry> expenseEntries =
                new ArrayList<>();

        expenseEntries.add(
                new BarEntry(0f, lastMonthExpense));

        expenseEntries.add(
                new BarEntry(1f, thisMonthExpense));

        // 予算のデータセット
        BarDataSet budgetDataSet =
                new BarDataSet(budgetEntries, "予算");

        budgetDataSet.setColor(BLUE);

        // 支出のデータセット
        BarDataSet expenseDataSet =
                new BarDataSet(expenseEntries, "支出");

        expenseDataSet.setColor(ORANGE);

        // 2種類のデータセットをまとめる
        BarData barData = new BarData(
                budgetDataSet,
                expenseDataSet);

        barData.setValueTextSize(10f);

        barData.setValueFormatter(new ValueFormatter() {

            @Override
            public String getFormattedValue(float value) {
                return String.format(
                        Locale.JAPAN, "%,.0f", value);
            }
        });

        // 棒の幅と間隔
        float barWidth = 0.35f;
        float barSpace = 0.05f;
        float groupSpace = 0.20f;

        barData.setBarWidth(barWidth);

        // グラフにデータを設定
        barChart.setFitBars(false);
        barChart.setData(barData);

        // 予算と支出を月ごとにグループ化
        barChart.groupBars(
                0f,
                groupSpace,
                barSpace);

        // X軸の範囲
        XAxis xAxis = barChart.getXAxis();

        xAxis.setCenterAxisLabels(true);
        xAxis.setAxisMinimum(0f);

        xAxis.setAxisMaximum(
                barData.getGroupWidth(
                        groupSpace, barSpace) * 2);

        xAxis.setLabelCount(2, false);

        // Y軸の範囲
        long maxValue = Math.max(
                Math.max(lastMonthBudget, thisMonthBudget),
                Math.max(lastMonthExpense, thisMonthExpense));

        setYAxisRange(0, maxValue);

        // 凡例を表示
        barChart.getLegend().setEnabled(true);

        // グラフを更新
        barChart.notifyDataSetChanged();
        barChart.invalidate();
        barChart.animateY(600);
    }

    // ========================================
    // ② 節約額の推移
    // ========================================
    private void drawSavingChart() {

        tvChartTitle.setText("節約額の推移");

        barChart.clear();

        // 節約額のデータ
        ArrayList<BarEntry> entries =
                new ArrayList<>();

        entries.add(
                new BarEntry(0f, lastMonthSaving));

        entries.add(
                new BarEntry(1f, thisMonthSaving));

        // データセット
        BarDataSet dataSet =
                new BarDataSet(entries, "節約額");

        // 正の値は青、負の値は赤
        dataSet.setColors(
                lastMonthSaving >= 0 ? BLUE : RED,
                thisMonthSaving >= 0 ? BLUE : RED
        );

        // 金額の文字サイズ
        dataSet.setValueTextSize(13f);

        // 金額の表示形式
        dataSet.setValueFormatter(new ValueFormatter() {

            @Override
            public String getFormattedValue(float value) {
                return formatYen((long) value);
            }
        });

        BarData barData = new BarData(dataSet);

        // 棒の幅
        barData.setBarWidth(0.5f);

        // グラフにデータを設定
        barChart.setFitBars(false);
        barChart.setData(barData);

        // X軸の設定
        XAxis xAxis = barChart.getXAxis();

        xAxis.setCenterAxisLabels(false);
        xAxis.setAxisMinimum(-0.5f);
        xAxis.setAxisMaximum(1.5f);
        xAxis.setLabelCount(2, false);

        // Y軸の範囲
        long minValue = Math.min(
                0, Math.min(lastMonthSaving, thisMonthSaving));

        long maxValue = Math.max(
                0, Math.max(lastMonthSaving, thisMonthSaving));

        setYAxisRange(minValue, maxValue);

        // 凡例を非表示
        barChart.getLegend().setEnabled(false);

        // グラフを更新
        barChart.notifyDataSetChanged();
        barChart.invalidate();
        barChart.animateY(600);
    }

    // ========================================
    // Y軸の表示範囲を設定
    // ========================================
    private void setYAxisRange(long min, long max) {

        float padding = Math.max(
                1000f, (max - min) * 0.2f);

        YAxis yAxis = barChart.getAxisLeft();

        yAxis.setAxisMinimum(
                min < 0 ? min - padding : 0f);

        yAxis.setAxisMaximum(
                max + padding);
    }

    // ========================================
    // 金額をカンマ区切りに変換
    // ========================================
    private String formatYen(long amount) {

        return String.format(
                Locale.JAPAN, "%,d円", amount);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        barChart = null;
        tvChartTitle = null;
    }
}
