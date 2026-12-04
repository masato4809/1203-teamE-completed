package jp.co.jri.internship.fintech_sample1;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.EditText;


public class Tab1Fragment extends Fragment {
    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        // レイアウト（tab1_fragment.xml）を作成する
        View v =inflater.inflate(R.layout.tab1_fragment,container,false);

        EditText budgetInput = v.findViewById(R.id.totalBudgetInput);
        BudgetInput.bind(budgetInput, requireContext(), requireArguments().getString("UserId"),
                BudgetInput.TOTAL, null);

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

    @Override
    public void onResume() {
        super.onResume();
        BudgetRecommendation recommendation = BudgetRecommendation.available(requireContext());
        BudgetPieChartView chart = requireView().findViewById(R.id.budgetPieChart);
        chart.setValues(recommendation.amounts);
        TextView description = requireView().findViewById(R.id.recommendationText);
        description.setText(recommendation.description());
    }
}
