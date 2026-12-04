package jp.co.jri.internship.fintech_sample1;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

final class BudgetCsv {

    private static final String ALL_FILE = "budget_all.csv";
    private static final String CATEGORY_FILE = "budget_category.csv";

    private static final String ALL_HEADER =
            "対象年月,予算額,更新日時";

    private static final String CATEGORY_HEADER =
            "対象年月,カテゴリー,予算額,更新日時";

    private BudgetCsv() {
    }

    // 全体予算を保存
    static synchronized boolean saveAll(
            Context context,
            String amount
    ) {
        if (!isValidAmount(amount)) {
            return false;
        }

        Date now = new Date();
        String month = getMonth(now);
        String updatedAt = getUpdatedAt(now);

        try {
            List<String> oldLines = readLines(
                    context,
                    ALL_FILE,
                    ALL_HEADER,
                    3
            );

            List<String> newLines = new ArrayList<>();

            for (String line : oldLines) {
                String[] columns = line.split(",", -1);

                // 同じ月の古い全体予算は置き換える
                if (!month.equals(columns[0])) {
                    newLines.add(line);
                }
            }

            newLines.add(
                    month + "," + amount + "," + updatedAt
            );

            return writeLines(
                    context,
                    ALL_FILE,
                    ALL_HEADER,
                    newLines
            );

        } catch (IOException e) {
            Log.e("BudgetCsv", "全体予算の保存に失敗", e);
            return false;
        }
    }

    // カテゴリー別予算を保存
    static synchronized boolean saveCategories(
            Context context,
            String[] amounts
    ) {
        String[] categories = {
                "生活費",
                "遊興費",
                "貯蓄",
                "投資"
        };

        if (amounts == null || amounts.length != categories.length) {
            return false;
        }

        for (String amount : amounts) {
            if (!isValidAmount(amount)) {
                return false;
            }
        }

        Date now = new Date();
        String month = getMonth(now);
        String updatedAt = getUpdatedAt(now);

        try {
            List<String> oldLines = readLines(
                    context,
                    CATEGORY_FILE,
                    CATEGORY_HEADER,
                    4
            );

            List<String> newLines = new ArrayList<>();

            for (String line : oldLines) {
                String[] columns = line.split(",", -1);
                boolean replace = false;

                // 同じ月・カテゴリーの古いデータを置き換える
                for (String category : categories) {
                    if (month.equals(columns[0])
                            && category.equals(columns[1])) {
                        replace = true;
                        break;
                    }
                }

                if (!replace) {
                    newLines.add(line);
                }
            }

            for (int i = 0; i < categories.length; i++) {
                newLines.add(
                        month + ","
                                + categories[i] + ","
                                + amounts[i] + ","
                                + updatedAt
                );
            }

            return writeLines(
                    context,
                    CATEGORY_FILE,
                    CATEGORY_HEADER,
                    newLines
            );

        } catch (IOException e) {
            Log.e("BudgetCsv", "カテゴリー予算の保存に失敗", e);
            return false;
        }
    }

    // 金額が0以上の整数か確認
    static boolean isValidAmount(String amount) {
        if (amount == null || !amount.matches("[0-9]+")) {
            return false;
        }

        try {
            Long.parseLong(amount);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static String getMonth(Date date) {
        return new SimpleDateFormat(
                "yyyy-MM",
                Locale.JAPAN
        ).format(date);
    }

    private static String getUpdatedAt(Date date) {
        return new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss",
                Locale.JAPAN
        ).format(date);
    }

    /**
     * 端末内にCSVがあればそれを読み込む。
     * なければassetsのダミーCSVを読み込む。
     */
    private static List<String> readLines(
            Context context,
            String fileName,
            String expectedHeader,
            int columnCount
    ) throws IOException {

        File target = new File(context.getFilesDir(), fileName);
        AtomicFile atomicFile = new AtomicFile(target);

        List<String> lines = new ArrayList<>();

        try (
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                target.exists()
                                        ? atomicFile.openRead()
                                        : context.getAssets().open(fileName),
                                StandardCharsets.UTF_8
                        )
                )
        ) {
            String header = reader.readLine();

            if (!expectedHeader.equals(header)) {
                throw new IOException(
                        fileName + " のヘッダーが正しくありません"
                );
            }

            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                if (line.split(",", -1).length != columnCount) {
                    throw new IOException(
                            fileName + " の行の形式が正しくありません"
                    );
                }

                lines.add(line);
            }
        }

        return lines;
    }

    // 端末内にCSVを保存
    private static boolean writeLines(
            Context context,
            String fileName,
            String header,
            List<String> lines
    ) {
        File target = new File(context.getFilesDir(), fileName);
        AtomicFile atomicFile = new AtomicFile(target);

        StringBuilder content = new StringBuilder();
        content.append(header).append('\n');

        for (String line : lines) {
            content.append(line).append('\n');
        }

        FileOutputStream stream = null;

        try {
            stream = atomicFile.startWrite();

            stream.write(
                    content.toString().getBytes(StandardCharsets.UTF_8)
            );

            atomicFile.finishWrite(stream);
            return true;

        } catch (IOException e) {
            if (stream != null) {
                atomicFile.failWrite(stream);
            }

            Log.e("BudgetCsv", fileName + " の書き込みに失敗", e);
            return false;
        }
    }

    // 読み込んだ今月の予算
    static class MonthlyBudget {

        // true：全体予算、false：カテゴリー別予算
        final boolean isAllBudget;

        // 全体予算で登録した場合の金額
        final long totalAmount;

        // カテゴリー別に登録した場合の金額
        final long[] categoryAmounts;

        final String updatedAt;

        MonthlyBudget(
                boolean isAllBudget,
                long totalAmount,
                long[] categoryAmounts,
                String updatedAt
        ) {
            this.isAllBudget = isAllBudget;
            this.totalAmount = totalAmount;
            this.categoryAmounts = categoryAmounts;
            this.updatedAt = updatedAt;
        }
    }

    // 今月の予算を読み込み、最後に登録された方法を返す
    static synchronized MonthlyBudget loadCurrentMonth(Context context)
            throws IOException {

        String currentMonth = getMonth(new Date());

        MonthlyBudget allBudget = null;
        MonthlyBudget categoryBudget = null;

        // 全体予算CSVを読み込む
        List<String> allLines = readLines(
                context,
                ALL_FILE,
                ALL_HEADER,
                3
        );

        for (String line : allLines) {
            String[] columns = line.split(",", -1);

            if (!currentMonth.equals(columns[0])) {
                continue;
            }

            if (!isValidAmount(columns[1])) {
                throw new IOException("全体予算の金額が正しくありません");
            }

            checkTimestamp(columns[2]);

            if (allBudget != null) {
                throw new IOException("今月の全体予算が重複しています");
            }

            allBudget = new MonthlyBudget(
                    true,
                    Long.parseLong(columns[1]),
                    null,
                    columns[2]
            );
        }

        // カテゴリー別予算CSVを読み込む
        List<String> categoryLines = readLines(
                context,
                CATEGORY_FILE,
                CATEGORY_HEADER,
                4
        );

        String[] categoryNames = {
                "生活費",
                "遊興費",
                "貯蓄",
                "投資"
        };

        long[] amounts = new long[categoryNames.length];
        boolean[] found = new boolean[categoryNames.length];

        String categoryUpdatedAt = null;
        int foundCount = 0;

        for (String line : categoryLines) {
            String[] columns = line.split(",", -1);

            if (!currentMonth.equals(columns[0])) {
                continue;
            }

            int categoryIndex = -1;

            for (int i = 0; i < categoryNames.length; i++) {
                if (categoryNames[i].equals(columns[1])) {
                    categoryIndex = i;
                    break;
                }
            }

            if (categoryIndex < 0) {
                throw new IOException(
                        "不明なカテゴリーがあります: " + columns[1]
                );
            }

            if (found[categoryIndex]) {
                throw new IOException(
                        "今月のカテゴリー予算が重複しています: " + columns[1]
                );
            }

            if (!isValidAmount(columns[2])) {
                throw new IOException(
                        columns[1] + "の金額が正しくありません"
                );
            }

            checkTimestamp(columns[3]);

            if (categoryUpdatedAt == null) {
                categoryUpdatedAt = columns[3];
            } else if (!categoryUpdatedAt.equals(columns[3])) {
                throw new IOException(
                        "カテゴリー予算の更新日時が一致しません"
                );
            }

            amounts[categoryIndex] = Long.parseLong(columns[2]);
            found[categoryIndex] = true;
            foundCount++;
        }

        if (foundCount > 0 && foundCount != categoryNames.length) {
            throw new IOException(
                    "今月のカテゴリー予算が4項目そろっていません"
            );
        }

        if (foundCount == categoryNames.length) {
            categoryBudget = new MonthlyBudget(
                    false,
                    0L,
                    amounts,
                    categoryUpdatedAt
            );
        }

        // 今月のデータがない場合
        if (allBudget == null && categoryBudget == null) {
            return null;
        }

        if (allBudget == null) {
            return categoryBudget;
        }

        if (categoryBudget == null) {
            return allBudget;
        }

        // yyyy-MM-dd'T'HH:mm:ss は文字列でも日時順に比較できる
        int comparison = allBudget.updatedAt.compareTo(
                categoryBudget.updatedAt
        );

        if (comparison > 0) {
            return allBudget;
        } else if (comparison < 0) {
            return categoryBudget;
        }

        // 秒単位の日時が同じ場合は、順序を判定できない
        throw new IOException(
                "全体予算とカテゴリー予算の更新日時が同じです"
        );
    }

    private static void checkTimestamp(String timestamp)
            throws IOException {

        if (!timestamp.matches(
                "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}"
        )) {
            throw new IOException("更新日時の形式が正しくありません");
        }
    }
    // 全体予算を先月の支出割合で4カテゴリーに配分する
// spendingの順番：生活費、遊興費、貯蓄、投資
    static long[] allocateBudget(long totalBudget, long[] spending) {

        if (totalBudget < 0L || spending == null || spending.length != 4) {
            return null;
        }

        java.math.BigInteger totalSpending = java.math.BigInteger.ZERO;

        for (long amount : spending) {
            if (amount < 0L) {
                return null;
            }

            totalSpending = totalSpending.add(
                    java.math.BigInteger.valueOf(amount)
            );
        }

        // 先月の支出合計が0円なら割合を出せない
        if (totalSpending.signum() == 0) {
            return null;
        }

        long[] result = new long[4];
        java.math.BigInteger[] remainders = new java.math.BigInteger[4];

        java.math.BigInteger budget =
                java.math.BigInteger.valueOf(totalBudget);

        long allocated = 0L;

        for (int i = 0; i < spending.length; i++) {
            // 全体予算 × そのカテゴリーの支出 ÷ 先月の支出合計
            java.math.BigInteger numerator = budget.multiply(
                    java.math.BigInteger.valueOf(spending[i])
            );

            java.math.BigInteger[] division =
                    numerator.divideAndRemainder(totalSpending);

            result[i] = division[0].longValueExact();
            remainders[i] = division[1];

            allocated += result[i];
        }

        // 端数により余った1円を、端数の大きい順に配る
        long remaining = totalBudget - allocated;

        while (remaining > 0L) {
            int largestIndex = -1;

            for (int i = 0; i < remainders.length; i++) {
                if (largestIndex == -1
                        || remainders[i].compareTo(
                        remainders[largestIndex]
                ) > 0) {
                    largestIndex = i;
                }
            }

            result[largestIndex]++;
            remainders[largestIndex] = java.math.BigInteger.valueOf(-1L);
            remaining--;
        }

        return result;
    }
}