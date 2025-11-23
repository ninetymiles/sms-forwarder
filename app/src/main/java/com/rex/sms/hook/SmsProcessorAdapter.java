package com.rex.sms.hook;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SmsProcessorAdapter implements SmsProcessor {

    private static final Logger logger = LoggerFactory.getLogger(SmsProcessorAdapter.class);

    @Override
    public Result process(String sender, String message) {
        logger.trace("sender=<{}> message=<{}>", sender, message);
        Result result = new Result();
        return result;
    }
}
