package jp.co.jri.internship.fintech_sample1.login;

import android.content.Context;
import android.util.Log;

import java.io.IOException;
import java.util.Date;

import jp.co.jri.internship.fintech_sample1.CsvReader;

/**
 * ユーザー認証を行うデータソースクラス
 */
public class LoginDataSource {

    /**
     * ユーザー認証を行う
     * @param userId ユーザーID
     * @param password パスワード
     * @param context コンテキスト（CSV読み込み用）
     * @return 認証結果（成功時はLoggedInUser、失敗時はError）
     */
    public Result<LoggedInUser> login(String userId, String password, Context context) {

        try {
            // CsvReaderでユーザーデータを読み込む
            CsvReader csvReader = new CsvReader();
            csvReader.readerUserDataBase(context);

            // ユーザーIDとパスワードが一致するユーザーを検索
            for (UserData user : csvReader.userObjects) {
                if (user.getUserId().equals(userId) && user.getPassword().equals(password)) {
                    // 認証成功
                    user.recordLogin(new Date());
                    csvReader.writeUserDataBase(context);
                    LoggedInUser loggedInUser = new LoggedInUser(
                            user.getUserId(), user.getDisplayName(),
                            user.getConsecutiveDays());
                    return new Result.Success<>(loggedInUser);
                }
            }

            // 認証失敗（該当ユーザーなし、またはパスワード不一致）
            return new Result.Error(new Exception("ユーザーIDまたはパスワードが正しくありません"));

        } catch (Exception e) {
            Log.e("LoginDataSource", "Failed to load or update user data", e);
            return new Result.Error(new IOException("Error logging in", e));
        }
    }
}
