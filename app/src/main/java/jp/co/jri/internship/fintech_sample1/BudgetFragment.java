package jp.co.jri.internship.fintech_sample1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Locale;

public class BudgetFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_budget,
                container,
                false
        );

        showBudgets(view);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        // 入力画面から戻ったときにも、最新の予算を表示する
        View view = getView();
        if (view != null) {
            showBudgets(view);
        }
    }

    private void showBudgets(View view) {
        String userId = requireActivity()
                .getIntent()
                .getStringExtra("UserId");

        String[] budgets = BudgetInput.load(requireContext(), userId);

        setBudgetText(view, R.id.text_total_budget, "全体予算", budgets[2]);
        setBudgetText(view, R.id.text_living_budget, "生活費", budgets[3]);
        setBudgetText(view, R.id.text_fun_budget, "遊興費", budgets[4]);
        setBudgetText(view, R.id.text_saving_budget, "貯蓄", budgets[5]);
        setBudgetText(view, R.id.text_investment_budget, "投資", budgets[6]);
    }

    private void setBudgetText(
            View view,
            int viewId,
            String category,
            String amount) {

        String displayAmount;

        if (amount == null || amount.trim().isEmpty()) {
            displayAmount = "未設定";
        } else {
            try {
                displayAmount = String.format(
                        Locale.JAPAN,
                        "%,d円",
                        Long.parseLong(amount)
                );
            } catch (NumberFormatException e) {
                displayAmount = amount + "円";
            }
        }

        TextView textView = view.findViewById(viewId);
        textView.setText(category + "：" + displayAmount);
    }
}