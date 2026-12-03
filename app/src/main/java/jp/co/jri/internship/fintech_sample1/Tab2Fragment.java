package jp.co.jri.internship.fintech_sample1;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

public class Tab2Fragment extends Fragment {
    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        // レイアウト（tab2_fragment.xml）を作成する
        View v = inflater.inflate(R.layout.tab2_fragment, container, false);

        BudgetPieChartView chart = v.findViewById(R.id.budgetPieChart);
        String userId = requireArguments().getString("UserId");
        //Runnable refreshChart = () -> chart.setValues(BudgetInput.chartValues(requireContext(), userId));
        Runnable refreshChart = () -> {};
        int[] ids = {R.id.livingBudgetInput, R.id.leisureBudgetInput,
                R.id.savingsBudgetInput, R.id.investmentBudgetInput};
        for (int i = 0; i < ids.length; i++) {
            EditText input = v.findViewById(ids[i]);
            BudgetInput.bind(input, requireContext(), userId, BudgetInput.CATEGORIES[i], refreshChart);
        }

        //refreshChart.run();

        return v;
    }
}
