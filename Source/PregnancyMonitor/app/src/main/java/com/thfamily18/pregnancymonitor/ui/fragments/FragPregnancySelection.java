package com.thfamily18.pregnancymonitor.ui.fragments;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.db.entities.Pregnancy;
import com.thfamily18.pregnancymonitor.databinding.FragPregnancySelectionBinding;
import com.thfamily18.pregnancymonitor.ui.adapters.PregnancyAdapter;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogBase;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import com.thfamily18.pregnancymonitor.utilities.Utils;
import com.thfamily18.pregnancymonitor.viewmodels.PregnancySelectionViewModel;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;
import androidx.navigation.Navigation;

public class FragPregnancySelection extends FragBase implements PregnancyAdapter.OnItemClickListener {
    private FragPregnancySelectionBinding mBinding;
    private PregnancyAdapter mAdapter;
    private PregnancySelectionViewModel mPregnancyViewModel;
    private List<Pregnancy> mPregnancies;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        Logger.d("");
        mBinding = FragPregnancySelectionBinding.inflate(inflater, container, false);
        initView();
        return mBinding.getRoot();
    }

    @Override
    protected void initView() {
        mAdapter = new PregnancyAdapter(this);
        mBinding.rvListPregnancy.setAdapter(mAdapter);
        mPregnancyViewModel = ViewModelProviders.of(FragPregnancySelection.this).get(PregnancySelectionViewModel.class);
        if (mPregnancies == null) {
            mPregnancyViewModel.getAllPregnancies().observe(this, new Observer<List<Pregnancy>>() {
                @Override
                public void onChanged(List<Pregnancy> pregnancyEntities) {
                    Logger.d("pregnancies=" + pregnancyEntities.size());
                    mPregnancies = pregnancyEntities;
                    mAdapter.updateList(pregnancyEntities);
                }
            });
        } else {
            // back from main screen
            mAdapter.updateList(mPregnancies);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        Logger.d("");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Logger.d("");
    }

    @Override
    public void onPregnancyClick(Pregnancy pregnancy) {
        Logger.d("Pos=" + pregnancy.getId());
        FragPregnancySelectionDirections.ActionFragPregnancySelectionToFragMainFunction action = FragPregnancySelectionDirections.actionFragPregnancySelectionToFragMainFunction(pregnancy.getId());
        Navigation.findNavController(mActivity, R.id.my_nav_host_fragment).
                navigate(action);
    }

    @Override
    public boolean onPregnancyLongClick(Pregnancy pregnancy) {
        Logger.d("");
        if (!pregnancy.getIsShowBtnOptions().get()) {
            pregnancy.getIsShowBtnOptions().set(true);
        }
        return true;
    }

    @Override
    public void onDeleteClick(final Pregnancy pregnancy) {
        Logger.d("");
        // show deletion dialog
        mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
            @Override
            public void onClick(int id, Object data) {
                switch (id) {
                    case DialogInterface.BUTTON_POSITIVE:
                        // delete
                        mPregnancyViewModel.deletePregnancy(pregnancy);
                        break;
                    case DialogInterface.BUTTON_NEGATIVE:
                        mActivity.dismissDialog();
                        if (pregnancy.getIsShowBtnOptions().get()) {
                            pregnancy.getIsShowBtnOptions().set(false);
                        }
                        break;
                    default:
                        break;
                }
            }
        }, R.string.dialog_title_delete_commen, R.string.dialog_msg_delete_pregnancy_confirmation);
    }

    @Override
    public void onEditClick(final Pregnancy pregnancy) {
        Logger.d("");
        // show editing dialog
        final Bundle bundle = new Bundle();
        bundle.putString(FragDialogBase.KEY_DATA, pregnancy.getName());
        mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
            @Override
            public void onClick(int id, Object data) {
                switch (id) {
                    case DialogInterface.BUTTON_POSITIVE:
                        // show edit dialog
                        mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                            @Override
                            public void onClick(int id, Object data) {
                                if (data != null) {
                                    String newName = data.toString().trim();
                                    if (!newName.isEmpty()) {
                                        pregnancy.setName(newName);
                                        // update db
                                        mPregnancyViewModel.updatePregnancy(pregnancy);
                                    } else {
                                        Toast.makeText(mActivity, R.string.dialog_msg_error_saving_gynecologist_info, Toast.LENGTH_LONG).show();
                                    }
                                }
                            }
                        }, R.string.dialog_title_edit_commen, R.string.dialog_msg_edit_pregnancy, bundle);
                        break;
                    case DialogInterface.BUTTON_NEGATIVE:
                        mActivity.dismissDialog();
                        break;
                    default:
                        break;
                }
                if (pregnancy.getIsShowBtnOptions().get()) {
                    pregnancy.getIsShowBtnOptions().set(false);
                }
            }
        }, R.string.dialog_title_edit_commen, R.string.dialog_msg_edit_pregnancy_confirmation);
    }

    @Override
    public void onAddClick(View v) {
        Logger.d("id=" + v.getId());
        if (mPregnancies != null) {
            int totalAddedPregnancies = mPregnancies.size();
            // add
            if (totalAddedPregnancies >= Constants.MAX_ADDED_PREGNANCIES) {
                Logger.d("Error max Pregnancy = 5");
                // show error dialog
                mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                    @Override
                    public void onClick(int id, Object data) {
                        mActivity.dismissDialog();
                    }
                }, R.string.dialog_title_error_common, R.string.dialog_msg_over_registered_pregnancy_max);
            } else {
                mPregnancyViewModel.insertPregnancy(new Pregnancy(Utils.getPregnancyOrdinalNumbers(mPregnancies) +
                        getResources().getString(R.string.txt_pregnancy)));
            }
        }
    }

    @Override
    public void onClick(View v) {

    }

    @Override
    public int getFragId() {
        return R.id.fragPregnancySelection;
    }
}
