package android.singidunum.ac.subscriptionmanager;

import android.app.Application;

import com.google.android.material.color.DynamicColors;

/**
 * Applies Material You dynamic color on Android 12+. On older devices (or when the user
 * has dynamic color disabled) the app falls back to the static scheme in colors.xml.
 */
public class SubscriptionManagerApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        DynamicColors.applyToActivitiesIfAvailable(this);
    }
}
