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

        // 月末でも月の計算がずれないようにする
        previous.set(Calendar.DAY_OF_MONTH, 1);
        previous.add(Calendar.MONTH, -1);

        return forMonth(
                context,
                previous.get(Calendar.YEAR),
                previous.get(Calendar.MONTH) + 1
        );
    }

    static BudgetRecommendation available(Context context) {
        return forPreviousMonth(context);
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

    // 先月のカテゴリー別支出額を取得する
// 順番：生活費、遊興費、貯蓄、投資
    static long[] getPreviousMonthSpending(Context context)
            throws IOException {

        Calendar previous = Calendar.getInstance();

        // 月末でも正しく先月を取得する
        previous.set(Calendar.DAY_OF_MONTH, 1);
        previous.add(Calendar.MONTH, -1);

        int year = previous.get(Calendar.YEAR);
        int month = previous.get(Calendar.MONTH) + 1;

        String monthPrefix = String.format(
                Locale.ROOT,
                "%04d/%02d/",
                year,
                month
        );

        String[] categories = {
                "生活費",
                "遊興費",
                "貯蓄",
                "投資"
        };

        long[] spent = new long[categories.length];
        boolean hasSpending = false;

        try (
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                context.getAssets().open("FintechDataBase.csv"),
                                StandardCharsets.UTF_8
                        )
                )
        ) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",", -1);

                // 列が足りない行と、先月以外の行は対象外
                if (fields.length < 9
                        || !fields[1].startsWith(monthPrefix)) {
                    continue;
                }

                long amount;

                try {
                    amount = Long.parseLong(fields[8].trim());
                } catch (NumberFormatException e) {
                    throw new IOException(
                            "支出CSVの金額が正しくありません",
                            e
                    );
                }

                // マイナス以外は支出として扱わない
                if (amount >= 0L) {
                    continue;
                }

                for (int i = 0; i < categories.length; i++) {
                    if (categories[i].equals(fields[7].trim())) {
                        try {
                            // マイナスの金額をプラスにして加算
                            long expense = Math.negateExact(amount);
                            spent[i] = Math.addExact(spent[i], expense);
                        } catch (ArithmeticException e) {
                            throw new IOException(
                                    "支出額が大きすぎます",
                                    e
                            );
                        }

                        hasSpending = true;
                        break;
                    }
                }
            }
        }

        // 先月の該当支出がなければnullを返す
        return hasSpending ? spent : null;
    }

    // ログイン日時を基準に、前月のおすすめ予算を取得する
    static BudgetRecommendation forLoginTime(
            Context context,
            String loginTime
    ) {
        if (loginTime == null
                || !loginTime.matches(
                "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}"
        )) {
            throw new IllegalArgumentException(
                    "ログイン日時の形式が正しくありません"
            );
        }

        java.text.SimpleDateFormat format =
                new java.text.SimpleDateFormat(
                        "yyyy-MM-dd'T'HH:mm:ss",
                        Locale.JAPAN
                );

        // 存在しない日付を自動補正しない
        format.setLenient(false);

        java.text.ParsePosition position =
                new java.text.ParsePosition(0);

        java.util.Date loginDate = format.parse(loginTime, position);

        if (loginDate == null || position.getIndex() != loginTime.length()) {
            throw new IllegalArgumentException(
                    "ログイン日時を読み取れませんでした"
            );
        }

        Calendar previous = Calendar.getInstance();
        previous.setTime(loginDate);

        // 月末でもずれないようにして、前月へ移動
        previous.set(Calendar.DAY_OF_MONTH, 1);
        previous.add(Calendar.MONTH, -1);

        int year = previous.get(Calendar.YEAR);
        int month = previous.get(Calendar.MONTH) + 1;

        return forMonth(context, year, month);
    }

    // ログインユーザーの日時を基準におすすめ予算を取得
    static BudgetRecommendation available(Context context, String userId) {

        // 読み取れない場合に返す「データなし」
        BudgetRecommendation noData = new BudgetRecommendation(
                0,
                0,
                new float[4],
                false
        );

        if (userId == null || userId.trim().isEmpty()) {
            Log.e("BudgetRecommendation", "ユーザーIDがありません");
            return noData;
        }

        java.io.File savedFile = new java.io.File(
                context.getFilesDir(),
                "UserDataBase.csv"
        );

        try (
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                savedFile.exists()
                                        ? new java.io.FileInputStream(savedFile)
                                        : context.getAssets().open("UserDataBase.csv"),
                                StandardCharsets.UTF_8
                        )
                )
        ) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",", -1);

                // 形式：ユーザーID,パスワード,名前,ログイン日時
                if (fields.length < 4) {
                    continue;
                }

                if (userId.equals(fields[0].trim())) {
                    String loginTime = fields[3].trim();

                    // 前に追加したforLoginTime()を使って前月を集計
                    return forLoginTime(context, loginTime);
                }
            }

            Log.e("BudgetRecommendation", "ユーザーが見つかりません");

        } catch (IOException | IllegalArgumentException e) {
            Log.e(
                    "BudgetRecommendation",
                    "ログイン日時を読み取れませんでした",
                    e
            );
        }

        return noData;
    }
}
