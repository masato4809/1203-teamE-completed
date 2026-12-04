package jp.co.jri.internship.fintech_sample1.login;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class UserDataTest {
    private Date date(String value) throws Exception {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse(value);
    }

    @Test
    public void countsCalendarDaysAndResetsStreakAfterGap() throws Exception {
        TimeZone previousZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
        try {
            UserData user = new UserData("id", "password", "name", "", 0);
            user.recordLogin(date("2026-12-01 23:59"));
            assertEquals(1, user.getConsecutiveDays());

            user.recordLogin(date("2026-12-02 00:01"));
            assertEquals(2, user.getConsecutiveDays());

            user.recordLogin(date("2026-12-02 12:00"));
            assertEquals(2, user.getConsecutiveDays());

            user.recordLogin(date("2026-12-04 09:00"));
            assertEquals(0, user.getConsecutiveDays());

            user.recordLogin(date("2026-12-05 09:00"));
            assertEquals(1, user.getConsecutiveDays());
            assertEquals(5, user.toCsvRow().split(",", -1).length);
        } finally {
            TimeZone.setDefault(previousZone);
        }
    }

    @Test
    public void keepsConfiguredCsvValueOnFirstLogin() throws Exception {
        UserData user = new UserData("id", "password", "name", UserData.DUMMY_LAST_LOGIN_AT, 5);
        user.recordLogin(date("2026-12-01 09:00"));
        assertEquals(5, user.getConsecutiveDays());
    }

    @Test
    public void normalizesOldEmptyTimestamp() {
        UserData user = new UserData("id", "password", "name", "", 1);
        assertEquals("id,password,name," + UserData.DUMMY_LAST_LOGIN_AT + ",1", user.toCsvRow());
        UserData dashUser = new UserData("id", "password", "name", "-", 1);
        assertEquals(user.toCsvRow(), dashUser.toCsvRow());
    }

    @Test
    public void capsConsecutiveDaysAtThirty() throws Exception {
        UserData user = new UserData("id", "password", "name", UserData.DUMMY_LAST_LOGIN_AT, 30);
        user.recordLogin(date("2026-12-01 09:00"));
        user.recordLogin(date("2026-12-02 09:00"));
        assertEquals(30, user.getConsecutiveDays());
    }
}
