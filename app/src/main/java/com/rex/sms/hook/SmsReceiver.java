package com.rex.sms.hook;

import android.Manifest;
import android.app.Notification;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Telephony;
import android.telephony.SmsMessage;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.gson.Gson;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SmsReceiver extends BroadcastReceiver {

    private static final Logger logger = LoggerFactory.getLogger(SmsReceiver.class);

    public static final String ACTION ="android.provider.Telephony.SMS_RECEIVED";

    private static SmsNotifyFactory notifyFactory;
    private static UrlFactory urlFactory;

    public static void setNotifyFactory(SmsNotifyFactory factory) {
        notifyFactory = factory;
    }

    public static void setUrlFactory(UrlFactory factory) {
        urlFactory = factory;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        logger.trace("intent={}", intent);
        if (!ACTION.equalsIgnoreCase(intent.getAction())) {
            return;
        }
        logger.info("Receive broadcast SMS_RECEIVED");

        SmsMessage[] messages = Telephony.Sms.Intents.getMessagesFromIntent(intent);
        if (messages != null) {
            logger.debug("Received total={}", messages.length);
            for (int i = 0; i < messages.length; i++) {
                SmsMessage msg = messages[i];
                logger.debug("Received[{}] sender=<{}> message=<{}>", i,
                        msg.getDisplayOriginatingAddress(),
                        msg.getDisplayMessageBody());

                OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(ForwardWorker.class)
//                        .setInitialDelay(15, TimeUnit.SECONDS)
                        .setInputData(new Data.Builder()
                                .putString(ForwardWorker.WEBHOOK, urlFactory.create())
                                .putString(ForwardWorker.SENDER, msg.getDisplayOriginatingAddress())
                                .putString(ForwardWorker.MESSAGE, msg.getDisplayMessageBody())
                                .build())
                        .setConstraints(new Constraints.Builder()
                                .setRequiredNetworkType(NetworkType.CONNECTED)
                                .build())
                        .build();
                WorkManager.getInstance(context)
                        .enqueue(request);

                if (notifyFactory != null) {
                    Notification notify = notifyFactory.createConfirm(request.getId(), msg.getDisplayOriginatingAddress(), msg.getDisplayMessageBody());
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
            try (Response response = client.newCall(request).execute()) {
                SmsProcessorImpl.MsgResponse resp = gson.fromJson(response.body().charStream(), SmsProcessorImpl.MsgResponse.class);
                logger.trace("errcode=<{}> errmsg=<{}>", resp.errcode, resp.errmsg);
                Data data = new Data.Builder()
                        .put("errcode", resp.errcode)
                        .put("errmsg", resp.errmsg)
                        .build();
                if (resp.errcode > 0) {
                    result = Result.success(data);
                } else {
                    result = Result.failure(data);
                }
            } catch (IOException ex) {
                logger.warn("Failed to send request - {}", ex.toString());
                result = Result.failure(new Data.Builder()
                        .put("errcode", -1)
                        .put("errmsg", ex.getMessage())
                        .build());
            }

            if (notifyFactory != null) {
                Notification notify = notifyFactory.createResult(getId(), result instanceof Result.Success);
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
