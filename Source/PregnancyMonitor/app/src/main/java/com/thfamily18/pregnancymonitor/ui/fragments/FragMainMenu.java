package com.thfamily18.pregnancymonitor.ui.fragments;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.databinding.FragMainMenuBinding;

public class FragMainMenu extends FragBase {
    private FragMainMenuBinding mBinding;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        mBinding = FragMainMenuBinding.inflate(inflater, container, false);
        initView();
        return mBinding.getRoot();
    }

    @Override
    protected void initView() {
        mBinding.setOnClickListener(this);
        // set corner to image view
        mBinding.cvPregnanycMonitor.setClipToOutline(true);
        mBinding.cvMusic.setClipToOutline(true);
        mBinding.cvStory.setClipToOutline(true);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.cvPregnanycMonitor:
                Navigation.findNavController(v).navigate(FragMainMenuDirections.actionFragMainMenuToFragPregnancySelection());
                break;
            case R.id.cvMusic:
                Navigation.findNavController(v).navigate(FragMainMenuDirections.actionFragMainMenuToFragMusicPlayer());
                break;
            case R.id.cvStory:
                Navigation.findNavController(v).navigate(FragMainMenuDirections.actionFragMainMenuToFragStoryAuthorList());
                break;
        }
    }

    @Override
    public int getFragId() {
        return R.id.fragMainMenu;
    }
}
