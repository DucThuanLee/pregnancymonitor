package com.thfamily18.pregnancymonitor.ui.fragments;

import android.os.Build;
import android.os.Bundle;
import android.text.Layout;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.model.Story;
import com.thfamily18.pregnancymonitor.databinding.FragDetailStoryBinding;

public class FragDetailStory extends FragBase {
    private FragDetailStoryBinding mBinding;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        mBinding = FragDetailStoryBinding.inflate(inflater, container, false);
        if (getArguments() != null) {
            Story story = FragDetailStoryArgs.fromBundle(getArguments()).getStory();
            mBinding.setStory(story);
        }
        initView();
        return mBinding.getRoot();
    }

    @Override
    protected void initView() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mBinding.tvContent.setJustificationMode(Layout.JUSTIFICATION_MODE_INTER_WORD);
        }

        loadBannerAds(mBinding.includeBanner.addViewBanner);
    }

    @Override
    public void onClick(View v) {

    }

    @Override
    public int getFragId() {
        return R.id.fragDetailStory;
    }
}
