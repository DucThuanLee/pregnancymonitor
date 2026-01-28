package com.thfamily18.pregnancymonitor.viewmodels;

import android.app.Application;

import com.thfamily18.pregnancymonitor.data.db.entities.BirthTerm;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

public class MainViewModel extends BaseViewModel {

    public MainViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Logger.d("");
    }

    public LiveData<BirthTerm> getBirthTerm(int idPregnancy) {
        return mAppRepository.getBirthTerm(idPregnancy);
    }
}
