package com.thfamily18.pregnancymonitor.ui.fragments;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.TimePicker;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.db.entities.Birth;
import com.thfamily18.pregnancymonitor.databinding.FragBirthBinding;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogBase;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogDatePicker;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogTimePicker;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import com.thfamily18.pregnancymonitor.utilities.Utils;
import com.thfamily18.pregnancymonitor.viewmodels.BirthViewModel;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;

public class FragBirth extends FragBase {
    private FragBirthBinding mBinding;
    private BirthViewModel mViewModel;
    private int mIdSelectedPregnancy;
    private Birth mBirth;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        mBinding = FragBirthBinding.inflate(inflater,container, false);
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
        mBinding.setOnClickListener(this);
        mViewModel = ViewModelProviders.of(this).get(BirthViewModel.class);
        mViewModel.getBirthTerm(mIdSelectedPregnancy).observe(this, new Observer<Birth>() {
            @Override
            public void onChanged(Birth birth) {
                if (birth != null) {
                    mBirth = birth;
                    mBinding.setBirth(mBirth);
                }
            }
        });
        mBinding.edtName.requestFocus();

        loadBannerAds(mBinding.includeBanner.addViewBanner);
    }

    @Override
    public int getFragId() {
        return R.id.fragBirth;
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.ivDate:
                Bundle bundle = null;
                if (mBirth != null) {
                    bundle = new Bundle();
                    bundle.putString(FragDialogDatePicker.KEY_DATE, mBirth.getDate());
                }
                mActivity.showDateDialog(new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        Logger.d("year=" + year + ", month=" + month + ", dayOfMonth=" + dayOfMonth);
                        // format DD.MM.YYYY
                        String date = Utils.checkToNumber0AtBeginning(dayOfMonth) + getResources().getString(R.string.txt_dot) + Utils.checkToNumber0AtBeginning(month + 1) +
                                getResources().getString(R.string.txt_dot) + year;
                        mBinding.tvValueDate.setText(date);
                    }
                }, R.string.dialog_msg_date, bundle);
                break;
            case R.id.ivTime:
                Bundle bundleTime = null;
                if (mBirth != null) {
                    bundleTime = new Bundle();
                    bundleTime.putString(FragDialogTimePicker.KEY_TIME, mBirth.getTime());
                }
                mActivity.showTimeDialog(new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        Logger.d("hourOfDay=" + hourOfDay + ", minute=" + minute);
                        String time = Utils.checkToNumber0AtBeginning(hourOfDay) + getResources().getString(R.string.txt_dash) + Utils.checkToNumber0AtBeginning(minute);
                        mBinding.tvValueTime.setText(time);
                    }
                }, R.string.dialog_msg_time, bundleTime);
                break;
            case R.id.btnSave:
                String name = mBinding.edtName.getText().toString();
                String date = mBinding.tvValueDate.getText().toString();
                String time = mBinding.tvValueTime.getText().toString();
                String sSize = mBinding.tvValueSize.getText().toString();
                int size = 0;
                if (!sSize.isEmpty()) {
                    size = Integer.valueOf(sSize);
                    if (size == 0) {
                        mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                            @Override
                            public void onClick(int id, Object data) {
                                mActivity.dismissDialog();
                            }
                        }, R.string.dialog_title_error_common, R.string.dialog_msg_error_input_size);
                    }
                }
                String sWeight = mBinding.tvValueWeight.getText().toString();
                int weight = 0;
                if (!sWeight.isEmpty()) {
                    weight = Integer.valueOf(sWeight);
                    if (weight == 0) {
                        mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                            @Override
                            public void onClick(int id, Object data) {
                                mActivity.dismissDialog();
                            }
                        }, R.string.dialog_title_error_common, R.string.dialog_msg_error_input_weight);
                    }
                }
                if (mBirth == null) {
                    Logger.d("insert Birth");
                    mBirth = new Birth(String.valueOf(System.currentTimeMillis()), name, date, time, size, weight, mIdSelectedPregnancy);
                    mViewModel.insertBirth(mBirth);
                } else {
                    boolean isUpdate = false;
                    if (!name.equals(mBirth.getName())) {
                        isUpdate = true;
                        mBirth.setName(name);
                    }
                    if (!date.equals(mBirth.getDate())) {
                        isUpdate = true;
                        mBirth.setDate(date);
                    }
                    if (!time.equals(mBirth.getTime())) {
                        isUpdate = true;
                        mBirth.setTime(time);
                    }
                    if (size != mBirth.getSize()) {
                        isUpdate = true;
                        mBirth.setSize(size);
                    }
                    if (weight != mBirth.getWeight()) {
                        isUpdate = true;
                        mBirth.setWeight(weight);
                    }
                    if (isUpdate) {
                        Logger.d("update Birth");
                        mViewModel.updateBirth(mBirth);
                    }
                }
                break;
            default:
                break;
        }
    }
}


