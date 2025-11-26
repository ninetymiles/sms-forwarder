package com.rex.sms.hook;

import android.Manifest;
import android.app.Notification;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.common.base.Strings;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.gson.Gson;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.inject.Provider;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SmsReceiver extends BroadcastReceiver {

    private static final Logger logger = LoggerFactory.getLogger(SmsReceiver.class);

    public static final String TAG = "forward_sms";

    private static SmsNotifyFactory notifyFactory;
    private static Provider<String> urlProvider;
    private static Provider<String> smsFilterProvider;
    private static Provider<String> smsRecipientProvider;

    public static void setNotifyFactory(SmsNotifyFactory factory) {
        notifyFactory = factory;
    }

    public static void setUrlProvider(Provider<String> provider) {
        urlProvider = provider;
    }
    public static void setSmsFilterProvider(Provider<String> provider) {
        smsFilterProvider = provider;
    }
    public static void setSmsRecipientProvider(Provider<String> provider) {
        smsRecipientProvider = provider;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        logger.trace("intent={}", intent);
        if (!Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) {
            return;
        }
        logger.info("Receive broadcast SMS_RECEIVED");

        String sender = null;
        StringBuilder body = new StringBuilder();
        SmsMessage[] messages = Telephony.Sms.Intents.getMessagesFromIntent(intent);
        if (messages != null) {
            logger.debug("Received total={}", messages.length);
            for (int i = 0; i < messages.length; i++) {
                SmsMessage msg = messages[i];
                logger.debug("Received[{}] sender=<{}> message=<{}>", i,
                        msg.getDisplayOriginatingAddress(),
                        msg.getDisplayMessageBody());
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
                    logger.debug("Received[{}] recipient=<{}> timestamp=<{}>", i,
                            msg.getRecipientAddress(),
                            msg.getTimestampMillis());
                }

                sender = msg.getDisplayOriginatingAddress();
                body.append(msg.getDisplayMessageBody());
            }
        }
        String message = body.toString();
        if (Strings.isNullOrEmpty(sender) || Strings.isNullOrEmpty(message)) {
            logger.warn("Empty sender or message");
            return;
        }
        if (smsFilterProvider != null) {
            String filter = smsFilterProvider.get();
            if (!TextUtils.isEmpty(filter)) {
                boolean matched = false;
                String[] keywords = filter.split(" ");
                for (String k : keywords) {
                    matched |= message.contains(k);
                }
                if (!matched) {
                    logger.warn("Message filter not matched");
                    return;
                }
            }
        }

        ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = manager.getActiveNetworkInfo();
        if (netInfo != null) {
            NetworkInfo.State s = netInfo.getState();
            logger.debug("info={} state={}", netInfo, s);
        }

        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(ForwardWorker.class)
                .setInitialDelay(5, TimeUnit.SECONDS)
                .addTag(TAG)
                .setInputData(new Data.Builder()
                        .putString(ForwardWorker.WEBHOOK, urlProvider.get())
                        .putString(ForwardWorker.SENDER, sender)
                        .putString(ForwardWorker.MESSAGE, message)
                        .build())
//                .setConstraints(new Constraints.Builder()
//                        .setRequiredNetworkType(NetworkType.CONNECTED)
//                        .build())
                .build();
        logger.debug("request={}", request);
        WorkManager.getInstance(context.getApplicationContext())
                .enqueue(request);

        ListenableFuture<WorkInfo> info = WorkManager.getInstance(context.getApplicationContext())
                .getWorkInfoById(request.getId());
        try {
            logger.debug("state={}", info.get().getState());
        } catch (Exception ex) {
            logger.warn("Failed to get work info state - {}", ex.toString());
        }

        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        info.addListener(new Runnable() {
            @Override
            public void run() {
                logger.trace("onComplete");
                try {
                    logger.debug("state={}", info.get().getState());
                } catch (Exception ex) {
                    logger.warn("Failed to get work info state - {}", ex.toString());
                }
            }
        }, executor);
        executor.schedule(new Runnable() {
            @Override
            public void run() {
                logger.trace("onTimer");
                try {
                    logger.debug("state={}", info.get().getState());
                } catch (Exception ex) {
                    logger.warn("Failed to get work info state - {}", ex.toString());
                }
            }
        }, 6, TimeUnit.SECONDS);

        if (notifyFactory != null) {
            Notification notify = notifyFactory.createConfirm(request.getId(), sender, message);
            try {
                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                    NotificationManagerCompat.from(context)
                            .notify(SmsNotifyFactory.NOTIFY_ID_DEFAULT, notify);
                }
            } catch (Exception ex) {
                logger.warn("Failed to post notify - {}", ex.toString());
            }
        }
    }

    public static class ForwardWorker extends Worker {

        public static final String WEBHOOK  = "url";
        public static final String SENDER   = "sender";
        public static final String MESSAGE  = "message";

        private final Gson gson = new Gson();
        private final OkHttpClient client;
        private final Request request;

        // {"msgtype":"text","text":{"content":"[剪映] Test123456"}}
        public static class MsgRequset {
            public String msgtype;
            public static class Text {
                String content;
            }
            public Text text;
        }

        // {"errcode":400202,"errmsg":"错误描述:参数 text --》 content 缺失，或者参数格式不正确; 解决方案:请填充上对应参数;参考链接:请参考本接口对应文档查看参数获取方式，或者在https://open.dingtalk.com/document/  搜索对应文档;"}
        // {"errcode":310000,"errmsg":"错误描述:关键词不匹配;解决方案:请联系群管理员查看此机器人的关键词，并在发送的信息中包含此关键词;"}
        // {"errcode":0,"errmsg":"ok"}
        public static class MsgResponse {
            int errcode;
            String errmsg;
        }

        public ForwardWorker(@NonNull Context context, @NonNull WorkerParameters params) {
            super(context, params);
            logger.trace("");

            Data data = params.getInputData();
            Map<String, Object> map = data.getKeyValueMap();
            for (String key : map.keySet()) {
                logger.trace("data[{}]=<{}>", key, map.get(key));
            }
            client = new OkHttpClient.Builder()
                    .connectTimeout(15000, TimeUnit.MILLISECONDS)
                    .readTimeout(15000, TimeUnit.MILLISECONDS)
                    .build();

            MsgRequset body = new MsgRequset();
            body.msgtype = "text";
            body.text = new MsgRequset.Text();
            body.text.content = data.getString(MESSAGE);
            request = new Request.Builder()
                    .url(data.getString(WEBHOOK))
                    .post(RequestBody.create(gson.toJson(body), MediaType.get("application/json")))
                    .build();
            logger.trace("curl=<{}>", request.toCurl(true));
        }

        @NonNull
        @Override
        public Result doWork() {
            logger.trace("+");
            Result result;
            boolean success = false;
            try (Response response = client.newCall(request).execute()) {
                SmsProcessorImpl.MsgResponse resp = gson.fromJson(response.body().charStream(), SmsProcessorImpl.MsgResponse.class);
                logger.trace("errcode=<{}> errmsg=<{}>", resp.errcode, resp.errmsg);
                Data data = new Data.Builder()
                        .putInt("errcode", resp.errcode)
                        .putString("errmsg", resp.errmsg)
                        .build();
                if (resp.errcode > 0) {
                    result = Result.success(data);
                    success = true;
                } else {
                    result = Result.failure(data);
                }
            } catch (IOException ex) {
                logger.warn("Failed to send request - {}", ex.toString());
                result = Result.failure(new Data.Builder()
                        .putInt("errcode", -1)
                        .putString("errmsg", ex.getMessage())
                        .build());
            }

            if (notifyFactory != null) {
                Notification notify = notifyFactory.createResult(getId(), success);
                try {
                    if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                        NotificationManagerCompat.from(getApplicationContext())
                                .notify(SmsNotifyFactory.NOTIFY_ID_DEFAULT, notify);
                    }
                } catch (Exception ex) {
                    logger.warn("Failed to post notify - {}", ex.toString());
                }
            }
            logger.trace("- result={}", result);
            return result;
        }
    }

    public interface UrlFactory {
        String create();
    }
}
