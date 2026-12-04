package jp.co.jri.internship.fintech_sample1.login;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import jp.co.jri.internship.fintech_sample1.CharacterProgression;

/**
 * CSV読み込み・認証用のユーザーデータクラス
 */
public class UserData {

    public static final String DUMMY_LAST_LOGIN_AT = "2000-01-01T00:00:00.000+0900";

    private final String userId;
    private final String password;
    private final String displayName;
    private String lastLoginAt;
    private int consecutiveDays;

    public UserData(String userId, String password, String displayName,
                    String lastLoginAt, int consecutiveDays) {
        this.userId = userId;
        this.password = password;
        this.displayName = displayName;
        // 旧形式の空欄や - も、ダミー日時へ統一する。
        this.lastLoginAt = lastLoginAt.isEmpty() || "-".equals(lastLoginAt)
                ? DUMMY_LAST_LOGIN_AT : lastLoginAt;
        this.consecutiveDays = CharacterProgression.displayedDays(consecutiveDays);
    }

    public String getUserId() {
        return userId;
    }

    public String getPassword() {
        return password;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getConsecutiveDays() {
        return consecutiveDays;
    }

    public String toCsvRow() {
        return userId + "," + password + "," + displayName + ","
                + lastLoginAt + "," + consecutiveDays;
    }

    public void recordLogin(Date now) throws ParseException {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US);
        format.setLenient(false);
        if (DUMMY_LAST_LOGIN_AT.equals(lastLoginAt)) {
            // CSVに設定した初期値を初回ログイン時にそのまま使う。
            consecutiveDays = Math.max(1, consecutiveDays);
        } else {
            Date previous = format.parse(lastLoginAt);
            long difference = dayNumber(now) - dayNumber(previous);
            if (difference > 0) {
                consecutiveDays = difference == 1
                        ? CharacterProgression.displayedDays(consecutiveDays + 1) : 0;
            } else if (difference < 0) {
                // 端末の日付が戻ったときは、既存の記録を維持する。
                return;
            }
        }
        lastLoginAt = format.format(now);
    }

    private static long dayNumber(Date date) {
        Calendar local = Calendar.getInstance();
        local.setTime(date);
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH));
        return utc.getTimeInMillis() / 86_400_000L;
    }
}
