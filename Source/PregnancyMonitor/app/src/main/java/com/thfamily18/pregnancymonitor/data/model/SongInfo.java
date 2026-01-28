package com.thfamily18.pregnancymonitor.data.model;

import androidx.databinding.ObservableBoolean;

import com.google.gson.annotations.SerializedName;

public class SongInfo {
    @SerializedName("title")
    private String mTitle;
    @SerializedName("artist")
    private String mArtist;
    @SerializedName("file_name")
    private String mFileName;
    @SerializedName("duration")
    private String mDuration;
    // this item is playing or pause
    private ObservableBoolean mIsPlayingOrPause = new ObservableBoolean(false);

    public String getTitle() {
        return mTitle;
    }

    public void setTitle(String mTitle) {
        this.mTitle = mTitle;
    }

    public String getArtist() {
        return mArtist;
    }

    public void setArtist(String mArtist) {
        this.mArtist = mArtist;
    }

    public String getFileName() {
        return mFileName;
    }

    public void setFileName(String mFileName) {
        this.mFileName = mFileName;
    }

    public String getDuration() {
        return mDuration;
    }

    public void setDuration(String mDuration) {
        this.mDuration = mDuration;
    }

    public ObservableBoolean getPlayingOrPause() {
        return mIsPlayingOrPause;
    }

}
