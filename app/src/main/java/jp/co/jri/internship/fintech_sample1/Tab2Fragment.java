package jp.co.jri.internship.fintech_sample1;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

public class Tab2Fragment extends Fragment {
    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        // レイアウト（tab2_fragment.xml）を作成する
        View v = inflater.inflate(R.layout.tab2_fragment, container, false);

        BudgetPieChartView chart = v.findViewById(R.id.budgetPieChart);
        BudgetRecommendation recommendation = BudgetRecommendation.available(requireContext(), "111111");
        chart.setValues(recommendation.amounts);
        TextView description = v.findViewById(R.id.recommendationText);
        description.setText(recommendation.periodDescription());
        int[] recommendationIds = {R.id.livingRecommendation, R.id.leisureRecommendation,
                R.id.savingsRecommendation, R.id.investmentRecommendation};
        for (int i = 0; i < recommendationIds.length; i++) {
            TextView amount = v.findViewById(recommendationIds[i]);
            amount.setText(recommendation.amountDescription(i));
        }

        // 登録ボタンを取得
        android.widget.Button registerButton =
                v.findViewById(R.id.registerButton);

// 登録ボタンを押したらMainActivityに戻る
        registerButton.setOnClickListener(view -> {
            EditText living = v.findViewById(R.id.livingBudgetInput);
            EditText leisure = v.findViewById(R.id.leisureBudgetInput);
            EditText savings = v.findViewById(R.id.savingsBudgetInput);
            EditText investment = v.findViewById(R.id.investmentBudgetInput);

            String[] amounts = {
                    living.getText().toString().trim(),
                    leisure.getText().toString().trim(),
                    savings.getText().toString().trim(),
                    investment.getText().toString().trim()
            };

            for (String amount : amounts) {
                if (!BudgetCsv.isValidAmount(amount)) {
                    android.widget.Toast.makeText(
                            requireContext(),
                            "4項目すべてに0以上の整数を入力してください",
                            android.widget.Toast.LENGTH_SHORT
                    ).show();
                    return;
                }
            }

            boolean saved = BudgetCsv.saveCategories(
                    requireContext(),
                    amounts
            );

            if (!saved) {
                android.widget.Toast.makeText(
                        requireContext(),
                        "カテゴリー予算を保存できませんでした",
                        android.widget.Toast.LENGTH_SHORT
                ).show();
                return;
            }

            android.widget.Toast.makeText(
                    requireContext(),
                    "カテゴリー予算を登録しました",
                    android.widget.Toast.LENGTH_SHORT
            ).show();

            android.content.Intent intent = new android.content.Intent(
                    requireContext(),
                    MainActivity.class
            );

            intent.addFlags(
                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
        });

        android.widget.Button backButton =
                v.findViewById(R.id.backButton);

        backButton.setOnClickListener(view -> {
            requireActivity().finish();
        });

        return v;
    }
}
