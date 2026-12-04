package jp.co.jri.internship.fintech_sample1;

import android.app.Activity;
import android.content.Intent;

import jp.co.jri.internship.fintech_sample1.login.LoginActivity;
import jp.co.jri.internship.fintech_sample1.login.LoginRepository;

public final class SessionNavigation {
    private SessionNavigation() {
    }

    public static void logout(Activity activity) {
        LoginRepository.clearCurrentUser();
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}
