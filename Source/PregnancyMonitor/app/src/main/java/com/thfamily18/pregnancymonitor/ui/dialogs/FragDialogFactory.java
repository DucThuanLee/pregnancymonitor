package com.thfamily18.pregnancymonitor.ui.dialogs;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;

import com.thfamily18.pregnancymonitor.R;


public class FragDialogFactory {
    private static FragDialogFactory sInstance;

    public FragDialogFactory() {

    }

    public static FragDialogFactory getInstance() {
        if (sInstance == null) {
            sInstance = new FragDialogFactory();
        }
        return sInstance;
    }

    /**
     * Function to create dialog
     *
     * @param idMsg
     * @return
     */
    public FragDialogBase createDialog(FragDialogBase.IOnDialogListener listener, int idTitle, int idMsg, Bundle... bundles) {
        FragDialogBase dialog = null;
        switch (idMsg) {
            case R.string.dialog_msg_over_registered_pregnancy_max:
            case R.string.dialog_msg_error_saving_gynecologist_info:
            case R.string.dialog_msg_error_no_birth_term:
            case R.string.dialog_msg_error_input_birth_term:
            case R.string.dialog_msg_error_input_birth_term_far_in_the_future:
            case R.string.dialog_msg_error_input_last_period:
            case R.string.dialog_msg_error_input_last_period_far_in_the_past:
            case R.string.dialog_msg_error_input_size:
            case R.string.dialog_msg_error_input_weight:
            case R.string.dialog_msg_delete_pregnancy_confirmation:
            case R.string.dialog_msg_error_input_appointment_date_in_the_past:
            case R.string.dialog_msg_delete_appointment:
            case R.string.dialog_msg_error_input_appointment_date_invalid:
            case R.string.dialog_msg_error_input_appointment_duplicate:
            case R.string.dialog_msg_edit_pregnancy_confirmation:
            case R.string.dialog_msg_edit_pregnancy:
                dialog = FragDialogConfirm.newInstance(idTitle, idMsg, bundles);
                dialog.setOnDialogListener(listener);
                break;
            case R.string.dialog_title_msg_timer:
                dialog = FragDialogTimer.newInstance(idTitle, idMsg, bundles);
                dialog.setOnDialogListener(listener);
                break;
            default:
                break;
        }
        return dialog;
    }

    /**
     * Create date dialog
     * @param onDateSetListener
     * @param idMsg
     * @param bundles
     * @return
     */
    public FragDialogBase createDateDialog(DatePickerDialog.OnDateSetListener onDateSetListener, int idMsg, Bundle... bundles) {
        FragDialogDatePicker dialog = null;
        switch (idMsg) {
            case R.string.dialog_msg_date:
                dialog = FragDialogDatePicker.newInstance(idMsg, bundles);
                dialog.setOnDateSetListener(onDateSetListener);
                break;
            default:
                break;
        }
        return dialog;
    }

    /**
     * Create time dialog
     * @param onTimeSetListener
     * @param idMsg
     * @param bundles
     * @return
     */
    public FragDialogBase createTimeDialog(TimePickerDialog.OnTimeSetListener onTimeSetListener, int idMsg, Bundle... bundles) {
        FragDialogTimePicker dialog = null;
        switch (idMsg) {
            case R.string.dialog_msg_time:
                dialog = FragDialogTimePicker.newInstance(idMsg, bundles);
                dialog.setOnTimeSetListener(onTimeSetListener);
                break;
            default:
                break;
        }
        return dialog;
    }

}
