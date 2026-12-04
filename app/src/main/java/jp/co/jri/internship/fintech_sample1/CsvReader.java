package jp.co.jri.internship.fintech_sample1;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Base64;
import android.util.Log;
import android.util.AtomicFile;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

import jp.co.jri.internship.fintech_sample1.login.UserData;

public class CsvReader {

    private static final String TAG = "CsvReader";
    public List<FintechData> fintechObjects = new ArrayList<>();
    public List<UserData> userObjects = new ArrayList<>();
    private String userSeedChecksum;

    // FintechDataを読み込む処理（fintechObjectsに格納される）
    // flagがtrueのとき（ローカルファイルが存在）：ローカルファイル(LocalFintechDataBase.txt)から読み込む
    // flagがfalseのとき（存在しない）：FintechDataBase.csvを読み込み、ローカルファイルに書き出してから読み込む
    public void readerFintechDataBase(Context context, Boolean flag) {

        // 環境情報をcontextから取得
        AssetManager assetManager = context.getResources().getAssets();

        // ローカルファイルのファイル名を定義
        String filename = "LocalFintechDataBase.txt";

        try {
            InputStreamReader inputStreamReader;
            if (flag) {
                // ローカルファイルが存在するのでローカルファイルを読み込む
                FileInputStream fis = context.openFileInput(filename);
                inputStreamReader = new InputStreamReader(fis, StandardCharsets.UTF_8);
            } else {
                // ローカルファイルが存在しないのでcsvから読み込み、ローカルファイルへ書き出す
                InputStream inputStream = assetManager.open("FintechDataBase.csv");
                InputStreamReader ir = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                BufferedReader br = new BufferedReader(ir);
                String filedata;
                while ((filedata = br.readLine()) != null) {
                    try (FileOutputStream fos = context.openFileOutput(filename, Context.MODE_PRIVATE | Context.MODE_APPEND)) {
                        fos.write((filedata + "\n").getBytes(StandardCharsets.UTF_8));
                    } catch (IOException e) {
                        Log.e(TAG, "ローカルファイル書き込みエラー", e);
                    }
                }
                br.close();
                // 書き出したローカルファイルを再度読み込む
                FileInputStream fis = context.openFileInput(filename);
                inputStreamReader = new InputStreamReader(fis, StandardCharsets.UTF_8);
            }

            BufferedReader bufferReader = new BufferedReader(inputStreamReader);
            String line;
            while ((line = bufferReader.readLine()) != null) {
                // カンマ区切りで１つづつ配列に入れる
                String[] RowData = line.split(",");
                FintechData fintechData = new FintechData(
                        Integer.parseInt(RowData[0]),
                        RowData[1],
                        RowData[2],
                        RowData[3],
                        RowData[4],
                        RowData[5],
                        RowData[6],
                        RowData[7],
                        Integer.parseInt(RowData[8]),
                        Integer.parseInt(RowData[9])
                );
                fintechObjects.add(fintechData);
            }
            bufferReader.close();
        } catch (IOException e) {
            Log.e(TAG, "CSV読み込みエラー", e);
        }
    }

    // UserDataを読み込む処理（userObjectsに格納される）
    public void readerUserDataBase(Context context) throws IOException {
        AssetManager assetManager = context.getResources().getAssets();
        File localFile = new File(context.getFilesDir(), "UserDataBase.csv");
        byte[] seed;
        try (InputStream assetInput = assetManager.open("UserDataBase.csv");
             ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = assetInput.read(buffer)) != -1) {
                bytes.write(buffer, 0, count);
            }
            seed = bytes.toByteArray();
        }
        String dashSeedChecksum;
        String emptySeedChecksum;
        String emptySeedWithEmptyLineChecksum;
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            userSeedChecksum = Base64.encodeToString(sha256.digest(seed), Base64.NO_WRAP);
            // 日時欄の表記だけが変わった場合は、端末側の連続記録を引き継ぐ。
            String dashSeed = new String(seed, StandardCharsets.UTF_8)
                    .replace("," + UserData.DUMMY_LAST_LOGIN_AT + ",", ",-,");
            String emptySeed = dashSeed.replace(",-,", ",,");
            dashSeedChecksum = Base64.encodeToString(
                    sha256.digest(dashSeed.getBytes(StandardCharsets.UTF_8)), Base64.NO_WRAP);
            emptySeedChecksum = Base64.encodeToString(
                    sha256.digest(emptySeed.getBytes(StandardCharsets.UTF_8)), Base64.NO_WRAP);
            emptySeedWithEmptyLineChecksum = Base64.encodeToString(
                    sha256.digest((emptySeed + "\n").getBytes(StandardCharsets.UTF_8)),
                    Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("Cannot calculate user CSV checksum", e);
        }
        String appliedChecksum = context.getSharedPreferences("UserDataBase", Context.MODE_PRIVATE)
                .getString("seedChecksum", null);
        boolean useLocal = localFile.exists() && (userSeedChecksum.equals(appliedChecksum)
                || dashSeedChecksum.equals(appliedChecksum)
                || emptySeedChecksum.equals(appliedChecksum)
                || emptySeedWithEmptyLineChecksum.equals(appliedChecksum));
        try (InputStream inputStream = useLocal
                    ? new AtomicFile(localFile).openRead()
                    : new ByteArrayInputStream(seed);
             BufferedReader bufferReader = new BufferedReader(
                     new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = bufferReader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                // カンマ区切りで１つづつ配列に入れる
                String[] RowData = line.split(",", -1);
                if (RowData.length != 5 && RowData.length != 6) {
                    throw new IOException("Invalid user CSV row");
                }
                // 旧形式の6列目には連続記録、5列目には廃止した累計日数が入る。
                UserData userData = new UserData(
                        RowData[0],
                        RowData[1],
                        RowData[2],
                        RowData[3],
                        Integer.parseInt(RowData[RowData.length - 1])
                );
                userObjects.add(userData);
            }
        }
    }

    public void writeUserDataBase(Context context) throws IOException {
        AtomicFile file = new AtomicFile(new File(context.getFilesDir(), "UserDataBase.csv"));
        FileOutputStream output = null;
        try {
            output = file.startWrite();
            for (UserData user : userObjects) {
                output.write((user.toCsvRow() + "\n").getBytes(StandardCharsets.UTF_8));
            }
            file.finishWrite(output);
            context.getSharedPreferences("UserDataBase", Context.MODE_PRIVATE).edit()
                    .putString("seedChecksum", userSeedChecksum).apply();
        } catch (IOException e) {
            if (output != null) {
                file.failWrite(output);
            }
            throw e;
        }
    }
}
