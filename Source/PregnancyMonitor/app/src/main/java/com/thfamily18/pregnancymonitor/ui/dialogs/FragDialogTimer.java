package com.thfamily18.pregnancymonitor.ui.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.controler.pref.PrefManager;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import com.thfamily18.pregnancymonitor.utilities.Utils;

public class FragDialogTimer extends FragDialogBase {
    private View mLayout;
    private TextView mRemainMinutesTv;
    private EditText mInputMinutesEdt;
    private RadioGroup mTimerRg;
    private Switch mTimerSwitch;
    private PrefManager mPrefManager;
    private boolean mIsCheckedClearRg;
    public static FragDialogTimer newInstance(int idTitle, int idMsg, Bundle... bundles) {
        FragDialogTimer fragDialogTimer = new FragDialogTimer();
        Bundle bundle = null;
        if (bundles != null && bundles.length > 0) {
            bundle = bundles[0];
        }
        if (bundle == null) {
            bundle = new Bundle();
        }
        bundle.putInt(KEY_TITLE, idTitle);
        bundle.putInt(KEY_MSG, idMsg);
        fragDialogTimer.setArguments(bundle);
        return fragDialogTimer;
    };

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_TITLE, R.style.DialogStyle);
        if (getContext() != null) {
            mPrefManager = new PrefManager(getContext());
        }
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        if (getArguments() != null) {
            idTitle = getArguments().getInt(KEY_TITLE);
            idMsg = getArguments().getInt(KEY_MSG);
        }
        mLayout = inflater.inflate(R.layout.dialog_timer_selection, container, false);
        initView();
        setCancelable(false);
        return mLayout;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        return super.onCreateDialog(savedInstanceState);
    }

    private void initView() {
        if (mPrefManager == null) {
            Logger.d("");
            return;
        }
        mIsCheckedClearRg = false;
        mRemainMinutesTv = mLayout.findViewById(R.id.tvRemainMinutes);
        mTimerSwitch = mLayout.findViewById(R.id.switchTimer);
        mTimerSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Logger.d("isChecked=" + isChecked);
                if (isChecked && mTimerRg.getCheckedRadioButtonId() == Constants.DEFAULT_INT_VALUE &&
                        mInputMinutesEdt.getText().toString().isEmpty()) {
                    // default 30 minutes
                    mTimerRg.check(R.id.rb30);
                }
                if (!isChecked) {
                    if (mTimerRg.getCheckedRadioButtonId() != Constants.DEFAULT_INT_VALUE) {
                        mIsCheckedClearRg = true;
                        mTimerRg.clearCheck();
                    }
                    if (!mInputMinutesEdt.getText().toString().isEmpty()) {
                        mInputMinutesEdt.getText().clear();
                    }
                }
            }
        });
        mTimerRg = mLayout.findViewById(R.id.rgTimer);
        mTimerRg.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                Logger.d("checkedId=" + checkedId);
                if (checkedId == Constants.DEFAULT_INT_VALUE) {
                    return;
                }
                if (!mTimerSwitch.isChecked()) {
                    mTimerSwitch.setChecked(true);
                }
                if (!mIsCheckedClearRg) {
                    if (!mInputMinutesEdt.getText().toString().isEmpty()) {
                        mInputMinutesEdt.getText().clear();
                    }
                    setRemainTimeItem(Utils.convertToHourMinute(Integer.valueOf(String.valueOf(getMinutesFromRg(checkedId)))));
                } else {
                    mIsCheckedClearRg = false;
                }
            }
        });
        mInputMinutesEdt = mLayout.findViewById(R.id.edtInputMinutes);
        mInputMinutesEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().isEmpty()) {
                    //Logger.d("s.toString()=" + s.toString());
                    int remainMinutes = mPrefManager.getInt(PrefManager.KEY_PREF_TIMER_REMAIN_MINUTES);
                    if (remainMinutes >= 0) {
                        if (remainMinutes == 0) {
                            mRemainMinutesTv.setText(getResources().getString(R.string.timer_format_remain_time_less_than_1min));
                        } else {
                            setRemainTimeItem(Utils.convertToHourMinute(remainMinutes));
                        }
                    } else {
                        setRemainTimeItem(Utils.convertToHourMinute(Integer.valueOf(s.toString())));
                    }
                    if (mTimerRg.getCheckedRadioButtonId() != Constants.DEFAULT_INT_VALUE) {
                        //Logger.d("clear check");
                        mIsCheckedClearRg = true;
                        mTimerRg.clearCheck();
                        //Logger.d("timer rg clear check");
                    }
                    if (!mTimerSwitch.isChecked()) {
                        mTimerSwitch.setChecked(true);
                    }
                    //Logger.d("s.toString()2=" + s.toString());
                } else {
                    setRemainTimeItem(Utils.convertToHourMinute(0));
                    if (mTimerSwitch.isChecked()) {
                        mTimerSwitch.setChecked(false);
                    }
                }
            }
        });
        // button
        Button okBtn = mLayout.findViewById(R.id.btnOK);
        Button cancelBtn = mLayout.findViewById(R.id.btnCancel);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mTimerSwitch.isChecked()) {
                    // get timer on/off
                    mPrefManager.putBoolean(PrefManager.KEY_PREF_TIMER_ON_OFF, mTimerSwitch.isChecked());
                    int checkedId = mTimerRg.getCheckedRadioButtonId();
                    mPrefManager.putInt(PrefManager.KEY_PREF_TIMER_SELECTED_RB, checkedId);
                    String inputEdt = mInputMinutesEdt.getText().toString();
                    mPrefManager.putString(PrefManager.KEY_PREF_TIMER_INPUT_MINUTES_EDT, inputEdt);
                    // remain minutes
                    if (inputEdt.isEmpty()) {
                        mPrefManager.putInt(PrefManager.KEY_PREF_TIMER_REMAIN_MINUTES, getMinutesFromRg(checkedId));
                    } else {
                        mPrefManager.putInt(PrefManager.KEY_PREF_TIMER_REMAIN_MINUTES, Integer.valueOf(inputEdt));
                    }
                } else {
                    // off timer
                    mPrefManager.putBoolean(PrefManager.KEY_PREF_TIMER_ON_OFF, false);
                    // selected radio button
                    mPrefManager.putInt(PrefManager.KEY_PREF_TIMER_SELECTED_RB, Constants.DEFAULT_INT_VALUE);
                    // input minutes
                    mPrefManager.putString(PrefManager.KEY_PREF_TIMER_INPUT_MINUTES_EDT, PrefManager.DEF_STRING);
                    // reset remain time
                    mPrefManager.putInt(PrefManager.KEY_PREF_TIMER_REMAIN_MINUTES, Constants.DEFAULT_INT_VALUE);
                }
                if (iOnDialogListener != null) {
                    iOnDialogListener.onClick(R.id.btnOK, null);
                }
            }
        });
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (iOnDialogListener != null) {
                    iOnDialogListener.onClick(R.id.btnCancel, null);
                }
            }
        });
        // update UI
        boolean isTimerOn = mPrefManager.getBoolean(PrefManager.KEY_PREF_TIMER_ON_OFF, false);
        // default is off
        if (isTimerOn) {
            mTimerSwitch.setChecked(true);
            // set remain minutes
            int remainMinutes = mPrefManager.getInt(PrefManager.KEY_PREF_TIMER_REMAIN_MINUTES);
            Logger.d("remainMinutes=" + remainMinutes);
            if (remainMinutes == 0) {
                mRemainMinutesTv.setText(getResources().getString(R.string.timer_format_remain_time_less_than_1min));
            } else {
                setRemainTimeItem(Utils.convertToHourMinute(remainMinutes));
            }
            // radio group
            int checkedId = mPrefManager.getInt(PrefManager.KEY_PREF_TIMER_SELECTED_RB);
            updateTimerRg(checkedId);
            // input minutes
            String savedInput = mPrefManager.getString(PrefManager.KEY_PREF_TIMER_INPUT_MINUTES_EDT);
            if (savedInput != null && !savedInput.isEmpty()) {
                mInputMinutesEdt.setText(savedInput);
            }
        }
    }

    private int getMinutesFromRg(int checkedId) {
        switch (checkedId) {
            case R.id.rb30:
                return 30;
            case R.id.rb60:
                return 60;
            case R.id.rb90:
                return 90;
            case R.id.rb120:
                return 120;
            default:
                return Constants.DEFAULT_INT_VALUE;
        }
    }

    /**
     * Format: hour:min (04:30')
     * @param formattedtime
     */
    private void setRemainTimeItem(String formattedtime) {
        if (mRemainMinutesTv.getVisibility() != View.VISIBLE) {
            mRemainMinutesTv.setVisibility(View.VISIBLE);
        }
        String format = String.format(getResources().getString(R.string.timer_format_remain_time),
                formattedtime);
        Logger.d("format=" + format);
        mRemainMinutesTv.setText(format);
    }

    private void updateTimerRg(int checkedId) {
        switch (checkedId) {
            case R.id.rb30:
            case R.id.rb60:
            case R.id.rb90:
            case R.id.rb120:
                mTimerRg.check(checkedId);
                break;
            default:
                break;
        }
    }

    /**
     * Update UI timer when count down timer and timer dialog is showing
     */
    public void updateUITimerWhenCountDown() {
        Logger.d("");
        // update UI
        boolean isTimerOn = mPrefManager.getBoolean(PrefManager.KEY_PREF_TIMER_ON_OFF, false);
        // default is off
        if (isTimerOn) {
            // set remain minutes
            int remainMinutes = mPrefManager.getInt(PrefManager.KEY_PREF_TIMER_REMAIN_MINUTES);
            Logger.d("remainMinutes=" + remainMinutes);
            if (remainMinutes == 0) {
                mRemainMinutesTv.setText(getResources().getString(R.string.timer_format_remain_time_less_than_1min));
            } else {
                setRemainTimeItem(Utils.convertToHourMinute(remainMinutes));
            }
        } else {
            mTimerSwitch.setChecked(false);
            mRemainMinutesTv.setVisibility(View.INVISIBLE);
        }
    }

}
