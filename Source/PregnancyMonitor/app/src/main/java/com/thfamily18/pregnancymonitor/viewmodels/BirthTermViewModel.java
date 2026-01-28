package com.thfamily18.pregnancymonitor.viewmodels;

import android.app.Application;

import com.thfamily18.pregnancymonitor.data.db.entities.BirthTerm;
import com.thfamily18.pregnancymonitor.data.model.BirthTermExtraInformation;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import androidx.annotation.NonNull;
import androidx.databinding.ObservableBoolean;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class BirthTermViewModel extends BaseViewModel {
    private ObservableBoolean mIsShowCalculateBirthTerm;
    private ObservableBoolean mIsShowInformation;
    private MutableLiveData<BirthTermExtraInformation> mBirthTermInformationLiveData;

    public BirthTermViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Logger.d("");
    }

    public ObservableBoolean getIsShowCalculateBirthTerm() {
        if (mIsShowCalculateBirthTerm == null) {
            mIsShowCalculateBirthTerm = new ObservableBoolean(false);
        }
        return mIsShowCalculateBirthTerm;
    }

    public ObservableBoolean getIsShowInformation() {
        if (mIsShowInformation == null) {
            mIsShowInformation = new ObservableBoolean(false);
        }
        return mIsShowInformation;
    }

    public MutableLiveData<BirthTermExtraInformation> getBirthTermExtraInformationLiveData() {
        if (mBirthTermInformationLiveData == null) {
            mBirthTermInformationLiveData = new MutableLiveData<>();
        }
        return mBirthTermInformationLiveData;
    }

    public LiveData<BirthTerm> getBirthTerm(int idPregnancy) {
        return mAppRepository.getBirthTerm(idPregnancy);
    }

    public void insertBirthTerm(BirthTerm birthTerm) {
        mAppRepository.insertBirthTerm(birthTerm);
    }

    public void updateBirthTerm(BirthTerm birthTerm) {
        mAppRepository.updateBirthTerm(birthTerm);
    }

}
