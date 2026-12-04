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
        BudgetRecommendation recommendation = BudgetRecommendation.available(requireContext());
        chart.setValues(recommendation.amounts);
        TextView description = v.findViewById(R.id.recommendationText);
        description.setText(recommendation.periodDescription());
        int[] recommendationIds = {R.id.livingRecommendation, R.id.leisureRecommendation,
                R.id.savingsRecommendation, R.id.investmentRecommendation};
        for (int i = 0; i < recommendationIds.length; i++) {
            TextView amount = v.findViewById(recommendationIds[i]);
            amount.setText(recommendation.amountDescription(i));
        }
        String userId = requireArguments().getString("UserId");
        int[] ids = {R.id.livingBudgetInput, R.id.leisureBudgetInput,
                R.id.savingsBudgetInput, R.id.investmentBudgetInput};
        for (int i = 0; i < ids.length; i++) {
            EditText input = v.findViewById(ids[i]);
            BudgetInput.bind(input, requireContext(), userId, BudgetInput.CATEGORIES[i], null);
        }

        // 登録ボタンを取得
        android.widget.Button registerButton =
                v.findViewById(R.id.registerButton);

// 登録ボタンを押したらMainActivityに戻る
        registerButton.setOnClickListener(view -> {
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

        return v;
    }
}
