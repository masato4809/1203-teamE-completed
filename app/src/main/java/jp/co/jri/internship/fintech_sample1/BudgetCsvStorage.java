package jp.co.jri.internship.fintech_sample1;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BudgetCsvStorage {

    private BudgetCsvStorage() {
        // このクラスは保存処理をまとめるため、インスタンス化しない
    }

    public static void saveBudgets(
            Context context,
            String targetMonth,
            int livingAmount,
            int funAmount,
            int savingAmount,
            int investmentAmount
    ) throws IOException {

        File file = new File(context.getFilesDir(), "budget.csv");
        List<String> otherMonthRows = new ArrayList<>();

        // すでにCSVがある場合、別の月の行だけ読み込んで残す
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            new FileInputStream(file),
                            StandardCharsets.UTF_8))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    if (line.isEmpty() || line.startsWith("対象年月,")) {
                        continue;
                    }

                    String[] columns = line.split(",", -1);

                    if (columns.length > 0
                            && !targetMonth.equals(columns[0])) {
                        otherMonthRows.add(line);
                    }
                }
            }
        }

        String updatedAt = new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss",
                Locale.JAPAN
        ).format(new Date());

        StringBuilder csv = new StringBuilder();
        csv.append("対象年月,カテゴリー,予算額,更新日時\n");

        for (String row : otherMonthRows) {
            csv.append(row).append("\n");
        }

        csv.append(targetMonth).append(",生活費,")
                .append(livingAmount).append(",")
                .append(updatedAt).append("\n");

        csv.append(targetMonth).append(",遊興費,")
                .append(funAmount).append(",")
                .append(updatedAt).append("\n");

        csv.append(targetMonth).append(",貯蓄,")
                .append(savingAmount).append(",")
                .append(updatedAt).append("\n");

        csv.append(targetMonth).append(",投資,")
                .append(investmentAmount).append(",")
                .append(updatedAt).append("\n");

        // アプリ専用の保存領域にbudget.csvを書き込む
        try (OutputStreamWriter writer = new OutputStreamWriter(
                context.openFileOutput("budget.csv", Context.MODE_PRIVATE),
                StandardCharsets.UTF_8)) {
            writer.write(csv.toString());
        }
    }
}