package jp.co.jri.internship.fintech_sample1.login;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
public class LoggedInUser {

    private String userId;
    private String displayName;
    private final int consecutiveDays;

    public LoggedInUser(String userId, String displayName, int consecutiveDays) {
        this.userId = userId;
        this.displayName = displayName;
        this.consecutiveDays = consecutiveDays;
    }

    public String getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getConsecutiveDays() {
        return consecutiveDays;
    }
}
