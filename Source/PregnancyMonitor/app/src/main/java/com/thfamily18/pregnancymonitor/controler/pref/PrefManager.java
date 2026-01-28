package com.thfamily18.pregnancymonitor.controler.pref;

import android.content.Context;
import android.content.SharedPreferences;


public class PrefManager {
    public static final String PREF_NAME = "pref_pregnancy_monitor";
    public static final String DEF_STRING = null;
    public static final int DEF_INT = -1;
    private SharedPreferences mSharedPreferences;
    private SharedPreferences.Editor mEditor;
    // start key
    public static final String KEY_PREF_STORY_POS = "KEY_PREF_STORY_POS";
    public static final String KEY_PREF_STORY_TITLE = "KEY_PREF_STORY_TITLE";
    public static final String KEY_PREF_SHUFFLE_MODE = "KEY_PREF_SHUFFLE_MODE";
    public static final String KEY_PREF_REPEAT_MODE = "KEY_PREF_REPEAT_MODE";
    // for timer
    public static final String KEY_PREF_TIMER_ON_OFF = "KEY_PREF_TIMER_ON_OFF";
    public static final String KEY_PREF_TIMER_REMAIN_MINUTES = "KEY_PREF_TIMER_REMAIN_MINUTES";
    // radio button
    public static final String KEY_PREF_TIMER_SELECTED_RB = "KEY_PREF_TIMER_SELECTED_RB";
    public static final String KEY_PREF_TIMER_INPUT_MINUTES_EDT = "KEY_PREF_TIMER_INPUT_MINUTES_EDT";
    // for timer
    // end key

    public PrefManager(Context context) {
        mSharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void edit() {
        mEditor = mSharedPreferences.edit();
    }

    public void commit() {
        mEditor.commit();
        mEditor = null;
    }

    public void putString(String key, String value) {
        edit();
        mEditor.putString(key, value);
        commit();
    }

    public String getString(String key) {
        return mSharedPreferences.getString(key, DEF_STRING);
    }

    public void putInt(String key, int value) {
        edit();
        mEditor.putInt(key, value);
        commit();
    }

    public int getInt(String key) {
        return mSharedPreferences.getInt(key, DEF_INT);
    }

    public void putBoolean(String key, boolean value) {
        edit();
        mEditor.putBoolean(key, value);
        commit();
    }
    public boolean getBoolean(String key, boolean defaultValue) {
        return mSharedPreferences.getBoolean(key, defaultValue);
    }


}