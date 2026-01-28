package com.thfamily18.pregnancymonitor.viewmodels;

import android.app.Application;

import com.thfamily18.pregnancymonitor.data.db.entities.Pregnancy;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.databinding.ObservableBoolean;
import androidx.lifecycle.LiveData;

public class PregnancySelectionViewModel extends BaseViewModel {

    private ObservableBoolean mIsShowBtnOptions;
    public PregnancySelectionViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Logger.d("");
    }

    public void insertPregnancy(Pregnancy pregnancy) {
        mAppRepository.insertPregnancy(pregnancy);
    }

    public void deletePregnancy(Pregnancy pregnancy) {
        mAppRepository.deletePregnancy(pregnancy);
    }

    public void updatePregnancy(Pregnancy pregnancy) {
        mAppRepository.updatePregnancy(pregnancy);
    }

    public LiveData<List<Pregnancy>> getAllPregnancies() {
        return mAppRepository.getAllPregnancies();
    }

    public ObservableBoolean getIsShowBtnOptions() {
        if (mIsShowBtnOptions == null) {
            mIsShowBtnOptions = new ObservableBoolean(false);
        }
        return mIsShowBtnOptions;
    }

}
