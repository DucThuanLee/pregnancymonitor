package com.thfamily18.pregnancymonitor.viewmodels;

import android.app.Application;

import com.thfamily18.pregnancymonitor.data.db.entities.BirthTerm;
import com.thfamily18.pregnancymonitor.data.db.entities.Development;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

public class DevelopmentViewModel extends BaseViewModel {
    public DevelopmentViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<BirthTerm> getBirthTerm(int idPregnancy) {
        return mAppRepository.getBirthTerm(idPregnancy);
    }

    public LiveData<Development> getDevelopmentByWeek(int week) {
        return mAppRepository.getDevelopmentByWeek(week);
    }
}
