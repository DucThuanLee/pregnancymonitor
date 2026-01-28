package com.thfamily18.pregnancymonitor.viewmodels;

import android.app.Application;

import com.thfamily18.pregnancymonitor.ApplicationBase;
import com.thfamily18.pregnancymonitor.data.repositories.AppRepository;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

public class BaseViewModel extends AndroidViewModel {
    protected AppRepository mAppRepository;
    public BaseViewModel(@NonNull Application application) {
        super(application);
        mAppRepository = ((ApplicationBase) application).getRepository();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Logger.d("");
    }
}
