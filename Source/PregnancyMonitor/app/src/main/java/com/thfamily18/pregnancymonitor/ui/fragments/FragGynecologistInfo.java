package com.thfamily18.pregnancymonitor.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.db.entities.Gynecologist;
import com.thfamily18.pregnancymonitor.databinding.FragGynecologistBinding;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogBase;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import com.thfamily18.pregnancymonitor.viewmodels.GynecologistViewModel;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;

public class FragGynecologistInfo extends FragBase {
    private FragGynecologistBinding mBinding;
    private GynecologistViewModel mGynecologistViewModel;
    private int mIdSelectedPregnancy;
    private Gynecologist mGynecologist = null;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        mBinding = FragGynecologistBinding.inflate(inflater, container, false);
        if (getArguments() != null) {
            mIdSelectedPregnancy = FragGynecologistInfoArgs.fromBundle(getArguments()).getIdSelectedPregnancy();
            Logger.d("mIdSelectedPregnancy=" + mIdSelectedPregnancy);
        }
        initView();
        return mBinding.getRoot();
    }

    @Override
    protected void initView() {
        mBinding.setOnClickListener(this);
        mGynecologistViewModel = ViewModelProviders.of(FragGynecologistInfo.this).get(GynecologistViewModel.class);
        mGynecologistViewModel.getGynecologist(mIdSelectedPregnancy).observe(this, new Observer<Gynecologist>() {
            @Override
            public void onChanged(Gynecologist gynecologistEntity) {
                if (gynecologistEntity != null) {
                    mGynecologist = gynecologistEntity;
                    Logger.d("mGynecologist=" + mGynecologist.toString());
                    mBinding.setGynecologist(mGynecologist);
                }
            }
        });
        mBinding.edtName.requestFocus();

        // load ads
        loadBannerAds(mBinding.includeBanner.addViewBanner);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnSave) {
            String name = mBinding.edtName.getText().toString();
            String address = mBinding.edtAddress.getText().toString();
            if (name.isEmpty() || address.isEmpty()) {
                // show error dialog
                Logger.d("name.isEmpty() || address.isEmpty()");
                mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                    @Override
                    public void onClick(int id, Object data) {
                        mActivity.dismissDialog();
                    }
                }, R.string.dialog_title_error_common, R.string.dialog_msg_error_saving_gynecologist_info);
                return;
            }
            // save database
            if (mGynecologist != null ) {
                // update
                if (!name.equals(mGynecologist.getName()) || !address.equals(mGynecologist.getAddress())) {
                    // update
                    mGynecologist.setName(name);
                    mGynecologist.setAddress(address);
                    mGynecologistViewModel.updateGynecologist(mGynecologist);
                }
            } else {
                // insert
                Gynecologist gynecologist = new Gynecologist(String.valueOf(System.currentTimeMillis()), name, address, mIdSelectedPregnancy);
                mGynecologistViewModel.insertGynecologist(gynecologist);
            }
        }
    }

    @Override
    public int getFragId() {
        return R.id.fragGynecologistInfo;
    }
}
