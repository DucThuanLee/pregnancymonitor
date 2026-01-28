package com.thfamily18.pregnancymonitor.ui.dialogs;


import android.app.Dialog;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.thfamily18.pregnancymonitor.ui.activities.ActivityBase;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

/**
 * Created by Le Duc Thuan on 2/15/2017.
 *
 */

public class FragDialogBase extends DialogFragment {
    protected View layout;
    protected ActivityBase activity;
    protected Resources resources;
    protected int idMsg;
    protected int idTitle;

    public static final String KEY_TITLE = "KEY_TITLE";
    public static final String KEY_MSG = "KEY_MSG";
    public static final String KEY_DATA = "KEY_DATA";

    /**
     * Interface callback when dialog is click
     */
    protected IOnDialogListener iOnDialogListener;

    public interface IOnDialogListener{
        // handle when view is clicked
        void onClick(int id, Object data);
    }

    public void setOnDialogListener(IOnDialogListener listener){
        iOnDialogListener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Logger.d("onCreateView");
        if(activity == null){
            activity = (ActivityBase) getActivity();
            resources = activity.getResources();
        }
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Logger.d("onCreateDialog");
        activity = (ActivityBase) getActivity();
        resources = activity.getResources();
        return super.onCreateDialog(savedInstanceState);
    }

    public int getIdMsg() {
        return idMsg;
    }
}
