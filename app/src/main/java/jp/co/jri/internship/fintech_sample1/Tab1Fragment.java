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

        // 登録ボタンを取得
        android.widget.Button registerButton =
                v.findViewById(R.id.registerButton);

// 登録ボタンを押したらMainActivityに戻る
        registerButton.setOnClickListener(view -> {
            String amount = budgetInput.getText().toString().trim();

            if (!BudgetCsv.isValidAmount(amount)) {
                android.widget.Toast.makeText(
                        requireContext(),
                        "0以上の整数を入力してください",
                        android.widget.Toast.LENGTH_SHORT
                ).show();
                return;
            }

            boolean saved = BudgetCsv.saveAll(
                    requireContext(),
                    amount
            );

            if (!saved) {
                android.widget.Toast.makeText(
                        requireContext(),
                        "全体予算を保存できませんでした",
                        android.widget.Toast.LENGTH_SHORT
                ).show();
                return;
            }

            android.widget.Toast.makeText(
                    requireContext(),
                    "全体予算を登録しました",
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

    @Override
    public void onResume() {
        super.onResume();

        // 今回はユーザー「111111」のログイン日時を使う
        BudgetRecommendation recommendation = BudgetRecommendation.available(requireContext(), "111111");
        BudgetPieChartView chart = requireView().findViewById(R.id.budgetPieChart);
        chart.setValues(recommendation.amounts);
        TextView description = requireView().findViewById(R.id.recommendationText);
        description.setText(recommendation.description());
    }
}
