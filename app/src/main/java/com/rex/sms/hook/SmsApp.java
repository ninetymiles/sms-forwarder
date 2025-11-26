package com.rex.sms.hook;

import android.app.Application;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;
import androidx.work.Configuration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Provider;

import kotlin.text.Charsets;

//import dagger.hilt.android.HiltAndroidApp;

//@HiltAndroidApp
public class SmsApp extends Application implements Configuration.Provider {

    private static final Logger logger = LoggerFactory.getLogger(SmsApp.class);

    private SmsNotifyFactory notifyFactory;

    @Override
    public void onCreate() {
        super.onCreate();
        logger.trace("");

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());

        SmsReceiver.setUrlProvider(() -> prefs.getString("PREFS_WEBHOOK_URL", BuildConfig.WEBHOOK_URL));
        SmsReceiver.setSmsRecipientProvider(() -> prefs.getString("PREFS_SMS_RECIPIENT", BuildConfig.SMS_RECIPIENT));
        SmsReceiver.setSmsFilterProvider(new Provider<String>() {
            @Override
            public String get() {
                String defKeywords = "";
                try {
                    if (!TextUtils.isEmpty(BuildConfig.SMS_KEYWORDS)) {
                        defKeywords = new String(Base64.decode(BuildConfig.SMS_KEYWORDS, Base64.DEFAULT), Charsets.UTF_8);
                    }
                } catch (Exception ex) {
                    logger.warn("Failed to parse SMS_KEYWORDS - {}", ex.toString());
                }
                return prefs.getString("PREFS_SMS_KEYWORDS", defKeywords);
            }
        });
        SmsReceiver.setNotifyFactory(new SmsNotifyFactoryImpl(getApplicationContext()));
    }

    @Override
    protected void finalize() throws Throwable {
        super.finalize();
        logger.trace("{}", Integer.toHexString(hashCode()));
    }

    @NonNull
    @Override // Configuration.Provider
    public Configuration getWorkManagerConfiguration() {
        return new Configuration.Builder()
                .setMinimumLoggingLevel(Log.DEBUG)
                .build();
    }

    synchronized public SmsNotifyFactory getNotifyFactory() {
        if (notifyFactory == null) {
            notifyFactory = new SmsNotifyFactoryImpl(getApplicationContext());
        }
        return notifyFactory;
    }
}