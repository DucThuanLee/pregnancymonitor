package com.thfamily18.pregnancymonitor.ui.activities;


import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.os.PersistableBundle;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.model.ResultShowDialog;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogBase;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogFactory;
import com.thfamily18.pregnancymonitor.ui.fragments.FragBase;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

public class ActivityBase extends AppCompatActivity {

    protected int pendingDialogContentId = -1;
    protected int pendingDialogTitleId = -1;
    protected boolean isSaveInstanceSate;
    protected FragDialogBase currentDialog;

    @Override
    protected void onResume() {
        super.onResume();
        Logger.d("");
        isSaveInstanceSate = false;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        Logger.d("1");
        isSaveInstanceSate = true;
    }

    @Override
    public void onSaveInstanceState(Bundle outState, PersistableBundle outPersistentState) {
        super.onSaveInstanceState(outState, outPersistentState);
        Logger.d("2");
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        Logger.d("");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Logger.d("");
    }

    /**
     * Function to create dialog common
     * @param listener
     */
    public ResultShowDialog showDialog(FragDialogBase.IOnDialogListener listener, int idTitle, int idMsg, Bundle... bundles) {
        if(isSaveInstanceSate){
            pendingDialogContentId = idMsg;
            pendingDialogTitleId = idTitle;
            Logger.d("result=ERROR_SHOW_DIALOG_AT_SAVE_STATE");
            return ResultShowDialog.ERROR_SHOW_DIALOG_AT_SAVE_STATE;
        }
        if (currentDialog != null) {
            currentDialog.dismissAllowingStateLoss();
        }

        currentDialog = FragDialogFactory.getInstance().createDialog(listener, idTitle, idMsg, bundles);
        if(currentDialog != null){
            currentDialog.show(getSupportFragmentManager(), "");
        } else {
            Logger.d("result=ERROR_CREATE_DIALOG");
            return ResultShowDialog.ERROR_CREATE_DIALOG;
        }
        Logger.d("result=SUCCESS_SHOW_DIALOG");
        return ResultShowDialog.SUCCESS_SHOW_DIALOG;
    }

    /**
     * Show date dialog
     * @param onDateSetListener
     * @param bundles
     * @return
     */
    public ResultShowDialog showDateDialog(DatePickerDialog.OnDateSetListener onDateSetListener, int idMsg, Bundle... bundles) {
        if(isSaveInstanceSate){
            pendingDialogContentId = idMsg;
            Logger.d("result=ERROR_SHOW_DIALOG_AT_SAVE_STATE");
            return ResultShowDialog.ERROR_SHOW_DIALOG_AT_SAVE_STATE;
        }
        if (currentDialog != null) {
            currentDialog.dismissAllowingStateLoss();
        }

        currentDialog = FragDialogFactory.getInstance().createDateDialog(onDateSetListener, idMsg, bundles);
        if(currentDialog != null){
            currentDialog.show(getSupportFragmentManager(), "");
        } else {
            Logger.d("result=ERROR_CREATE_DIALOG");
            return ResultShowDialog.ERROR_CREATE_DIALOG;
        }
        Logger.d("result=SUCCESS_SHOW_DIALOG");
        return ResultShowDialog.SUCCESS_SHOW_DIALOG;
    }

    /**
     * Show time dialog
     * @param onTimeSetListener
     * @param bundles
     * @return
     */
    public ResultShowDialog showTimeDialog(TimePickerDialog.OnTimeSetListener onTimeSetListener, int idMsg, Bundle... bundles) {
        if(isSaveInstanceSate){
            pendingDialogContentId = idMsg;
            Logger.d("result=ERROR_SHOW_DIALOG_AT_SAVE_STATE");
            return ResultShowDialog.ERROR_SHOW_DIALOG_AT_SAVE_STATE;
        }
        if (currentDialog != null) {
            currentDialog.dismissAllowingStateLoss();
        }

        currentDialog = FragDialogFactory.getInstance().createTimeDialog(onTimeSetListener, idMsg, bundles);
        if(currentDialog != null){
            currentDialog.show(getSupportFragmentManager(), "");
        } else {
            Logger.d("result=ERROR_CREATE_DIALOG");
            return ResultShowDialog.ERROR_CREATE_DIALOG;
        }
        Logger.d("result=SUCCESS_SHOW_DIALOG");
        return ResultShowDialog.SUCCESS_SHOW_DIALOG;
    }

    public void dismissDialog() {
        if (currentDialog != null) {
            currentDialog.dismissAllowingStateLoss();
            currentDialog = null;
        }
    }

    /**
     * Get current fragment
     * @return
     */
    public FragBase getCurrentFrag() {
        Fragment currentFrag = null;
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.my_nav_host_fragment);
        if (navHostFragment != null) {
            currentFrag = navHostFragment.getChildFragmentManager().getFragments().get(0);
        }
        if (currentFrag instanceof FragBase) {
            return (FragBase) currentFrag;
        }
        return null;
    }

    public FragDialogBase getCurrentDialog() {
        return currentDialog;
    }
}

