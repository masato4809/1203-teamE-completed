package jp.co.jri.internship.fintech_sample1;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpenseFragment extends Fragment {

    private ExpensePieChartView pieChartView;

    // カテゴリー名と金額をセットで保持するクラス（二重の <> を避けるため）
    private static class CategoryItem {
        final String name;
        final long amount;

        CategoryItem(String name, long amount) {
            this.name = name;
            this.amount = amount;
        }
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_expense,
                container,
                false);

        pieChartView = view.findViewById(R.id.expensePieChart);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // MainActivityが「表示」ボタン押下時に tvExpense を更新するタイミングを検知して円グラフを更新する
        TextView tvExpense = view.findViewById(R.id.tvExpense);
        if (tvExpense != null) {
            tvExpense.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    updatePieChart();
                }
            });
        }

        // 初期状態は空データをセット（「表示」ボタン押下まで全件表示しない）
        if (pieChartView != null) {
            pieChartView.setData(new ArrayList<>(), new ArrayList<>());
        }
    }

    /**
     * 指定期間の支出データのみを抽出し、用途(use)ごとに集計して円グラフを更新する
     */
    private void updatePieChart() {
        if (pieChartView == null || getContext() == null) {
            return;
        }

        // MainActivity上の開始日・終了日の入力値を取得
        String startDate = "";
        String endDate = "";
        if (getActivity() != null) {
            EditText etStart = getActivity().findViewById(R.id.etStart);
            EditText etEnd = getActivity().findViewById(R.id.etEnd);
            if (etStart != null) {
                startDate = etStart.getText().toString();
            }
            if (etEnd != null) {
                endDate = etEnd.getText().toString();
            }
        }

        Context context = requireContext();
        CsvReader parser = new CsvReader();
        String filename = "LocalFintechDataBase.txt";
        File file = context.getFileStreamPath(filename);
        parser.readerFintechDataBase(context, file.exists());

        Map<String, Long> categoryTotals = new HashMap<>();

        for (FintechData fdata : parser.fintechObjects) {
            // MainActivityの入出金履歴と同じ期間判定条件
            if (fdata.getTransDate().compareTo(startDate) >= 0) {
                if (fdata.getTransDate().compareTo(endDate) <= 0) {
                    // 支出のみ抽出（amount < 0 のデータ）
                    if (fdata.getAmount() < 0) {
                        String category = fdata.getUse();
                        if (category == null || category.trim().isEmpty()) {
                            category = "未分類";
                        }

                        long expenseAmount = -((long) fdata.getAmount());
                        Long current = categoryTotals.get(category);
                        if (current == null) {
                            current = 0L;
                        }
                        categoryTotals.put(category, current + expenseAmount);
                    }
                }
            }
        }

        // 金額の大きい順（降順）にソート
        List<CategoryItem> itemList = new ArrayList<>();
        for (String key : categoryTotals.keySet()) {
            itemList.add(new CategoryItem(key, categoryTotals.get(key)));
        }
        Collections.sort(itemList, (a, b) -> Long.compare(b.amount, a.amount));

        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (CategoryItem item : itemList) {
            labels.add(item.name);
            values.add(item.amount);
        }

        pieChartView.setData(labels, values);
    }
}

//package jp.co.jri.internship.fintech_sample1;
//
//import android.os.Bundle;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//
//import androidx.fragment.app.Fragment;
//
//public class ExpenseFragment extends Fragment {
//
//    @Override
//    public View onCreateView(
//            LayoutInflater inflater,
//            ViewGroup container,
//            Bundle savedInstanceState) {
//
//        View view = inflater.inflate(
//                R.layout.fragment_expense,
//                container,
//                false);
//
//        return view;
//    }
//}
