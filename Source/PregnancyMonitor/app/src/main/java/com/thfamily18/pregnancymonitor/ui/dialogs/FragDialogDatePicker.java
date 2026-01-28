package com.thfamily18.pregnancymonitor.ui.dialogs;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.widget.DatePicker;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import java.util.Calendar;

import androidx.annotation.NonNull;

public class FragDialogDatePicker extends FragDialogBase {
    public static final String KEY_DATE = "KEY_DATE";
    private DatePickerDialog.OnDateSetListener mOnDateSetListener;
    // format DD.MM.YYYY
    String mDate;
    public static FragDialogDatePicker newInstance(int idMsg, Bundle... bundles) {
        FragDialogDatePicker fragDialogDatePicker = new FragDialogDatePicker();
        Bundle bundle = null;
        if (bundles != null && bundles.length > 0) {
            bundle = bundles[0];
        }
        if (bundle == null) {
            bundle = new Bundle();
        }
        bundle.putInt(KEY_MSG, idMsg);
        fragDialogDatePicker.setArguments(bundle);
        return fragDialogDatePicker;
    }
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);
        if (getArguments() != null) {
            idMsg = getArguments().getInt(KEY_MSG);
            mDate = getArguments().getString(KEY_DATE);
        }
        return buildDialog();
    }

    public void setOnDateSetListener(DatePickerDialog.OnDateSetListener mOnDateSetListener) {
        this.mOnDateSetListener = mOnDateSetListener;
    }

    private DatePickerDialog buildDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        // from 0 -> 11
        int month = calendar.get(Calendar.MONTH);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        if (mDate != null) {
            String[] date = mDate.split(Constants.REGEX_DOT);
            Logger.d("length date=" + date.length);
            if (date.length == 3) {
                dayOfMonth = Integer.valueOf(date[0]);
                month = Integer.valueOf(date[1]) - 1;
                year = Integer.valueOf(date[2]);
            }
        }
        Logger.d("input year=" + year + ", month=" + month + ", dayOfMonth=" + dayOfMonth);
        final DatePickerDialog datePickerDialog  = new DatePickerDialog(activity, mOnDateSetListener, year, month, dayOfMonth);
        // change text button -> call setButton() -> make OnDateSetListener not working
        datePickerDialog.setButton(DialogInterface.BUTTON_POSITIVE, getResources().getString(R.string.btn_confirm), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Logger.d("BUTTON_POSITIVE");
                if (mOnDateSetListener != null) {
                    DatePicker datePicker = datePickerDialog.getDatePicker();
                    mOnDateSetListener.onDateSet(datePicker, datePicker.getYear(), datePicker.getMonth(), datePicker.getDayOfMonth());
                }
            }
        });
        datePickerDialog.setButton(DialogInterface.BUTTON_NEGATIVE, getResources().getString(R.string.btn_cancel), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Logger.d("BUTTON_NEGATIVE");
            }
        });
        setCancelable(false);
        return datePickerDialog;
    }
}
