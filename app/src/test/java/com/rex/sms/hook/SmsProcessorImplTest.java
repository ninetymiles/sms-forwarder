package com.rex.sms.hook;

import static org.junit.Assert.assertEquals;

import com.google.gson.Gson;

import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import mockwebserver3.RecordedRequest;

public class SmsProcessorImplTest {

    private static final Logger logger = LoggerFactory.getLogger(SmsProcessorImplTest.class);

    private final Gson gson = new Gson();

    @Test
    public void testProcess() throws Exception {
        // Setup mock webserver
        MockWebServer server = new MockWebServer();
        server.start();
        logger.trace("hostname=<{}> port=<{}>", server.getHostName(), server.getPort());

        SmsProcessorImpl.MsgResponse resp = new SmsProcessorImpl.MsgResponse();
        resp.errcode = 0;
        resp.errmsg  = "ok";
        server.enqueue(new MockResponse.Builder()
                .body(gson.toJson(resp))
                .build());

        SmsProcessor.Result result = new SmsProcessorImpl(server.url("/").toString())
                .process("sender", "message");
        assertEquals(0, result.code);
        assertEquals("ok", result.message);

        RecordedRequest request = server.takeRequest();
        SmsProcessorImpl.MsgRequset req = gson.fromJson(request.getBody().utf8(), SmsProcessorImpl.MsgRequset.class);
        assertEquals("text", req.msgtype);
        assertEquals("message", req.text.content);

        server.close();
    }
}
