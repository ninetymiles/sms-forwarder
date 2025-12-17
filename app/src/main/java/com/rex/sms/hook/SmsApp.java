package com.rex.sms.hook;

import android.app.Application;
import android.content.SharedPreferences;
import android.os.StrictMode;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;
import androidx.work.Configuration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

import javax.inject.Provider;

import kotlin.text.Charsets;

//import dagger.hilt.android.HiltAndroidApp;

//@HiltAndroidApp
public class SmsApp extends Application implements Configuration.Provider {

    private Logger logger;

    private SmsNotifyFactory notifyFactory;

    @Override
    public void onCreate() {
        super.onCreate();

        // Special properties are initialized when the first logger is instantiated,
        // And that must be done when the application context is available.
        // Ref: https://github.com/tony19/logback-android/wiki
        logger = LoggerFactory.getLogger(SmsApp.class); //  /data/data/com.rex.sms.hook/files
        logger.trace("{}", Integer.toHexString(hashCode()));

        Thread.UncaughtExceptionHandler oldHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.UncaughtExceptionHandler newHandler = new UncaughtExceptionLogger(oldHandler);
        Thread.setDefaultUncaughtExceptionHandler(newHandler);

        if (BuildConfig.DEBUG) {
            StrictMode.enableDefaults();
        }
        logger.info("SmsForwarderApp <{}> - {} r{}", getPackageName(), BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE);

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

    public File getLogDir() {
        // /data/user/0/PKG_NAME/files
        return new File(getFilesDir(), "log");
    }

    synchronized public SmsNotifyFactory getNotifyFactory() {
        if (notifyFactory == null) {
            notifyFactory = new SmsNotifyFactoryImpl(getApplicationContext());
        }
        return notifyFactory;
    }
}