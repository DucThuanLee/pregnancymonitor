package com.thfamily18.pregnancymonitor.ui.fragments;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.TimePicker;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.controler.alarm.AppointmentAlarmManager;
import com.thfamily18.pregnancymonitor.data.db.entities.Appointment;
import com.thfamily18.pregnancymonitor.data.model.TimeStatus;
import com.thfamily18.pregnancymonitor.databinding.FragAppointmentBinding;
import com.thfamily18.pregnancymonitor.ui.adapters.AppointmentAdapter;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogBase;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogDatePicker;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogTimePicker;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import com.thfamily18.pregnancymonitor.utilities.Utils;
import com.thfamily18.pregnancymonitor.viewmodels.AppointmentViewModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;

public class FragAppointment extends FragBase {
    private FragAppointmentBinding mBinding;
    private AppointmentViewModel mViewModel;
    private AppointmentAdapter mAdapter;
    private List<Appointment> mAppointments;
    private int mIdSelectedPregnancy;
    private AppointmentAlarmManager mAppointmentAlarmManager;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        mBinding = FragAppointmentBinding.inflate(inflater, container, false);
        if (getArguments() != null) {
            mIdSelectedPregnancy = FragAppointmentArgs.fromBundle(getArguments()).getIdSelectedPregnancy();
            Logger.d("mIdSelectedPregnancy=" + mIdSelectedPregnancy);
        } else {
            Logger.d("getArguments() == null");
        }
        initView();
        return mBinding.getRoot();
    }

    @Override
    protected void initView() {
        mAppointmentAlarmManager = new AppointmentAlarmManager(mActivity.getApplicationContext());

        mAdapter = new AppointmentAdapter(mOnItemClickListener);
        mBinding.setOnClickListener(this);
        mBinding.rvAppointment.setAdapter(mAdapter);
        mViewModel = ViewModelProviders.of(this).get(AppointmentViewModel.class);
        mViewModel.getAppointments(mIdSelectedPregnancy).observe(this, new Observer<List<Appointment>>() {
            @Override
            public void onChanged(List<Appointment> appointments) {
                Logger.d("appointments.size=" + appointments.size());
                if (mAppointments == null) {
                    mAppointments = appointments;
                    // sorting appointment
                    Collections.sort(mAppointments, new SortAppointments());
                    mAdapter.updateList(mAppointments);
                }
            }
        });

        loadBannerAds(mBinding.includeBanner.addViewBanner);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btnAddAppointment:
                addNewAppointment();
                break;
            default:
                // do nothing
                break;
        }
    }

    private AppointmentAdapter.OnItemClickListener mOnItemClickListener = new AppointmentAdapter.OnItemClickListener() {
        @Override
        public void onDateClick(View v, final Appointment appointment) {
            Logger.d("");
            // show date dialog to edit
            Bundle bundle = new Bundle();
            bundle.putString(FragDialogDatePicker.KEY_DATE, appointment.getDate());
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
                        }, R.string.dialog_title_error_common, R.string.dialog_msg_error_input_appointment_date_in_the_past);
                        return;
                    }
                    String date = Utils.checkToNumber0AtBeginning(dayOfMonth) + getResources().getString(R.string.txt_dot) + Utils.checkToNumber0AtBeginning(month + 1) +
                            getResources().getString(R.string.txt_dot) + year;
                    if (!date.equals(appointment.getDate())) {
                        Logger.d("update Date");
                        appointment.setDate(date);
                        mViewModel.updateAppointment(appointment);
                        mAdapter.updateAppointment(appointment);
                        // update alarm
                        mAppointmentAlarmManager.updateAppointmentAlarm(appointment);
                    }
                }
            }, R.string.dialog_msg_date, bundle);
        }

        @Override
        public void onTimeClick(View v, final Appointment appointment) {
            Logger.d("");
            // show time dialog to edit
            Bundle bundle = new Bundle();
            bundle.putString(FragDialogTimePicker.KEY_TIME, appointment.getTime());
            mActivity.showTimeDialog(new TimePickerDialog.OnTimeSetListener() {
                @Override
                public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                    Logger.d("hourOfDay=" + hourOfDay + ", minute=" + minute);
                    String time = Utils.checkToNumber0AtBeginning(hourOfDay) + getResources().getString(R.string.txt_dash) + Utils.checkToNumber0AtBeginning(minute);
                    if (!time.equals(appointment.getTime())) {
                        Logger.d("update Time");
                        appointment.setTime(time);
                        mViewModel.updateAppointment(appointment);
                        mAdapter.updateAppointment(appointment);
                        // update alarm
                        mAppointmentAlarmManager.updateAppointmentAlarm(appointment);
                    }
                }
            }, R.string.dialog_msg_time, bundle);
        }

        @Override
        public boolean onLongClick(View v, final Appointment appointment) {
            Logger.d("");
            // show delete dialog
            mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                @Override
                public void onClick(int id, Object data) {
                    switch (id) {
                        case DialogInterface.BUTTON_POSITIVE:
                            // delete
                            mViewModel.deleteAppointment(appointment);
                            mAdapter.deleteAppointment(appointment.getPositionInList());
                            // cancel this alarm
                            mAppointmentAlarmManager.cancelAppointmentAlarm(appointment);
                            break;
                        case DialogInterface.BUTTON_NEGATIVE:
                            mActivity.dismissDialog();
                            break;
                        default:
                            break;
                    }
                }
            }, R.string.dialog_title_delete_commen, R.string.dialog_msg_delete_appointment);
            return true;
        }
    };

    private void addNewAppointment() {
        Logger.d("");
        final Appointment newAppointment = new Appointment();
        newAppointment.setId(String.valueOf(System.currentTimeMillis()));
        newAppointment.setIdPregnancy(mIdSelectedPregnancy);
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
                    }, R.string.dialog_title_error_common, R.string.dialog_msg_error_input_appointment_date_in_the_past);
                    return;
                }
                newAppointment.setDate(Utils.checkToNumber0AtBeginning(dayOfMonth) + getResources().getString(R.string.txt_dot) + Utils.checkToNumber0AtBeginning(month + 1) +
                        getResources().getString(R.string.txt_dot) + year);
                // show time dialog
                mActivity.showTimeDialog(new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        Logger.d("hourOfDay=" + hourOfDay + ", minute=" + minute);
                        // check time is valid or not: 4 <= hour <= 22
                        if (hourOfDay < 4 || hourOfDay > 22) {
                            mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                                @Override
                                public void onClick(int id, Object data) {
                                    mActivity.dismissDialog();
                                }
                            }, R.string.dialog_title_error_common, R.string.dialog_msg_error_input_appointment_date_invalid);
                            return;
                        }
                        newAppointment.setTime(Utils.checkToNumber0AtBeginning(hourOfDay) + getResources().getString(R.string.txt_dash) + Utils.checkToNumber0AtBeginning(minute));
                        //Logger.d("newAppointment1=" + newAppointment.toString());
                        final LiveData<Appointment> appointmentLiveData = mViewModel.getAppointment(mIdSelectedPregnancy, newAppointment.getDate(), newAppointment.getTime());
                        appointmentLiveData.observe(FragAppointment.this, new Observer<Appointment>() {
                            @Override
                            public void onChanged(Appointment appointment) {
                                appointmentLiveData.removeObserver(this);
                                if (appointment != null) {
                                    //Logger.d("newAppointment2=" + newAppointment.toString());
                                    //Logger.d("appointment2=" + appointment.toString());
                                    // show error dialog
                                    Logger.d("This Appointment already saved");
                                    mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                                        @Override
                                        public void onClick(int id, Object data) {
                                            mActivity.dismissDialog();
                                        }
                                    }, R.string.dialog_title_error_common, R.string.dialog_msg_error_input_appointment_duplicate);
                                } else {
                                    //Logger.d("newAppointment3=" + newAppointment.toString());
                                    Logger.d("Save new appointment");
                                    // save to appointment to db
                                    mViewModel.insertAppointment(newAppointment);
                                    mAdapter.insertAppointment(newAppointment);
                                    // set alarm
                                    mAppointmentAlarmManager.setAppointmentAlarm(newAppointment);
                                }
                            }
                        });
                    }
                }, R.string.dialog_msg_time);
            }
        }, R.string.dialog_msg_date);
    }

    private static class SortAppointments implements Comparator<Appointment> {

        @Override
        public int compare(Appointment o1, Appointment o2) {
            String dateTime1 = o1.getDate() + " " + o1.getTime();
            String dateTime2 = o2.getDate() + " " + o2.getTime();
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
            try {
                long time1 = sdf.parse(dateTime1).getTime();
                long time2 = sdf.parse(dateTime2).getTime();
                long rtn = time1 - time2;
                //Logger.d("dateTime1=" + dateTime1 + ", time1=" + time1 + ", dateTime2=" + dateTime2 + ", time2=" + time2 + ", rtn=" + rtn + ", int rtn=" + ((int) rtn));
                if (rtn == 0) {
                    return 0;
                } else if (rtn > 0) {
                    return 1;
                } else {
                    return -1;
                }
            } catch (ParseException e) {
                e.printStackTrace();
                Logger.d("ParseException=" + e.getMessage());
            }
            return dateTime1.compareTo(dateTime2);
        }
    }

    @Override
    public int getFragId() {
        return R.id.fragAppointment;
    }
}
