package com.rex.sms.hook;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//import dagger.hilt.android.HiltAndroidApp;

//@HiltAndroidApp
public class SmsApp extends Application {

    private static final Logger logger = LoggerFactory.getLogger(SmsApp.class);

    private SmsNotifyFactory notifyFactory;

    @Override
    public void onCreate() {
        super.onCreate();
        logger.trace("");

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        SmsReceiver.setUrlFactory(new SmsReceiver.UrlFactory() {
            @Override
            public String create() {
                return prefs.getString("PREFS_WEBHOOK_URL", BuildConfig.WEBHOOK_URL);
            }
        });
    }

    @Override
    protected void finalize() throws Throwable {
        super.finalize();
        logger.trace("{}", Integer.toHexString(hashCode()));
    }

    synchronized public SmsNotifyFactory getNotifyFactory() {
        if (notifyFactory == null) {
            notifyFactory = new SmsNotifyFactoryImpl(getApplicationContext());
        }
        return notifyFactory;
    }
}