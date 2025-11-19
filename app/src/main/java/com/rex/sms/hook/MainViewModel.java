package com.rex.sms.hook;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//import dagger.hilt.android.lifecycle.HiltViewModel;

//@HiltViewModel
public class MainViewModel extends AndroidViewModel {

    private static final Logger logger = LoggerFactory.getLogger(MainViewModel.class);

    public MainViewModel(@NonNull Application application) {
        super(application);
        logger.trace("0x{}", Integer.toHexString(hashCode()));
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        logger.trace("0x{}", Integer.toHexString(hashCode()));
    }
}