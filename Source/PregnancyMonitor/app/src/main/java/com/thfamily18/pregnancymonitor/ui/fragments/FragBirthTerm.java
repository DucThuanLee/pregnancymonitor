package com.thfamily18.pregnancymonitor.ui.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.db.entities.BirthTerm;
import com.thfamily18.pregnancymonitor.data.model.BirthTermExtraInformation;
import com.thfamily18.pregnancymonitor.data.model.TimeStatus;
import com.thfamily18.pregnancymonitor.databinding.FragBirthTermBinding;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogBase;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogDatePicker;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import com.thfamily18.pregnancymonitor.utilities.Utils;
import com.thfamily18.pregnancymonitor.viewmodels.BirthTermViewModel;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;

public class FragBirthTerm extends FragBase {
    private FragBirthTermBinding mBinding;
    private BirthTermViewModel mBirthTermViewModel;
    private int mIdSelectedPregnancy;
    private BirthTerm mBirthTerm;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        mBinding = FragBirthTermBinding.inflate(inflater, container, false);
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
        mBirthTermViewModel = ViewModelProviders.of(this).get(BirthTermViewModel.class);
        mBirthTermViewModel.getBirthTerm(mIdSelectedPregnancy).observe(this, new Observer<BirthTerm>() {
            @Override
            public void onChanged(BirthTerm birthTerm) {
                Logger.d("onChanged(BirthTerm birthTerm)");
                mBirthTerm = birthTerm;
                mBinding.setBirthTerm(mBirthTerm);
                if (mBirthTerm != null) {
                    BirthTermExtraInformation information = Utils.getBirthTermExtraInformation(mActivity, mBirthTerm);
                    mBirthTermViewModel.getBirthTermExtraInformationLiveData().setValue(information);
                }
            }
        });
        mBirthTermViewModel.getBirthTermExtraInformationLiveData().observe(this, new Observer<BirthTermExtraInformation>() {
            @Override
            public void onChanged(BirthTermExtraInformation birthTermExtraInformation) {
                Logger.d("BirthTermExtraInformation birthTermExtraInformation");
                mBinding.setBirthTermExrtraInfo(birthTermExtraInformation);
            }
        });
        mBinding.setIsShowCalculateBirthTerm(mBirthTermViewModel.getIsShowCalculateBirthTerm());
        mBinding.setIsShowInformation(mBirthTermViewModel.getIsShowInformation());

        //loadInterstitialAds();
        loadBannerAds(mBinding.includeBanner.addViewBanner);
    }

    @Override
    public void onClick(View v) {
        Logger.d("");
        switch (v.getId()) {
            case R.id.tvCalculateBirthTerm:
                if (mBirthTermViewModel.getIsShowCalculateBirthTerm().get()) {
                    mBirthTermViewModel.getIsShowCalculateBirthTerm().set(false);
                } else {
                    mBirthTermViewModel.getIsShowCalculateBirthTerm().set(true);
                }
                break;
            case R.id.ivDate:
                Bundle bundle = null;
                if (mBirthTerm != null) {
                    bundle = new Bundle();
                    bundle.putString(FragDialogDatePicker.KEY_DATE, mBirthTerm.getBirthTerm());
                }
                mActivity.showDateDialog(new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        Logger.d("year=" + year + ", month=" + month + ", dayOfMonth=" + dayOfMonth);
                        TimeStatus status = Utils.getTimeStatus(year, month, dayOfMonth);
                        Logger.d("status=" + status.name());
                        if (status == TimeStatus.PAST) {
                            mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                                @Override
                                public void onClick(int id, Object data) {
                                    mActivity.dismissDialog();
                                }
                            }, R.string.dialog_title_error_common, R.string.dialog_msg_error_input_birth_term);
                            return;
                        }
                        // format DD.MM.YYYY
                        String birthTerm = Utils.checkToNumber0AtBeginning(dayOfMonth) + getResources().getString(R.string.txt_dot) + Utils.checkToNumber0AtBeginning(month + 1) +
                                getResources().getString(R.string.txt_dot) + year;
                        String lastPeriodFromBirthTerm = Utils.calculateLastPeriodFromBirthTerm(mActivity, year, month + 1, dayOfMonth);
                        // check last period to judge birth term is valid or not
                        if (lastPeriodFromBirthTerm != null) {
                            String[] splits = lastPeriodFromBirthTerm.split(Constants.REGEX_DOT);
                            if (splits.length == 3) {
                                int dayOfMonthL = Integer.valueOf(splits[0]);
                                int monthL = Integer.valueOf(splits[1]);
                                int yearL = Integer.valueOf(splits[2]);
                                TimeStatus statusL = Utils.getTimeStatus(yearL, monthL, dayOfMonthL);
                                if (statusL == TimeStatus.FUTURE) {
                                    mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                                        @Override
                                        public void onClick(int id, Object data) {
                                            mActivity.dismissDialog();
                                        }
                                    }, R.string.dialog_title_error_common, R.string.dialog_msg_error_input_birth_term_far_in_the_future);
                                    return;
                                }
                            }
                        }
                        if (mBirthTerm == null) {
                            Logger.d("insert birth term");
                            mBirthTerm = new BirthTerm(String.valueOf(System.currentTimeMillis()), birthTerm, null, mIdSelectedPregnancy);
                            if (lastPeriodFromBirthTerm != null) {
                                mBirthTerm.setLastPeriod(lastPeriodFromBirthTerm);
                            }
                            mBirthTermViewModel.insertBirthTerm(mBirthTerm);
                            // update birth term extra information
                            BirthTermExtraInformation information = Utils.getBirthTermExtraInformation(mActivity, mBirthTerm);
                            mBirthTermViewModel.getBirthTermExtraInformationLiveData().setValue(information);
                        } else {
                            if (!birthTerm.equals(mBirthTerm.getBirthTerm())) {
                                Logger.d("update birth term");
                                mBirthTerm.setBirthTerm(birthTerm);
                                if (lastPeriodFromBirthTerm != null) {
                                    mBirthTerm.setLastPeriod(lastPeriodFromBirthTerm);
                                }
                                mBirthTermViewModel.updateBirthTerm(mBirthTerm);
                                // update birth term extra information
                                BirthTermExtraInformation information = Utils.getBirthTermExtraInformation(mActivity, mBirthTerm);
                                mBirthTermViewModel.getBirthTermExtraInformationLiveData().setValue(information);
                            } else {
                                Logger.d("birthTerm input is same");
                            }
                        }
                    }
                }, R.string.dialog_msg_date, bundle);
                break;

            case R.id.ivLastPeriodDate:
                Bundle bundle2 = null;
                if (mBirthTerm != null && mBirthTerm.getLastPeriod() != null) {
                    bundle2 = new Bundle();
                    bundle2.putString(FragDialogDatePicker.KEY_DATE, mBirthTerm.getLastPeriod());
                }
                mActivity.showDateDialog(new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        Logger.d("last period input year=" + year + ", month=" + month + ", dayOfMonth=" + dayOfMonth);
                        TimeStatus status = Utils.getTimeStatus(year, month, dayOfMonth);
                        Logger.d("status=" + status.name());
                        if (status == TimeStatus.FUTURE) {
                            mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                                @Override
                                public void onClick(int id, Object data) {
                                    mActivity.dismissDialog();
                                }
                            }, R.string.dialog_title_error_common, R.string.dialog_msg_error_input_last_period);
                            return;
                        }
                        // format DD.MM.YYYY
                        String lastPeriod = Utils.checkToNumber0AtBeginning(dayOfMonth) + getResources().getString(R.string.txt_dot) + Utils.checkToNumber0AtBeginning(month + 1) +
                                getResources().getString(R.string.txt_dot) + year;
                        // calculate birth term
                        String birthTerm = Utils.calculateBirthTermFromLastPeriod(mActivity, year, month + 1, dayOfMonth);
                        // check birth term to judge last period is valid or not
                        if (birthTerm != null) {
                            String[] splits = birthTerm.split(Constants.REGEX_DOT);
                            if (splits.length == 3) {
                                int dayOfMonthB = Integer.valueOf(splits[0]);
                                int monthB = Integer.valueOf(splits[1]);
                                int yearB = Integer.valueOf(splits[2]);
                                TimeStatus statusL = Utils.getTimeStatus(yearB, monthB, dayOfMonthB);
                                if (statusL == TimeStatus.PAST) {
                                    mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                                        @Override
                                        public void onClick(int id, Object data) {
                                            mActivity.dismissDialog();
                                        }
                                    }, R.string.dialog_title_error_common, R.string.dialog_msg_error_input_last_period_far_in_the_past);
                                    return;
                                }
                            }
                        }
                        if (birthTerm == null) {
                            Logger.d("birthTerm == null");
                            return;
                        }
                        if (mBirthTerm == null) {
                            mBirthTerm = new BirthTerm(String.valueOf(System.currentTimeMillis()), birthTerm, lastPeriod, mIdSelectedPregnancy);
                            mBirthTermViewModel.insertBirthTerm(mBirthTerm);
                        } else {
                            if (!lastPeriod.equals(mBirthTerm.getLastPeriod()) || !birthTerm.equals(mBirthTerm.getBirthTerm())) {
                                mBirthTerm.setBirthTerm(birthTerm);
                                mBirthTerm.setLastPeriod(lastPeriod);
                                mBirthTermViewModel.updateBirthTerm(mBirthTerm);
                            } else {
                                Logger.d("birth term and last period are same with origin");
                            }
                        }

                    }
                }, R.string.dialog_msg_date, bundle2);
                break;
            case R.id.tvInformation:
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
                if (mBirthTermViewModel.getIsShowInformation().get()) {
                    mBirthTermViewModel.getIsShowInformation().set(false);
                } else {
                    mBirthTermViewModel.getIsShowInformation().set(true);
                }
                break;
            default:
                break;
        }
    }

    @Override
    public int getFragId() {
        return R.id.fragBirthTerm;
    }
}
