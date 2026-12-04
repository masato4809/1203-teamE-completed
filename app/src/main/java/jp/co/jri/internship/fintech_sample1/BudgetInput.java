
package jp.co.jri.internship.fintech_sample1;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AtomicFile;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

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

final class BudgetInput {

    static final String TOTAL = "total";
    static final String[] CATEGORIES = {
            "living", "leisure", "savings", "investment"
    };

    private static final String FILE_NAME = "budget.csv";
    private static final String LEGACY_FILE_NAME = "bugget.csv";
    private static final String HEADER =
            "userId,targetMonth,total,living,leisure,savings,investment,updatedAt\n";

    private BudgetInput() {}

    private static String currentMonth() {
        return new SimpleDateFormat("yyyy-MM", Locale.JAPAN)
                .format(new Date());
    }

    private static String currentTimestamp() {
        return new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss",
                Locale.JAPAN
        ).format(new Date());
    }

    private static AtomicFile file(Context context) {
        File currentFile = new File(context.getFilesDir(), FILE_NAME);
        File oldFile = new File(context.getFilesDir(), LEGACY_FILE_NAME);

        // 以前の名前で保存したデータがあれば、新しい名前へ引き継ぐ
        if (!currentFile.exists() && oldFile.exists()) {
            if (!oldFile.renameTo(currentFile)) {
                Log.e("BudgetInput", "Failed to rename old budget CSV");
            }
        }

        return new AtomicFile(currentFile);
    }

    private static String[] emptyRow(String userId, String month) {
        return new String[]{
                userId, month, "", "", "", "", "", ""
        };
    }

    private static List<String[]> readRows(
            BufferedReader reader,
            String currentUserId,
            boolean[] legacyFormat
    ) throws IOException {

        String header = reader.readLine();
        List<String[]> rows = new ArrayList<>();

        if (header == null) {
            return rows;
        }

        String line;
        while ((line = reader.readLine()) != null) {
            String[] fields = line.split(",", -1);

            if (header.startsWith("userId,targetMonth,")
                    && fields.length == 8) {
                rows.add(fields);

            } else if (header.startsWith("userId,")
                    && fields.length == 6) {
                // 旧形式のユーザー別データを、今月のデータとして引き継ぐ
                legacyFormat[0] = true;
                String[] migrated = emptyRow(fields[0], currentMonth());
                System.arraycopy(fields, 1, migrated, 2, 5);
                migrated[7] = currentTimestamp();
                rows.add(migrated);

            } else if (header.startsWith("total,")
                    && fields.length == 5) {
                // 以前の単一ユーザー形式を現在のユーザーへ引き継ぐ
                legacyFormat[0] = true;
                String[] migrated = emptyRow(
                        currentUserId,
                        currentMonth()
                );
                System.arraycopy(fields, 0, migrated, 2, 5);
                migrated[7] = currentTimestamp();
                rows.add(migrated);
            }
        }

        return rows;
    }

    private static synchronized List<String[]> loadRows(
            Context context,
            String userId
    ) {
        AtomicFile csv = file(context);
        boolean hasSavedFile = csv.getBaseFile().exists();
        boolean[] legacyFormat = {false};
        List<String[]> rows;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        hasSavedFile
                                ? csv.openRead()
                                : context.getAssets().open(FILE_NAME),
                        StandardCharsets.UTF_8
                ))) {
            rows = readRows(reader, userId, legacyFormat);

        } catch (IOException e) {
            Log.e("BudgetInput", "Failed to read budget CSV", e);
            rows = new ArrayList<>();
        }

        if (hasSavedFile) {
            if (legacyFormat[0]) {
                writeRows(context, rows);
            }
            return rows;
        }

        boolean hasCurrentMonthRow = false;
        for (String[] row : rows) {
            if (userId.equals(row[0])
                    && currentMonth().equals(row[1])) {
                hasCurrentMonthRow = true;
                break;
            }
        }

        if (!hasCurrentMonthRow) {
            SharedPreferences old = context.getSharedPreferences(
                    "budgets",
                    Context.MODE_PRIVATE
            );

            String[] migrated = {
                    userId,
                    currentMonth(),
                    old.getString(TOTAL, ""),
                    old.getString(CATEGORIES[0], ""),
                    old.getString(CATEGORIES[1], ""),
                    old.getString(CATEGORIES[2], ""),
                    old.getString(CATEGORIES[3], ""),
                    currentTimestamp()
            };

            for (int i = 2; i <= 6; i++) {
                if (!migrated[i].isEmpty()) {
                    rows.add(migrated);
                    break;
                }
            }
        }

        return rows;
    }

    static synchronized String[] load(Context context, String userId) {
        String month = currentMonth();

        if (userId == null || userId.isEmpty()) {
            return emptyRow("", month);
        }

        for (String[] row : loadRows(context, userId)) {
            if (userId.equals(row[0]) && month.equals(row[1])) {
                return row;
            }
        }

        return emptyRow(userId, month);
    }

    private static boolean writeRows(Context context, List<String[]> rows) {
        AtomicFile csv = file(context);
        FileOutputStream stream = null;

        try {
            stream = csv.startWrite();

            StringBuilder content = new StringBuilder(HEADER);
            for (String[] row : rows) {
                content.append(String.join(",", row)).append('\n');
            }

            stream.write(content.toString().getBytes(StandardCharsets.UTF_8));
            csv.finishWrite(stream);
            return true;

        } catch (IOException e) {
            if (stream != null) {
                csv.failWrite(stream);
            }
            Log.e("BudgetInput", "Failed to save budget CSV", e);
            return false;
        }
    }

    private static synchronized boolean save(
            Context context,
            String userId,
            String key,
            String value
    ) {
        if (userId == null || userId.isEmpty()) {
            return false;
        }

        int index = TOTAL.equals(key) ? 2 : -1;

        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(key)) {
                index = i + 3;
            }
        }

        if (index < 0) {
            return false;
        }

        String month = currentMonth();
        List<String[]> rows = loadRows(context, userId);
        String[] target = null;

        for (String[] row : rows) {
            if (userId.equals(row[0]) && month.equals(row[1])) {
                target = row;
                break;
            }
        }

        if (target == null) {
            target = emptyRow(userId, month);
            rows.add(target);
        }

        target[index] = value;
        target[7] = currentTimestamp();

        return writeRows(context, rows);
    }

    static void bind(
            EditText input,
            Context context,
            String userId,
            String key,
            Runnable onChange
    ) {
        int index = TOTAL.equals(key) ? 2 : -1;

        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(key)) {
                index = i + 3;
            }
        }

        if (index >= 0) {
            input.setText(load(context, userId)[index]);
        }

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after
            ) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count
            ) {
                if (!save(context, userId, key, s.toString())) {
                    Toast.makeText(
                            context,
                            "予算を保存できませんでした",
                            Toast.LENGTH_SHORT
                    ).show();
                }

                if (onChange != null) {
                    onChange.run();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
}