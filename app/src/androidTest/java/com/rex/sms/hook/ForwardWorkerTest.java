//package com.rex.sms.hook;
//
//import static org.junit.Assert.assertEquals;
//
//import android.content.Context;
//
//import androidx.test.core.app.ApplicationProvider;
//import androidx.work.Data;
//import androidx.work.OneTimeWorkRequest;
//import androidx.work.WorkInfo;
//import androidx.work.WorkManager;
//import androidx.work.WorkRequest;
//
//import com.google.gson.Gson;
//
//import org.junit.Before;
//import org.junit.Test;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import mockwebserver3.MockResponse;
//import mockwebserver3.MockWebServer;
//import mockwebserver3.RecordedRequest;
//
//public class ForwardWorkerTest {
//
//    private static final Logger logger = LoggerFactory.getLogger(ForwardWorkerTest.class);
//
//    private final Gson gson = new Gson();
//
//    @Before
//    public void setUp() throws Exception {
//    }
//
//    @Test
//    public void testWorker() throws Exception {
//        // Setup mock webserver
//        MockWebServer server = new MockWebServer();
//        server.start();
//        logger.trace("hostname=<{}> port=<{}>", server.getHostName(), server.getPort());
//
//        Context context = ApplicationProvider.getApplicationContext();
//        WorkRequest work = new OneTimeWorkRequest.Builder(SmsReceiver.ForwardWorker.class)
//                .setInputData(new Data.Builder()
//                        .putString(SmsReceiver.ForwardWorker.WEBHOOK, server.url("/").toString())
//                        .putString(SmsReceiver.ForwardWorker.SENDER,  "sender")
//                        .putString(SmsReceiver.ForwardWorker.MESSAGE, "message")
//                        .build())
//                .build();
//        WorkManager manager = WorkManager.getInstance(context);
//        manager.enqueue(work)
//                .getResult()
//                .get();
//
//        WorkInfo info = manager.getWorkInfoById(work.getId()).get();
//        assertEquals(WorkInfo.State.SUCCEEDED, info.getState());
//        assertEquals(42, info.getOutputData().getInt("result", -1));
//
//        SmsProcessorImpl.MsgResponse resp = new SmsProcessorImpl.MsgResponse();
//        resp.errcode = 0;
//        resp.errmsg  = "ok";
//        server.enqueue(new MockResponse.Builder()
//                .body(gson.toJson(resp))
//                .build());
//
//        RecordedRequest request = server.takeRequest();
//        SmsProcessorImpl.MsgRequset req = gson.fromJson(request.getBody().utf8(), SmsProcessorImpl.MsgRequset.class);
//        assertEquals("text", req.msgtype);
//        assertEquals("message", req.text.content);
//
//        server.close();
//    }
//}
