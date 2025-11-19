package com.rex.sms.hook;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationManagerCompat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// FIXME: Post notify and enqueue WorkRequest
public class ReceiverSms extends BroadcastReceiver {

    private static final Logger logger = LoggerFactory.getLogger(ReceiverSms.class);

    public static final String ACTION_SEND = "com.rex.sms.hook.action.SEND";

    private static SmsNotifyFactory notifyFactory;

    public static void setNotifyFactory(SmsNotifyFactory factory) {
        notifyFactory = factory;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        logger.trace("intent={}", intent);
        if (!Intent.ACTION_BOOT_COMPLETED.equalsIgnoreCase(intent.getAction())) {
            return;
        }
        logger.info("Receive BOOT_COMPLETED");
//        WorkManager.getInstance(context).enqueue(request);


        NotificationManagerCompat notifyManager = NotificationManagerCompat.from(context);

    }
}
