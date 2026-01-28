package com.thfamily18.pregnancymonitor.ui.fragments;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.databinding.FragPregnancyCourseBinding;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import java.io.File;

public class FragPregnancyCourse extends FragBase {
    private FragPregnancyCourseBinding mBinding;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        mBinding = FragPregnancyCourseBinding.inflate(inflater, container, false);
        initView();
        return mBinding.getRoot();
    }

    @Override
    protected void initView() {
        mBinding.webview.loadUrl("file:///android_asset/Schwangerschaft/schverlauf.html");
        //mBinding.webview.getSettings().setJavaScriptEnabled(true);
        mBinding.webview.setWebViewClient(new CustomWebViewClient());

        // load admob
        loadBannerAds(mBinding.includeBanner.addViewBanner);
    }

    @Override
    public void onClick(View v) {

    }

    private class CustomWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            // return false -> webview continues loading url
            return false;
        }

    }

    /**
     * Check to go back to prev page of web view
     * @return true: can go back, false: can not go back
     */
    public boolean checkToGoBackWebView() {
        if (mBinding.webview.canGoBack()) {
            Logger.d("go back");
            mBinding.webview.goBack();
            return true;
        }
        return false;
    }

    @Override
    public int getFragId() {
        return R.id.fragPregnancyCourse;
    }

}
