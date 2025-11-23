package com.rex.sms.hook;

import androidx.annotation.NonNull;

import com.google.gson.Gson;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SmsProcessorImpl implements SmsProcessor {

    private static final Logger logger = LoggerFactory.getLogger(SmsProcessorImpl.class);

    private static final long connectTimeoutMillis = 15000;
    private static final long readTimeoutMillis = 15000;

    private final String url;
    private final OkHttpClient client;
    private final Gson gson = new Gson();

    public SmsProcessorImpl(String url) {
        logger.trace("url=<{}>", url);
        this.url = url;
        this.client = new OkHttpClient.Builder()
                .connectTimeout(connectTimeoutMillis, TimeUnit.MILLISECONDS)
                .readTimeout(readTimeoutMillis, TimeUnit.MILLISECONDS)
                .build();
    }

    @NonNull
    @Override
    public Result process(String sender, String message) {
        logger.trace("sender=<{}> message=<{}>", sender, message);
        Result result = new Result();

        MsgRequset body = new MsgRequset();
        body.msgtype = "text";
        body.text = new MsgRequset.Text();
        body.text.content = message;
        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(gson.toJson(body), MediaType.get("application/json")))
                .build();
        logger.trace("curl=<{}>", request.toCurl(true));
        try (Response response = client.newCall(request).execute()) {
            MsgResponse resp = gson.fromJson(response.body().charStream(), MsgResponse.class);
            logger.trace("errcode=<{}> errmsg=<{}>", resp.errcode, resp.errmsg);

            result.code = resp.errcode;
            result.message = resp.errmsg;
            return result;
        } catch (IOException ex) {
            logger.warn("Failed to send request - {}", ex.toString());
        }
        return result;
    }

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
}
