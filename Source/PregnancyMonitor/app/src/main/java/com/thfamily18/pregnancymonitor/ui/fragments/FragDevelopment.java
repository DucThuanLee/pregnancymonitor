package com.thfamily18.pregnancymonitor.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.db.entities.BirthTerm;
import com.thfamily18.pregnancymonitor.data.db.entities.Development;
import com.thfamily18.pregnancymonitor.data.model.BirthTermExtraInformation;
import com.thfamily18.pregnancymonitor.databinding.FragDevelopmentBinding;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import com.thfamily18.pregnancymonitor.utilities.Utils;
import com.thfamily18.pregnancymonitor.viewmodels.DevelopmentViewModel;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;

public class FragDevelopment extends FragBase {
    private FragDevelopmentBinding mBinding;
    private DevelopmentViewModel mViewModel;
    private int mIdSelectedPregnancy;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        mBinding = FragDevelopmentBinding.inflate(inflater, container, false);
        if (getArguments() != null) {
            mIdSelectedPregnancy = FragGynecologistInfoArgs.fromBundle(getArguments()).getIdSelectedPregnancy();
            Logger.d("mIdSelectedPregnancy=" + mIdSelectedPregnancy);
        } else {
            Logger.d("getArguments() == null");
        }
        initView();
        return mBinding.getRoot();
    }

    @Override
    protected void initView() {
        mViewModel = ViewModelProviders.of(this).get(DevelopmentViewModel.class);
        mViewModel.getBirthTerm(mIdSelectedPregnancy).observe(this, new Observer<BirthTerm>() {
            @Override
            public void onChanged(BirthTerm birthTerm) {
                if (birthTerm != null) {
                    BirthTermExtraInformation information = Utils.getBirthTermExtraInformation(mActivity, birthTerm);
                    if (information != null) {
                        mBinding.setInformation(information);
                        // observer Development
                        mViewModel.getDevelopmentByWeek(information.getWeekOfPregnancy()).observe(FragDevelopment.this, new Observer<Development>() {
                            @Override
                            public void onChanged(Development development) {
                                if (development != null) {
                                    mBinding.setDevelopment(development);
                                }
                            }
                        });
                    }
                }
            }
        });

        //loadInterstitialAds();
        loadBannerAds(mBinding.includeBanner.addViewBanner);
    }

    @Override
    public void onClick(View v) {

    }

    @Override
    public int getFragId() {
        return R.id.fragDevelopment;
    }
}

