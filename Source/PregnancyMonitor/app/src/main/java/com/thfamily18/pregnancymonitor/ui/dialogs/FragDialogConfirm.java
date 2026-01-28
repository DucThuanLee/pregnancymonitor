package com.thfamily18.pregnancymonitor.ui.dialogs;


import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.utilities.Constants;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

/**
 * User Alert Dialog .
 */

public class FragDialogConfirm extends FragDialogBase {

    public static FragDialogConfirm newInstance(int idTitle, int idMsg, Bundle... bundles) {
        FragDialogConfirm fragDialogConfirm = new FragDialogConfirm();
        Bundle bundle = null;
        if (bundles != null && bundles.length > 0) {
            bundle = bundles[0];
        }
        if (bundle == null) {
            bundle = new Bundle();
        }
        bundle.putInt(KEY_TITLE, idTitle);
        bundle.putInt(KEY_MSG, idMsg);
        fragDialogConfirm.setArguments(bundle);
        return fragDialogConfirm;
    };

//    @Nullable
//    @Override
//    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
//        //getDialog().getWindow().requestFeature(Window.FEATURE_NO_TITLE);
//        //layout = inflater.inflate(R.layout.diaglog_warning_regsiter, container, false);
//        //Bundle bArguments = getArguments();
//        //if (bArguments != null) {
//        //    mModelNumber = bArguments.getString(Constants.KEY_MODEL_NUMBER);
//        //}
//        //initView();
//        return onCreateView(inflater, container, savedInstanceState);
//    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        super.onCreateDialog(savedInstanceState);
        if (getArguments() != null) {
            idTitle = getArguments().getInt(KEY_TITLE);
            idMsg = getArguments().getInt(KEY_MSG);
        }
        return buildDialog();
    }

    private void initView() {
        //Button btnYes = (Button) layout.findViewById(R.id.btnDialogYes);
        //Button btnNo = (Button) layout.findViewById(R.id.btnDialogNo);
        //TextView tvMsg = (TextView) layout.findViewById(R.id.tvDialogMsg);
        //TextView tvModelRegister = (TextView) layout.findViewById(R.id.tvDialogModelRegister);
        //btnYes.setOnClickListener(this);
        //btnNo.setOnClickListener(this);

        //setCancelable(false);
    }

    private AlertDialog buildDialog() {
        AlertDialog.Builder build = new AlertDialog.Builder(activity);
        build.setTitle(idTitle);
        if (idMsg != R.string.dialog_msg_edit_pregnancy) {
            build.setMessage(idMsg);
        }
        int resIdMsgBtnPositive = Constants.DEFAULT_INT_VALUE;
        int resIdMsgBtnNegative = Constants.DEFAULT_INT_VALUE;
        EditText inputEdt = null;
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
            case R.string.dialog_msg_error_input_appointment_date_in_the_past:
            case R.string.dialog_msg_error_input_appointment_duplicate:
            case R.string.dialog_msg_error_input_appointment_date_invalid:
                resIdMsgBtnPositive = R.string.btn_confirm;
                break;
            case R.string.dialog_msg_delete_pregnancy_confirmation:
            case R.string.dialog_msg_delete_appointment:
                resIdMsgBtnPositive = R.string.btn_delete;
                resIdMsgBtnNegative = R.string.btn_cancel;
                break;
            case R.string.dialog_msg_edit_pregnancy_confirmation:
                resIdMsgBtnPositive = R.string.btn_edit;
                resIdMsgBtnNegative = R.string.btn_cancel;
                break;
            case R.string.dialog_msg_edit_pregnancy:
                resIdMsgBtnPositive = R.string.btn_save;
                resIdMsgBtnNegative = R.string.btn_cancel;
                String name = null;
                if (getArguments() != null) {
                    name = getArguments().getString(FragDialogBase.KEY_DATA);
                }
                inputEdt = new EditText(getContext());
                if (name != null && !name.isEmpty()) {
                    inputEdt.setText(name);
                    inputEdt.setSelection(name.length());

                }
                build.setView(inputEdt);
                break;
            default:
            break;
        }
        final EditText finalInputEdt = inputEdt;
        if (resIdMsgBtnPositive != Constants.DEFAULT_INT_VALUE) {
            build.setPositiveButton(resIdMsgBtnPositive, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (iOnDialogListener != null) {
                        if (finalInputEdt != null) {
                            iOnDialogListener.onClick(DialogInterface.BUTTON_POSITIVE, finalInputEdt.getText().toString());
                        } else {
                            iOnDialogListener.onClick(DialogInterface.BUTTON_POSITIVE, null);
                        }
                    }
                }
            });
        }
        if (resIdMsgBtnNegative != Constants.DEFAULT_INT_VALUE) {
            build.setNegativeButton(resIdMsgBtnNegative, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (iOnDialogListener != null) {
                        if (finalInputEdt != null) {
                            iOnDialogListener.onClick(DialogInterface.BUTTON_NEGATIVE, finalInputEdt.getText().toString());
                        } else {
                            iOnDialogListener.onClick(DialogInterface.BUTTON_NEGATIVE, null);
                        }
                    }
                }
            });
        }
        setCancelable(false);
        return build.create();
    }
}
