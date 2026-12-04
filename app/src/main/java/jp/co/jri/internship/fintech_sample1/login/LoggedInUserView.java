package jp.co.jri.internship.fintech_sample1.login;

/**
 * Class exposing authenticated user details to the UI.
 */
class LoggedInUserView {
    private final String displayName;
    private final int consecutiveDays;
    //... other data fields that may be accessible to the UI

    LoggedInUserView(String displayName, int consecutiveDays) {
        this.displayName = displayName;
        this.consecutiveDays = consecutiveDays;
    }

    String getDisplayName() {
        return displayName;
    }

    int getConsecutiveDays() {
        return consecutiveDays;
    }
}
