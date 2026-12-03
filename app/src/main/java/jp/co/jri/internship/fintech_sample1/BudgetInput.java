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
import java.util.ArrayList;
import java.util.List;

final class BudgetInput {
    static final String TOTAL = "total";
    static final String[] CATEGORIES = {"living", "leisure", "savings", "investment"};
    private static final String FILE_NAME = "bugget.csv";
    private static final String HEADER = "userId,total,living,leisure,savings,investment\n";

    private BudgetInput() {}

    private static AtomicFile file(Context context) {
        return new AtomicFile(new File(context.getFilesDir(), FILE_NAME));
    }

    private static String[] emptyRow(String userId) {
        return new String[]{userId, "", "", "", "", ""};
    }

    private static List<String[]> readRows(BufferedReader reader, String currentUserId,
                                           boolean[] legacyFormat)
            throws IOException {
        String header = reader.readLine();
        List<String[]> rows = new ArrayList<>();
        if (header == null) return rows;
        String line;
        while ((line = reader.readLine()) != null) {
            String[] fields = line.split(",", -1);
            if (header.startsWith("userId,") && fields.length == 6) {
                rows.add(fields);
            } else if (header.startsWith("total,") && fields.length == 5) {
                // 以前の単一ユーザ形式は、現在ログイン中のユーザに引き継ぐ。
                legacyFormat[0] = true;
                String[] migrated = emptyRow(currentUserId);
                System.arraycopy(fields, 0, migrated, 1, fields.length);
                rows.add(migrated);
            }
        }
        return rows;
    }

    private static synchronized List<String[]> loadRows(Context context, String userId) {
        AtomicFile csv = file(context);
        boolean hasSavedFile = csv.getBaseFile().exists();
        boolean[] legacyFormat = {false};
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                hasSavedFile ? csv.openRead() : context.getAssets().open(FILE_NAME),
                StandardCharsets.UTF_8))) {
            List<String[]> rows = readRows(reader, userId, legacyFormat);
            if (hasSavedFile) {
                if (legacyFormat[0]) writeRows(context, rows);
                return rows;
            }
            SharedPreferences old = context.getSharedPreferences("budgets", Context.MODE_PRIVATE);
            String[] migrated = {userId, old.getString(TOTAL, ""),
                    old.getString(CATEGORIES[0], ""), old.getString(CATEGORIES[1], ""),
                    old.getString(CATEGORIES[2], ""), old.getString(CATEGORIES[3], "")};
            for (int i = 1; i < migrated.length; i++) {
                if (!migrated[i].isEmpty()) {
                    rows.add(migrated);
                    break;
                }
            }
            return rows;
        } catch (IOException e) {
            Log.e("BudgetInput", "Failed to read budget CSV", e);
            return new ArrayList<>();
        }
    }

    static synchronized String[] load(Context context, String userId) {
        if (userId == null || userId.isEmpty()) return emptyRow("");
        for (String[] row : loadRows(context, userId)) {
            if (userId.equals(row[0])) return row;
        }
        return emptyRow(userId);
    }

    private static boolean writeRows(Context context, List<String[]> rows) {
        AtomicFile csv = file(context);
        FileOutputStream stream = null;
        try {
            stream = csv.startWrite();
            StringBuilder content = new StringBuilder(HEADER);
            for (String[] row : rows) content.append(String.join(",", row)).append('\n');
            stream.write(content.toString().getBytes(StandardCharsets.UTF_8));
            csv.finishWrite(stream);
            return true;
        } catch (IOException e) {
            if (stream != null) csv.failWrite(stream);
            Log.e("BudgetInput", "Failed to save budget CSV", e);
            return false;
        }
    }

    private static synchronized boolean save(Context context, String userId, String key, String value) {
        if (userId == null || userId.isEmpty()) return false;
        int index = TOTAL.equals(key) ? 1 : -1;
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(key)) index = i + 2;
        }
        if (index < 0) return false;
        List<String[]> rows = loadRows(context, userId);
        String[] target = null;
        for (String[] row : rows) {
            if (userId.equals(row[0])) {
                target = row;
                break;
            }
        }
        if (target == null) {
            target = emptyRow(userId);
            rows.add(target);
        }
        target[index] = value;
        return writeRows(context, rows);
    }

    static void bind(EditText input, Context context, String userId, String key, Runnable onChange) {
        int index = TOTAL.equals(key) ? 1 : -1;
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(key)) index = i + 2;
        }
        if (index >= 0) input.setText(load(context, userId)[index]);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!save(context, userId, key, s.toString())) {
                    Toast.makeText(context, "予算を保存できませんでした", Toast.LENGTH_SHORT).show();
                }
                if (onChange != null) onChange.run();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    static float[] chartValues(Context context, String userId) {
        String[] saved = load(context, userId);
        float[] values = new float[CATEGORIES.length];
        float total = 0f;
        for (int i = 0; i < CATEGORIES.length; i++) {
            try {
                values[i] = Math.max(0f, Float.parseFloat(saved[i + 2]));
                if (!Float.isFinite(values[i])) values[i] = 0f;
            } catch (NumberFormatException e) {
                values[i] = 0f;
            }
            total += values[i];
        }
        return total > 0f ? values : new float[]{50f, 20f, 20f, 10f};
    }
}
