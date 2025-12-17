package com.rex.sms.hook;

import androidx.annotation.NonNull;

/**
 */
public class UncaughtExceptionHandlerWrapper implements Thread.UncaughtExceptionHandler {

    private final Thread.UncaughtExceptionHandler mTarget;

    public UncaughtExceptionHandlerWrapper(Thread.UncaughtExceptionHandler target) {
        mTarget = target;
    }

    @Override
    public void uncaughtException(@NonNull Thread t, @NonNull Throwable tr) {
        if (mTarget != null) {
            mTarget.uncaughtException(t, tr);
        }
    }
}
