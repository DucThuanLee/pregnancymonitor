package com.thfamily18.pregnancymonitor.ui.activities;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import com.google.android.gms.ads.MobileAds;
import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.ui.fragments.FragBase;
import com.thfamily18.pregnancymonitor.ui.fragments.FragPregnancyCourse;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import androidx.navigation.fragment.NavHostFragment;

public class ActivityMain extends ActivityBase implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.my_nav_host_fragment);
        if (navHostFragment != null) {
            navHostFragment.getNavController().addOnDestinationChangedListener((controller, destination, arguments) -> Logger.d("screen name=" + destination.getLabel()));
        }
        MobileAds.initialize(getApplicationContext(), initializationStatus -> Logger.d("status=" + initializationStatus));
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        Logger.d("");
        FragBase currentFrag = getCurrentFrag();
        if (keyCode == KeyEvent.KEYCODE_BACK && currentFrag instanceof FragPregnancyCourse) {
            boolean result =  ((FragPregnancyCourse) currentFrag).checkToGoBackWebView();
            if (result) {
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    public void onClick(View v) {
        Logger.d("");
    }

}
