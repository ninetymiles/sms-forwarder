package com.rex.sms.hook;

public interface SmsProcessor {

    Result process(String sender, String message);

    interface Factory {
        SmsProcessor create();
    }

    class Result {
        int code;
        String message;
    }
}
