package jp.co.jri.internship.fintech_sample1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

public class BudgetFragment extends Fragment {

    private BudgetPieChartView chart;
    private TextView status;
    private TextView totalBudgetText;

    private TextView livingText;
    private TextView leisureText;
    private TextView savingsText;
    private TextView investmentText;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(
                R.layout.fragment_budget,
                container,
                false
        );

        // XMLの画面部品を取得
        chart = view.findViewById(R.id.confirmedBudgetChart);
        status = view.findViewById(R.id.budget_status);
        totalBudgetText = view.findViewById(R.id.text_total_budget);

        livingText = view.findViewById(R.id.text_living_budget);
        leisureText = view.findViewById(R.id.text_fun_budget);
        savingsText = view.findViewById(R.id.text_saving_budget);
        investmentText = view.findViewById(R.id.text_investment_budget);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        // 画面に戻るたび、今月の最新予算を読み込む
        showCurrentBudget();
    }

    private void showCurrentBudget() {
        // 前回の表示をいったん消す
        chart.setVisibility(View.GONE);
        clearAmounts();

        try {
            BudgetCsv.MonthlyBudget budget =
                    BudgetCsv.loadCurrentMonth(requireContext());

            if (budget == null) {
                status.setText("今月の予算はまだ登録されていません");
                return;
            }
long totalBudget;

if (budget.isAllBudget) {
    totalBudget = budget.totalAmount;
} else {
    totalBudget = 0L;
    for (long amount : budget.categoryAmounts) {
        totalBudget += amount;
    }
}

totalBudgetText.setText("全体予算：" + formatYen(totalBudget));
            long[] amounts;

            if (budget.isAllBudget) {
                // 先月の支出を取得
// ログイン日時を基準にしたレコメンド対象月を取得
// 今回はユーザー「111111」を使用
                BudgetRecommendation recommendation = BudgetRecommendation.available(requireContext(), "111111");

                if (!recommendation.hasData) {
                    status.setText(
                            "今月の全体予算："
                                    + formatYen(budget.totalAmount)
                                    + "\nログイン日時の前月に支出データがないため、"
                                    + "カテゴリー別に配分できません"
                    );
                    return;
                }

// レコメンドと同じ対象月の、5％減らす前の支出を取得
                long[] previousSpending =
                        BudgetRecommendation.getSpendingForMonth(
                                requireContext(),
                                recommendation.year,
                                recommendation.month
                        );

                // 全体予算を先月の支出割合で配分
                amounts = BudgetCsv.allocateBudget(
                        budget.totalAmount,
                        previousSpending
                );

                if (amounts == null) {
                    status.setText(
                            "今月の全体予算："
                                    + formatYen(budget.totalAmount)
                                    + "\n先月の支出データがないため、"
                                    + "カテゴリー別に配分できません"
                    );
                    return;
                }

                status.setText(
                        "全体予算を先月の支出割合で配分しています"
                );

            } else {
                // カテゴリー別予算をそのまま使用
                amounts = budget.categoryAmounts;

                status.setText("カテゴリー別に登録した今月の予算");
            }

            showAmounts(amounts);

        } catch (IOException e) {
            android.util.Log.e(
                    "BudgetFragment",
                    "予算の読み込みに失敗しました",
                    e
            );

            status.setText(
                    "予算を読み込めませんでした："
                            + e.getMessage()
            );
        }
    }

    private void showAmounts(long[] amounts) {
        livingText.setText("生活費：" + formatYen(amounts[0]));
        leisureText.setText("遊興費：" + formatYen(amounts[1]));
        savingsText.setText("貯蓄：" + formatYen(amounts[2]));
        investmentText.setText("投資：" + formatYen(amounts[3]));

        /*
         * 現在のグラフはfloat型で金額を受け取る。
         * 整数の金額を正確に表示できる範囲を確認する。
         */
        float[] chartAmounts = new float[amounts.length];
        boolean hasPositiveAmount = false;

        for (int i = 0; i < amounts.length; i++) {
            if (amounts[i] > 16_777_216L) {
                status.setText(
                        status.getText()
                                + "\n金額が大きいためグラフを表示できません"
                );
                return;
            }

            chartAmounts[i] = (float) amounts[i];

            if (amounts[i] > 0L) {
                hasPositiveAmount = true;
            }
        }

        if (!hasPositiveAmount) {
            status.setText(status.getText() + "\n予算の合計は0円です");
            return;
        }

        chart.setCenterTitle("今月の予算");
        chart.setValues(chartAmounts);
        chart.setVisibility(View.VISIBLE);
    }

    private void clearAmounts() {
        totalBudgetText.setText("全体予算：未設定");
        livingText.setText("生活費：未設定");
        leisureText.setText("遊興費：未設定");
        savingsText.setText("貯蓄：未設定");
        investmentText.setText("投資：未設定");
    }

    private String formatYen(long amount) {
        NumberFormat format =
                NumberFormat.getIntegerInstance(Locale.JAPAN);

        return format.format(amount) + "円";
    }
}