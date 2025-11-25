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

    private static final Logger logger = LoggerFactory.getLogger(SmsNotifyFactoryImpl.class);

    private final Context context;

    public SmsNotifyFactoryImpl(Context ctx) {
        logger.trace("");
        context = ctx;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManagerCompat manager = NotificationManagerCompat.from(ctx);
            manager.createNotificationChannel(new NotificationChannelCompat.Builder(NOTIFY_CHANNEL_DEFAULT, NotificationManagerCompat.IMPORTANCE_LOW)
                    .setName(ctx.getString(R.string.notify_channel_default))
                    .setDescription(ctx.getString(R.string.notify_channel_default_description))
                    .build());
        }
    }

    @Override
    public Notification createConfirm(UUID workId, String from, String message) {
        logger.trace("workId=<{}> from=<{}> message=<{}>", workId, from, message);
//        return new NotificationCompat.Builder(context, NOTIFY_CHANNEL_DEFAULT)
//                .setOngoing(true)
//                .setWhen(0)
//                .setPriority(NotificationCompat.PRIORITY_HIGH) // For compat Android 7.0 and lower, since Android 8.0 (API-26) use NotificationChannel.setImportance() instead
//                .setCategory(NotificationCompat.CATEGORY_CALL)
//                .setContentTitle(context.getString(R.string.notify_title_confirm))
//                .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher)) // Show in notification view
//                .setSmallIcon(R.drawable.ic_notify_droid)
//                .setContentText(context.getString(R.string.notify_content, message))
//                .setContentIntent(createViewPendingIntent())
//                .setFullScreenIntent(createViewPendingIntent(), true)
//                .addAction(R.drawable.ic_accept, context.getString(R.string.notify_button_accept), createAcceptPendingIntent(workId))
//                .addAction(R.drawable.ic_reject, context.getString(R.string.notify_button_skip), createSkipPendingIntent(workId))
//                .build();
        return new NotificationCompat.Builder(context, NOTIFY_CHANNEL_DEFAULT)
                .setPriority(NotificationCompat.PRIORITY_HIGH) // For compat Android 7.0 and lower, since Android 8.0 (API-26) use NotificationChannel.setImportance() instead
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setContentTitle(context.getString(R.string.notify_title_forward))
                .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher)) // Show in notification view
                .setSmallIcon(R.drawable.ic_notify_droid)
                .setContentText(context.getString(R.string.notify_content, message))
                .setContentIntent(createViewPendingIntent())
                .setFullScreenIntent(createViewPendingIntent(), true)
                .setWhen(System.currentTimeMillis() + 15000)
                .setChronometerCountDown(true)
                .setUsesChronometer(true)
                .build();
    }

    @Override
    public Notification createResult(UUID workId, boolean result) {
        logger.trace("workId=<{}> result=<{}>", workId, result);
        return new NotificationCompat.Builder(context, NOTIFY_CHANNEL_DEFAULT)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT) // For compat Android 7.0 and lower, since Android 8.0 (API-26) use NotificationChannel.setImportance() instead
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setContentTitle(context.getString(R.string.app_name))
                .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher)) // Show in notification view
                .setSmallIcon(R.drawable.ic_notify_droid)
                .setContentText(context.getString(result ? R.string.notify_result_success : R.string.notify_result_failure))
                .setContentIntent(createViewPendingIntent())
                .setAutoCancel(true)
                .setChronometerCountDown(true)
                .setUsesChronometer(true)
                .setWhen(5)
                .build();
    }

    private PendingIntent createViewPendingIntent() {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        Intent intent = new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                //.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                //.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                .setAction(Intent.ACTION_VIEW);
        return PendingIntent.getActivity(context, 0, intent, flags);
    }

    private PendingIntent createAcceptPendingIntent(UUID workId) {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        Intent intent = new Intent(SmsNotifyActionReceiver.ACTION_ACCEPT)
                .setPackage(context.getPackageName())
                .putExtra(SmsNotifyActionReceiver.ARG_ID, workId);
        return PendingIntent.getBroadcast(context, 0, intent, flags);
    }

    private PendingIntent createSkipPendingIntent(UUID workId) {
        return WorkManager.getInstance(context.getApplicationContext())
                .createCancelPendingIntent(workId);
    }
}