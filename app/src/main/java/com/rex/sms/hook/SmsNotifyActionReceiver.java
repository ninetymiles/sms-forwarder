package com.rex.sms.hook;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class SmsNotifyActionReceiver extends BroadcastReceiver {

    private static final Logger logger = LoggerFactory.getLogger(SmsNotifyActionReceiver.class);

    public static final String ACTION_ACCEPT = "com.rex.sms.hook.action.ACCEPT";
    public static final String ACTION_REJECT = "com.rex.sms.hook.action.REJECT";

    public static final String ARG_ID  = "id";
    public static final String ARG_URL = "webhook";
    public static final String ARG_SENDER = "sender";
    public static final String ARG_MESSAGE = "message";

    @Override
    public void onReceive(Context context, Intent intent) {
        logger.trace("intent={}", intent);
        if (intent.getAction() == null) {
            return;
        }

        String id = intent.getStringExtra(ARG_ID);
        String url = intent.getStringExtra(ARG_URL);
        String sender = intent.getStringExtra(ARG_SENDER);
        String message = intent.getStringExtra(ARG_MESSAGE);

        logger.info("Receive broadcast {}", intent.getAction());
        switch (intent.getAction()) {
        case ACTION_ACCEPT:
            OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(SmsReceiver.ForwardWorker.class)
                    .setInitialDelay(15, TimeUnit.SECONDS)
                    .setInputData(new Data.Builder()
                            .putString(SmsReceiver.ForwardWorker.WEBHOOK, url)
                            .putString(SmsReceiver.ForwardWorker.SENDER, sender)
                            .putString(SmsReceiver.ForwardWorker.MESSAGE, message)
                            .build())
                    .setConstraints(new Constraints.Builder()
                            .setRequiredNetworkType(NetworkType.CONNECTED)
                            .build())
                    .build();
            WorkManager.getInstance(context.getApplicationContext())
                    .enqueue(request);
            break;
        case ACTION_REJECT:
            WorkManager.getInstance(context.getApplicationContext())
                    .cancelWorkById(UUID.fromString(id));
            break;
        }
    }
}
