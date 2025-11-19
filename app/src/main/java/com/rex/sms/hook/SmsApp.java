package com.rex.sms.hook;

import android.app.Application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//import dagger.hilt.android.HiltAndroidApp;

//@HiltAndroidApp
public class SmsApp extends Application {

    private static final Logger sLogger = LoggerFactory.getLogger(SmsApp.class);

    private SmsNotifyFactory mNotifyFactory;

    @Override
    public void onCreate() {
        super.onCreate();
        sLogger.trace("");
    }

    @Override
    protected void finalize() throws Throwable {
        super.finalize();
        sLogger.trace("{}", Integer.toHexString(hashCode()));
    }

    synchronized public SmsNotifyFactory getNotifyFactory() {
        if (mNotifyFactory == null) {
            mNotifyFactory = new SmsNotifyFactoryImpl(getApplicationContext());
        }
        return mNotifyFactory;
    }
}