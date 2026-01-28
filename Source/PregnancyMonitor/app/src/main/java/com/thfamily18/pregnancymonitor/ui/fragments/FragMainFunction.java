package com.thfamily18.pregnancymonitor.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.db.entities.BirthTerm;
import com.thfamily18.pregnancymonitor.databinding.FragMainFunctionBinding;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogBase;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import com.thfamily18.pregnancymonitor.viewmodels.MainViewModel;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;
import androidx.navigation.Navigation;

public class FragMainFunction extends FragBase {
    private FragMainFunctionBinding mBinding;
    private int mIdSelectedPregnancy;
    private MainViewModel mMainViewModel;
    private BirthTerm mBirthTerm;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        mBinding = FragMainFunctionBinding.inflate(inflater, container, false);
        if (getArguments() != null) {
            mIdSelectedPregnancy = FragMainFunctionArgs.fromBundle(getArguments()).getIdSelectedPregnancy();
            Logger.d("mIdSelectedPregnancy=" + mIdSelectedPregnancy);
        }
        initView();
        return mBinding.getRoot();
    }

    @Override
    protected void initView() {
        mBinding.setOnClickListener(this);
        mMainViewModel = ViewModelProviders.of(this).get(MainViewModel.class);
        if (mBirthTerm == null) {
            mMainViewModel.getBirthTerm(mIdSelectedPregnancy).observe(this, new Observer<BirthTerm>() {
                @Override
                public void onChanged(BirthTerm birthTerm) {
                    mBirthTerm = birthTerm;
                }
            });
        }

        // load admob
        loadBannerAds(mBinding.includeBanner.addViewBanner);
    }

    @Override
    public void onClick(View v) {
        Logger.d("");
        switch (v.getId()) {
            case R.id.btnGynecologist:
                FragMainFunctionDirections.ActionFragMainFunctionToFragGynecologistInfo action1 = FragMainFunctionDirections.actionFragMainFunctionToFragGynecologistInfo(mIdSelectedPregnancy);
                Navigation.findNavController(v).navigate(action1);
                break;
            case R.id.btnBirthTerm:
                Navigation.findNavController(v).navigate(FragMainFunctionDirections.actionFragMainFunctionToFragBirthTerm(mIdSelectedPregnancy));
                break;
            case R.id.btnDevelopment:
                if (mBirthTerm == null) {
                    Logger.d("mBirthTerm == null");
                    mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                        @Override
                        public void onClick(int id, Object data) {
                            mActivity.dismissDialog();
                        }
                    }, R.string.dialog_title_error_common, R.string.dialog_msg_error_no_birth_term);
                    return;
                }
                Navigation.findNavController(v).navigate(FragMainFunctionDirections.actionFragMainFunctionToFragDevelopment(mIdSelectedPregnancy));
                break;
            case R.id.btnPregnancyCourse:
                Navigation.findNavController(v).navigate(FragMainFunctionDirections.actionFragMainFunctionToFragPregnancyCourse());
                break;
            case R.id.btnAppointment:
                Navigation.findNavController(v).navigate(FragMainFunctionDirections.actionFragMainFunctionToFragAppointment(mIdSelectedPregnancy));
                break;
            case R.id.btnBirth:
                Navigation.findNavController(v).navigate(FragMainFunctionDirections.actionFragMainFunctionToFragBirth(mIdSelectedPregnancy));
                break;
            default:
                break;
        }
    }

    @Override
    public int getFragId() {
        return R.id.fragMainFunction;
    }
}
