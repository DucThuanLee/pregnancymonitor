package com.thfamily18.pregnancymonitor.viewmodels;

import android.app.Application;

import com.thfamily18.pregnancymonitor.data.db.entities.Gynecologist;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

public class GynecologistViewModel extends BaseViewModel {
    public GynecologistViewModel(@NonNull Application application) {
        super(application);

    }

    public LiveData<Gynecologist> getGynecologist(int idPregnancy) {
        return mAppRepository.getGynecologist(idPregnancy);
    }

    public void insertGynecologist(Gynecologist gynecologistEntity) {
        mAppRepository.insertGynecologist(gynecologistEntity);
    }

    public void updateGynecologist(Gynecologist gynecologistEntity) {
        mAppRepository.updateGynecologist(gynecologistEntity);
    }
}
