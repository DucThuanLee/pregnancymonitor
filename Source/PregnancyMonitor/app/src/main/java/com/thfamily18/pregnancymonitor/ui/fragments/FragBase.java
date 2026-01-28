package com.thfamily18.pregnancymonitor.ui.fragments;

import android.content.res.Resources;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.controler.pref.PrefManager;
import com.thfamily18.pregnancymonitor.ui.activities.ActivityBase;
import com.thfamily18.pregnancymonitor.ui.activities.ActivityMain;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import com.thfamily18.pregnancymonitor.utilities.Utils;

import androidx.fragment.app.Fragment;

public abstract class FragBase extends Fragment implements View.OnClickListener {
    protected ActivityMain mActivity;
    protected PrefManager  mPrefManager;;
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mActivity = (ActivityMain) getActivity();
        mPrefManager = new PrefManager(mActivity);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    protected abstract void initView();

    public abstract int getFragId();

    /**
     * Load banner ads
     * @param adView
     */
    protected void loadBannerAds(final AdView adView) {
        if (adView == null) {
            Logger.d("adView == null");
            return;
        }
        // load add when has network
        if (Utils.isConnectedNetwork(mActivity)) {
            Logger.d("is connected");
            adView.setVisibility(View.VISIBLE);
            adView.loadAd(new AdRequest.Builder().build());
            adView.setAdListener(new AdListener() {
                @Override
                public void onAdClosed() {
                    super.onAdClosed();
                    Logger.d("");
                    adView.loadAd(new AdRequest.Builder().build());
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                    super.onAdFailedToLoad(loadAdError);
                    Logger.d("");
                }

                @Override
                public void onAdOpened() {
                    super.onAdOpened();
                    Logger.d("");
                }

                @Override
                public void onAdLoaded() {
                    super.onAdLoaded();
                    Logger.d("");
                }

                @Override
                public void onAdClicked() {
                    super.onAdClicked();
                    Logger.d("");
                }

                @Override
                public void onAdImpression() {
                    super.onAdImpression();
                    Logger.d("");
                }
            });
        }
    }

    /**
     * Load interstitial ads
     */
//    protected void loadInterstitialAds() {
//        if (Utils.isConnectedNetwork(mActivity)) {
//            Logger.d("is connected");
//            final InterstitialAd interstitialAd = new InterstitialAd(mActivity);
//            interstitialAd.setAdUnitId(getResources().getString(R.string.admod_app_id_interstitial));
//            interstitialAd.loadAd(new AdRequest.Builder().build());
//            interstitialAd.setAdListener(new AdListener() {
//                @Override
//                public void onAdClosed() {
//                    super.onAdClosed();
//                    Logger.d("");
//                }
//
//                @Override
//                public void onAdFailedToLoad(int i) {
//                    super.onAdFailedToLoad(i);
//                    Logger.d("");
//                }
//
//                @Override
//                public void onAdLeftApplication() {
//                    super.onAdLeftApplication();
//                    Logger.d("");
//                }
//
//                @Override
//                public void onAdOpened() {
//                    super.onAdOpened();
//                    Logger.d("");
//                }
//
//                @Override
//                public void onAdLoaded() {
//                    super.onAdLoaded();
//                    Logger.d("");
//                    if (interstitialAd.isLoaded()) {
//                        Logger.d("isLoaded=true");
//                        interstitialAd.show();
//                    }
//                }
//
//                @Override
//                public void onAdClicked() {
//                    super.onAdClicked();
//                    Logger.d("");
//                }
//
//                @Override
//                public void onAdImpression() {
//                    super.onAdImpression();
//                    Logger.d("");
//                }
//            });
//        }
//    }

}
