package com.rex.sms.hook;

import android.app.Notification;

import java.util.UUID;

public interface SmsNotifyFactory {

    String NOTIFY_CHANNEL_DEFAULT = "CH-DEFAULT";

    int NOTIFY_ID_DEFAULT = 100;

    Notification createConfirm(UUID workId, String from, String message);

    Notification createResult(UUID workId, boolean result);
}