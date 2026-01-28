package com.thfamily18.pregnancymonitor.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.databinding.ObservableBoolean;

import com.thfamily18.pregnancymonitor.data.model.RepeatMode;
import com.thfamily18.pregnancymonitor.data.model.ShuffleMode;
import com.thfamily18.pregnancymonitor.data.model.SongInfo;

import java.util.ArrayList;
import java.util.List;

public class MusicPlayerViewModel extends BaseViewModel {
    private List<SongInfo> mSongInfos;
    private RepeatMode mCurrentRepeatMode;
    private ShuffleMode mCurrentShuffleMode;
    private ObservableBoolean mIsPlayerAreaShowing;
    private int mCurrentPosPlayed;

    public MusicPlayerViewModel(@NonNull Application application) {
        super(application);
    }

    public List<SongInfo> getSongInfos() {
        if (mSongInfos == null) {
            mSongInfos = new ArrayList<>();
        }
        return mSongInfos;
    }

    public void setSongInfos(List<SongInfo> songInfos) {
        this.mSongInfos = songInfos;
    }

    public RepeatMode getCurrentRepeatMode() {
        return mCurrentRepeatMode;
    }

    public void setCurrentRepeatMode(RepeatMode mCurrentRepeatMode) {
        this.mCurrentRepeatMode = mCurrentRepeatMode;
    }

    public ShuffleMode getCurrentShuffleMode() {
        return mCurrentShuffleMode;
    }

    public void setCurrentShuffleMode(ShuffleMode mCurrentShuffleMode) {
        this.mCurrentShuffleMode = mCurrentShuffleMode;
    }

    public ObservableBoolean getPlayerAreaShowingStatus() {
        if (mIsPlayerAreaShowing == null) {
            mIsPlayerAreaShowing = new ObservableBoolean(false);
        }
        return mIsPlayerAreaShowing;
    }

    /**
     * Current position is played in song list
     * @return
     */
    public int getCurrentPosPlayed() {
        return mCurrentPosPlayed;
    }

    public void setCurrentPosPlayed(int mCurrentPosPlayed) {
        this.mCurrentPosPlayed = mCurrentPosPlayed;
    }
}
