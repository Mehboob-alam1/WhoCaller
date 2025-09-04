/*
 * Company : AndroPlaza
 * Detailed : Software Development Company in Sri Lanka
 * Developer : Buddhika
 * Contact : mallikadias16@gmail.com
 * Whatsapp : +94764269207
 */

package com.naliya.whocaller.activities;


import android.app.Application;

import com.naliya.whocaller.R;
import com.naliya.whocaller.ads.Ads;
import com.onesignal.OneSignal;


public class MyApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        initNotification();
        Ads ads = new Ads();
        ads.init(this);
    }

    public void initNotification() {
        OneSignal.setLogLevel(OneSignal.LOG_LEVEL.VERBOSE, OneSignal.LOG_LEVEL.NONE);
        OneSignal.initWithContext(this);
        OneSignal.setAppId(getString(R.string.onesignal_app_id));
        OneSignal.promptForPushNotifications();
    }


}