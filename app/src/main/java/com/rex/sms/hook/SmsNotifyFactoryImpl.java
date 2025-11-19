package com.rex.sms.hook;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;

import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.WorkManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

// FIXME: Confirm with time limit
// FIXME: Wipe out the notify will auto execute the timeout action immediately
// TODO: Add preference setting to auto skip or accept when timeout
public class SmsNotifyFactoryImpl implements SmsNotifyFactory {

    private static final Logger sLogger = LoggerFactory.getLogger(SmsNotifyFactoryImpl.class);

    private final Context mCtx;

    public SmsNotifyFactoryImpl(Context ctx) {
        sLogger.trace("");
        mCtx = ctx;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManagerCompat manager = NotificationManagerCompat.from(mCtx);
            manager.createNotificationChannel(new NotificationChannelCompat.Builder(NOTIFY_CHANNEL_DEFAULT, NotificationManagerCompat.IMPORTANCE_LOW)
                    .setName(mCtx.getString(R.string.notify_channel_default))
                    .setDescription(mCtx.getString(R.string.notify_channel_default_description))
                    .build());
        }
    }

    @Override
    public Notification createConfirm(UUID workId, String from, String message) {
        sLogger.trace("");
        return new NotificationCompat.Builder(mCtx, NOTIFY_CHANNEL_DEFAULT)
                .setOngoing(true)
                .setWhen(0)
                .setPriority(NotificationCompat.PRIORITY_HIGH) // For compat Android 7.0 and lower, since Android 8.0 (API-26) use NotificationChannel.setImportance() instead
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setContentTitle(mCtx.getString(R.string.app_name))
                .setLargeIcon(BitmapFactory.decodeResource(mCtx.getResources(), R.mipmap.ic_launcher)) // Show in notification view
                .setSmallIcon(R.drawable.ic_notify_droid)
                .setContentText(mCtx.getString(R.string.notify_content, message))
                .setContentIntent(createViewPendingIntent())
                .setFullScreenIntent(createViewPendingIntent(), true)
                .addAction(R.drawable.ic_accept, mCtx.getString(R.string.notify_button_accept), createAcceptPendingIntent(workId, message))
                .addAction(R.drawable.ic_reject, mCtx.getString(R.string.notify_button_skip), createSkipPendingIntent(workId))
                .build();
    }

    private PendingIntent createViewPendingIntent() {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        Intent intent = new Intent(mCtx, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                //.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                //.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                .setAction(Intent.ACTION_VIEW);
        return PendingIntent.getActivity(mCtx, 0, intent, flags);
    }

    private PendingIntent createAcceptPendingIntent(UUID workId, String message) {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        Intent intent = new Intent(ReceiverSms.ACTION_SEND)
                .setPackage(mCtx.getPackageName())
                .putExtra("workId", workId)
                .putExtra("message", message);
        return PendingIntent.getBroadcast(mCtx, 0, intent, flags);
    }

    private PendingIntent createSkipPendingIntent(UUID workId) {
        return WorkManager.getInstance(mCtx)
                .createCancelPendingIntent(workId);
    }
}