package jp.co.jri.internship.fintech_sample1;

public final class CharacterProgression {
    public static final int MAX_DAYS = 30;

    private CharacterProgression() {
    }

    public static int displayedDays(int consecutiveDays) {
        return Math.min(MAX_DAYS, Math.max(0, consecutiveDays));
    }

    public static int stageFor(int consecutiveDays) {
        return displayedDays(consecutiveDays) / 5;
    }
}
