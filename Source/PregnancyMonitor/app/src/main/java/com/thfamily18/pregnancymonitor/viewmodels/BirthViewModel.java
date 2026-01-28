package com.thfamily18.pregnancymonitor.viewmodels;

import android.app.Application;

import com.thfamily18.pregnancymonitor.data.db.entities.Birth;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

public class BirthViewModel extends BaseViewModel {
    public BirthViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Birth> getBirthTerm(int idPregnancy) {
        return mAppRepository.getBirth(idPregnancy);
    }

    public void insertBirth(Birth birth) {
        mAppRepository.insertBirth(birth);
    }

    public void updateBirth(Birth birth) {
        mAppRepository.updateBirth(birth);
    }
}
