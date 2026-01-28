package com.thfamily18.pregnancymonitor.ui.dialogs;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.os.Build;
import android.os.Bundle;
import android.widget.TimePicker;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import java.util.Calendar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

public class FragDialogTimePicker extends FragDialogBase {
    public static final String KEY_TIME = "KEY_TIME";
    private TimePickerDialog.OnTimeSetListener mOnTimeSetListener;
    // format HH:mm
    String mTime;
    public static FragDialogTimePicker newInstance(int idMsg, Bundle... bundles) {
        FragDialogTimePicker fragDialogTimePicker = new FragDialogTimePicker();
        Bundle bundle = null;
        if (bundles != null && bundles.length > 0) {
            bundle = bundles[0];
        }
        if (bundle == null) {
            bundle = new Bundle();
        }
        bundle.putInt(KEY_MSG, idMsg);
        fragDialogTimePicker.setArguments(bundle);
        return fragDialogTimePicker;
    }
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);
        if (getArguments() != null) {
            idMsg = getArguments().getInt(KEY_MSG);
            mTime = getArguments().getString(KEY_TIME);
        }
        return buildDialog();
    }

    public void setOnTimeSetListener(TimePickerDialog.OnTimeSetListener mOnTimeSetListener) {
        this.mOnTimeSetListener = mOnTimeSetListener;
    }

    private Dialog buildDialog() {
        Calendar calendar = Calendar.getInstance();
        // format 24h
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int min = calendar.get(Calendar.MINUTE);
        if (mTime != null) {
            String[] time = mTime.split(Constants.REGEX_DASH);
            Logger.d("length time=" + time.length);
            if (time.length == 2) {
                hour = Integer.valueOf(time[0]);
                min = Integer.valueOf(time[1]);
            }
        }
        /*Logger.d("hour=" + hour + ", min=" + min);
        final TimePickerDialog timePickerDialog  = new TimePickerDialog(activity, mOnTimeSetListener, hour, min, true);
        // change text button -> call setButton() -> make OnDateSetListener not working
        timePickerDialog.setButton(DialogInterface.BUTTON_POSITIVE, getResources().getString(R.string.btn_confirm), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Logger.d("BUTTON_POSITIVE");
            }
        });
        timePickerDialog.setButton(DialogInterface.BUTTON_NEGATIVE, getResources().getString(R.string.btn_cancel), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Logger.d("BUTTON_NEGATIVE");
            }
        });*/

        final TimePicker timePicker = new TimePicker(getActivity());
        timePicker.setIs24HourView(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            timePicker.setHour(hour);
            timePicker.setMinute(min);
        } else {
            timePicker.setCurrentHour(hour);
            timePicker.setCurrentMinute(hour);
        }
        AlertDialog.Builder build = new AlertDialog.Builder(activity);
        build.setView(timePicker);
        build.setPositiveButton(R.string.btn_confirm, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (mOnTimeSetListener != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        mOnTimeSetListener.onTimeSet(timePicker, timePicker.getHour(), timePicker.getMinute());
                    } else {
                        mOnTimeSetListener.onTimeSet(timePicker, timePicker.getCurrentHour(), timePicker.getCurrentMinute());
                    }
                }
            }
        });
        build.setNegativeButton(R.string.btn_cancel, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dismiss();
            }
        });
        setCancelable(false);
        return build.create();
    }
}
