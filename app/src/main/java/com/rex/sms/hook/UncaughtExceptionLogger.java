package com.rex.sms.hook;

import androidx.annotation.NonNull;

import org.slf4j.LoggerFactory;

/**
 */
public class UncaughtExceptionLogger extends UncaughtExceptionHandlerWrapper {

    public UncaughtExceptionLogger() {
        super(null);
    }

    public UncaughtExceptionLogger(Thread.UncaughtExceptionHandler target) {
        super(target);
    }

    @Override
    public void uncaughtException(@NonNull Thread t, @NonNull Throwable tr) {
        LoggerFactory.getLogger(UncaughtExceptionLogger.class)
                .warn("dump\n", tr);
        super.uncaughtException(t, tr);
    }
}
