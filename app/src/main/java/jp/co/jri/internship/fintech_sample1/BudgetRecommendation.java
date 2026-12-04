package jp.co.jri.internship.fintech_sample1;

import android.content.Context;
import android.util.Log;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Locale;

final class BudgetRecommendation {
    final int year;
    final int month;
    final float[] amounts;
    final boolean hasData;

    private BudgetRecommendation(int year, int month, float[] amounts, boolean hasData) {
        this.year = year;
        this.month = month;
        this.amounts = amounts;
        this.hasData = hasData;
    }

    static BudgetRecommendation forPreviousMonth(Context context) {
        Calendar previous = Calendar.getInstance();
        previous.add(Calendar.MONTH, -1);
        return forMonth(context, previous.get(Calendar.YEAR), previous.get(Calendar.MONTH) + 1);
    }

    static BudgetRecommendation available(Context context) {
        BudgetRecommendation previous = forPreviousMonth(context);
        return previous.hasData ? previous : forLatestRecordedMonth(context);
    }

    static BudgetRecommendation forLatestRecordedMonth(Context context) {
        int year = 0;
        int month = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                context.getAssets().open("FintechDataBase.csv"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",", -1);
                if (fields.length < 9 || !fields[8].startsWith("-")) continue;
                String[] date = fields[1].split("/");
                if (date.length != 3) continue;
                int rowYear = Integer.parseInt(date[0]);
                int rowMonth = Integer.parseInt(date[1]);
                if (rowYear * 12 + rowMonth > year * 12 + month) {
                    year = rowYear;
                    month = rowMonth;
                }
            }
        } catch (IOException | NumberFormatException e) {
            Log.e("BudgetRecommendation", "Failed to find latest transaction month", e);
        }
        return year == 0 ? new BudgetRecommendation(0, 0, new float[4], false)
                : forMonth(context, year, month);
    }

    private static BudgetRecommendation forMonth(Context context, int year, int month) {
        long[] spent = new long[4];
        boolean hasData = false;
        String monthPrefix = String.format(Locale.ROOT, "%04d/%02d/", year, month);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                context.getAssets().open("FintechDataBase.csv"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",", -1);
                if (fields.length < 9 || !fields[1].startsWith(monthPrefix)) continue;
                int amount = Integer.parseInt(fields[8]);
                if (amount >= 0) continue;
                for (int i = 0; i < 4; i++) {
                    if (categoryName(i).equals(fields[7])) {
                        spent[i] -= amount;
                        hasData = true;
                        break;
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            Log.e("BudgetRecommendation", "Failed to read transactions", e);
        }
        float[] recommended = new float[4];
        for (int i = 0; i < 4; i++) recommended[i] = Math.round(spent[i] * 0.95f);
        return new BudgetRecommendation(year, month, recommended, hasData);
    }

    private static String categoryName(int index) {
        return new String[]{"生活費", "遊興費", "貯蓄", "投資"}[index];
    }

    String description() {
        if (!hasData) return "対象月の取引データがありません";
        return String.format(Locale.JAPAN,
                "%d年%d月の実績から5%%減らしたおすすめ予算\n生活費: %,.0f円  遊興費: %,.0f円\n貯蓄: %,.0f円  投資: %,.0f円",
                year, month, amounts[0], amounts[1], amounts[2], amounts[3]);
    }

    String periodDescription() {
        return hasData ? String.format(Locale.JAPAN, "%d年%d月の実績から5%%減らしたおすすめ予算", year, month)
                : "取引データがないため、おすすめ金額は表示できません";
    }

    String amountDescription(int index) {
        return hasData ? String.format(Locale.JAPAN, "おすすめ: %,.0f円", amounts[index])
                : "おすすめ: データなし";
    }
}
