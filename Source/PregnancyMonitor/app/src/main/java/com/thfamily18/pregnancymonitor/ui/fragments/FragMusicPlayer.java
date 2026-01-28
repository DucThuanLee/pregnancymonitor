package com.thfamily18.pregnancymonitor.ui.fragments;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProviders;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.DividerItemDecoration;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.controler.musicplayer.MusicPlayerService;
import com.thfamily18.pregnancymonitor.controler.pref.PrefManager;
import com.thfamily18.pregnancymonitor.data.model.RepeatMode;
import com.thfamily18.pregnancymonitor.data.model.ShuffleMode;
import com.thfamily18.pregnancymonitor.data.model.SongInfo;
import com.thfamily18.pregnancymonitor.databinding.FragMusicPlayerBinding;
import com.thfamily18.pregnancymonitor.ui.adapters.SongAdapter;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogBase;
import com.thfamily18.pregnancymonitor.ui.dialogs.FragDialogTimer;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import com.thfamily18.pregnancymonitor.utilities.Utils;
import com.thfamily18.pregnancymonitor.viewmodels.MusicPlayerViewModel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class FragMusicPlayer extends FragBase implements SongAdapter.OnSongItemClickListener {
    private FragMusicPlayerBinding mBinding;
    private MusicPlayerViewModel mSongListViewModel;
    private SongAdapter mAdapter;
    private MusicPlayerService mMusicPlayerService;
    private Handler mMusicPlayerHandler;
    private Runnable mMusicPlayerRunnable;

    private ServiceConnection mMusicPlayerServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            Logger.d("onServiceConnected");
            mMusicPlayerService = ((MusicPlayerService.MpBinder) service).getService();
            mMusicPlayerService.setSongInfos(mSongListViewModel.getSongInfos());
            mMusicPlayerService.setShuffleMode(mSongListViewModel.getCurrentShuffleMode());
            mMusicPlayerService.setRepeatMode(mSongListViewModel.getCurrentRepeatMode());
            if (mMusicPlayerService.getMediaPlayer() != null) {
                mSongListViewModel.getPlayerAreaShowingStatus().set(true);
            }
            updateUIPlayPause(mMusicPlayerService.isPlaying());
            // check to update text color on song list
            if (mMusicPlayerService.getCurrentSongPos() !=  Constants.DEFAULT_INT_VALUE && mSongListViewModel.getSongInfos().size() != 0) {
                mSongListViewModel.getSongInfos().get(mMusicPlayerService.getCurrentSongPos()).getPlayingOrPause().set(true);
                mBinding.rvSongs.scrollToPosition(mMusicPlayerService.getCurrentSongPos());
            }
            updateUIByStartPlayingSong();
            if (mMusicPlayerService.getMediaPlayer() != null) {
                startLoopUpdateUI();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            Logger.d("onServiceDisconnected");
            mMusicPlayerService = null;
        }
    };

    private BroadcastReceiver mStatusMusicPlayerReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Logger.d("action=" + action);
            if (Constants.ACTION_BROADCAST_MUSIC_PLAYER.equals(action)) {
                boolean isPrepared = intent.getBooleanExtra(Constants.EXTRA_NAME_PREPARED, false);
                boolean isCompleted = intent.getBooleanExtra(Constants.EXTRA_NAME_COMPLETED, false);
                boolean isClickPlayPause = intent.getBooleanExtra(Constants.EXTRA_NAME_NOTIFICATION_CLICK_PLAY_PAUSE, false);
                boolean isClickPrev = intent.getBooleanExtra(Constants.EXTRA_NAME_NOTIFICATION_CLICK_PREV, false);
                boolean isClickNext = intent.getBooleanExtra(Constants.EXTRA_NAME_NOTIFICATION_CLICK_NEXT, false);
                boolean isClickCancel = intent.getBooleanExtra(Constants.EXTRA_NAME_NOTIFICATION_CLICK_CANCEL, false);
                boolean isCompletedUpdateNewPos = intent.getBooleanExtra(Constants.EXTRA_NAME_COMPLETED_UPDATE_NEW_SONG_POSITION, false);
                boolean isCompletedTimer = intent.getBooleanExtra(Constants.EXTRA_NAME_COMPLETED_UPDATE_TIMER, false);
                boolean isCountDownTimer = intent.getBooleanExtra(Constants.EXTRA_NAME_TIMER_COUNT_DOWN, false);
                Logger.d("isPrepared=" + isPrepared + ", isCompleted=" + isCompleted + ", isClickPlayPause=" + isClickPlayPause +
                        ", isClickPrev=" + isClickPrev + ", isClickNext=" + isClickNext + ", isClickCancel=" + isClickCancel +
                        ", isCompletedUpdateNewPos=" + isCompletedUpdateNewPos + ", isCompletedTimer=" + isCompletedTimer +
                        ", isCountDownTimer=" + isCountDownTimer);
                if (isPrepared) {
                    mSongListViewModel.getPlayerAreaShowingStatus().set(true);
                    updateUIPlayPause(true);
                    updateUIByStartPlayingSong();
                    stopLoopUpdateUI();
                    startLoopUpdateUI();

                } else if (isCompleted) {
                    updateUIPlayPause(false);
                    // reset start time umd progress of seekbar
                    mBinding.tvStartTime.setText(getResources().getString(R.string.default_time_value));
                    mBinding.seekBarMP.setProgress(0);
                    stopLoopUpdateUI();
                } else if (isClickPlayPause) {
                    if (mMusicPlayerService != null) {
                        updateUIPlayPause(mMusicPlayerService.isPlaying());
                        if (mMusicPlayerService.isPlaying()) {
                            // pause to play
                            startLoopUpdateUI();
                        } else {
                            // play to pause
                            stopLoopUpdateUI();
                        }
                    }
                } else if (isClickPrev || isClickNext) {

                } else if (isClickCancel) {
                    mSongListViewModel.getPlayerAreaShowingStatus().set(false);
                    mActivity.onBackPressed();
                } else if (isCompletedUpdateNewPos) {
                    // update to mark highlight for current song und un-mark for prev song
                    updateHighlight();
                } else if (isCompletedTimer) {
                    mBinding.ibTimer.setImageResource(R.drawable.ic_timer_off_white_24dp);
                    upUITimerDialogWhenCountDown();
                    if (mMusicPlayerService != null) {
                        updateUIPlayPause(false);
                       stopLoopUpdateUI();
                    }
                } else if (isCountDownTimer) {
                    upUITimerDialogWhenCountDown();
                }
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        mBinding = FragMusicPlayerBinding.inflate(inflater, container, false);
        initView();
        registerMusicPlayerReceiver();
        return mBinding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        startMusicPlayerService();
        bindMusicPlayerService();
        startLoopUpdateUI();
    }

    @Override
    public void onStop() {
        super.onStop();
        unbindMusicPlayerService();
        stopLoopUpdateUI();
        if (mMusicPlayerService != null && mMusicPlayerService.getMediaPlayer() == null) {
            stopMusicPlayerService();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unregisterMusicPlayerReceiver();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected void initView() {
        // init object
        mMusicPlayerHandler = new Handler(Looper.getMainLooper());
        // init view model
        mSongListViewModel = ViewModelProviders.of(this).get(MusicPlayerViewModel.class);

        // read value from pref manager
        int repeatModeInt = mPrefManager.getInt(PrefManager.KEY_PREF_REPEAT_MODE);
        int shuffleModeInt = mPrefManager.getInt(PrefManager.KEY_PREF_SHUFFLE_MODE);
        // set mode to view model
        RepeatMode currentRepeatMode = RepeatMode.REPEAT_ALL;
        ShuffleMode currentShuffleMode = ShuffleMode.SHUFFLE_NONE;
        if (repeatModeInt != PrefManager.DEF_INT) {
            currentRepeatMode = RepeatMode.values()[repeatModeInt];
        }
        if (shuffleModeInt != PrefManager.DEF_INT) {
            currentShuffleMode = ShuffleMode.values()[shuffleModeInt];
        }
        mSongListViewModel.setCurrentRepeatMode(currentRepeatMode);
        mSongListViewModel.setCurrentShuffleMode(currentShuffleMode);
        // set listener to binding
        mBinding.seekBarMP.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mBinding.setOnClickListener(this);
        mBinding.setIsPlayerAreaShowing(mSongListViewModel.getPlayerAreaShowingStatus());
        mAdapter = new SongAdapter(mActivity, this);
        mBinding.rvSongs.setAdapter(mAdapter);
        mBinding.rvSongs.addItemDecoration(new DividerItemDecoration(mActivity, DividerItemDecoration.VERTICAL));
        if (mSongListViewModel.getSongInfos().size() == 0) {
            // read from json file
            Gson gson = new Gson();
            try {
                List<SongInfo> songInfoList = gson.fromJson(new BufferedReader(new InputStreamReader(mActivity.getAssets().open(Constants.MUSIC_FILE_DIR))),
                        new TypeToken<List<SongInfo>>(){}.getType());
                if (songInfoList != null) {
                    Logger.d("songInfoList=" + songInfoList.size());
                    Collections.sort(songInfoList, new SortSong());
                    mSongListViewModel.setSongInfos(songInfoList);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        mAdapter.updateSongList(mSongListViewModel.getSongInfos());
        // update ui
        initUIMusicPlayer();
        if (mPrefManager.getBoolean(PrefManager.KEY_PREF_TIMER_ON_OFF, false)) {
            mBinding.ibTimer.setImageResource(R.drawable.ic_timer_on_white_24dp);
        } else {
            mBinding.ibTimer.setImageResource(R.drawable.ic_timer_off_white_24dp);
        }
        //loadInterstitialAds();
        loadBannerAds(mBinding.includeBanner.addViewBanner);
    }

    @Override
    public void onClick(View v) {
        Logger.d("");
        switch (v.getId()) {
            case R.id.ibPlayPause:
                playOrPauseSong();
                break;
            case R.id.ibNext:
                playNextSong();
                break;
            case R.id.ibPrev:
                playPrevSong();
                break;
            case R.id.ibRepeatMode:
                setRepeatMode();
                break;
            case R.id.ibShuffleMode:
                setShuffleMode();
                break;
            case R.id.ibTimer:
                mActivity.showDialog(new FragDialogBase.IOnDialogListener() {
                    @Override
                    public void onClick(int id, Object data) {
                        mActivity.dismissDialog();
                        FragBase currentFrag = mActivity.getCurrentFrag();
                        if (currentFrag instanceof FragMusicPlayer) {
                            switch (id) {
                                case R.id.btnOK:
                                    if (mPrefManager.getBoolean(PrefManager.KEY_PREF_TIMER_ON_OFF, false)) {
                                        mBinding.ibTimer.setImageResource(R.drawable.ic_timer_on_white_24dp);
                                        // start count down
                                        startCountdown();
                                    } else {
                                        mBinding.ibTimer.setImageResource(R.drawable.ic_timer_off_white_24dp);
                                        // cancel count down
                                        cancelCountDown();
                                    }
                                    break;
                                case R.id.btnCancel:
                                    if (!mPrefManager.getBoolean(PrefManager.KEY_PREF_TIMER_ON_OFF, false)) {
                                        mBinding.ibTimer.setImageResource(R.drawable.ic_timer_off_white_24dp);
                                        // cancel count down
                                        cancelCountDown();
                                    }
                                    break;
                                default:
                                    break;
                            }
                        }
                    }
                }, R.string.dialog_title_msg_timer, R.string.dialog_title_msg_timer);
                break;
            default:
                break;
        }
    }

    @Override
    public void onSongClick(SongInfo songInfo, int position) {
        Logger.d("position=" + position);
        if (mMusicPlayerService != null) {
            if (mMusicPlayerService.startMusicPlayer(position)) {
                // update to mark highlight for current song
                //songInfo.getPlayingOrPause().set(true);
            }
        }
    }

    private SeekBar.OnSeekBarChangeListener mSeekBarChangeListener = new SeekBar.OnSeekBarChangeListener() {

        @Override
        public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
            //Logger.d("");
            //
        }

        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {
            Logger.d("");
        }

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) {
            Logger.d("");
            // update player
            if (mMusicPlayerService != null && mMusicPlayerService.getMediaPlayer() != null) {
                mMusicPlayerService.updateCurrentPosPlayer(seekBar.getProgress());
                // update start time
                mBinding.tvStartTime.setText(Utils.convertToTime(mMusicPlayerService.getMediaPlayer().getCurrentPosition()));
            }
        }
    };

    private static class SortSong implements Comparator<SongInfo> {

        @Override
        public int compare(SongInfo o1, SongInfo o2) {
            return o1.getTitle().compareTo(o2.getTitle());
        }
    }

    /**
     * Start music player service
     */
    private void startMusicPlayerService() {
        Intent startIntent = new Intent(mActivity, MusicPlayerService.class);
        startIntent.setAction(Constants.ACTION_MUSIC_PLAYER_SERVICE);
        ContextCompat.startForegroundService(mActivity, startIntent);
    }

    /**
     * Bind to music player service
     */
    private void bindMusicPlayerService() {
        Intent bindIntent = new Intent(mActivity, MusicPlayerService.class);
        bindIntent.setAction(Constants.ACTION_MUSIC_PLAYER_SERVICE);
        mActivity.bindService(bindIntent, mMusicPlayerServiceConnection, Context.BIND_AUTO_CREATE);
    }

    /**
     * Unbind to music player service
     */
    private void unbindMusicPlayerService() {
        mActivity.unbindService(mMusicPlayerServiceConnection);
    }

    /**
     * Stop music player service
     */
    private void stopMusicPlayerService() {
        Intent stopIntent = new Intent(mActivity, MusicPlayerService.class);
        stopIntent.setAction(Constants.ACTION_MUSIC_PLAYER_SERVICE);
        mActivity.stopService(stopIntent);
    }

    /**
     * Register music player receiver
     */
    private void registerMusicPlayerReceiver() {
        IntentFilter filter = new IntentFilter(Constants.ACTION_BROADCAST_MUSIC_PLAYER);
        LocalBroadcastManager.getInstance(mActivity).registerReceiver(mStatusMusicPlayerReceiver, filter);
    }

    /**
     * unregister music player receiver
     */
    private void unregisterMusicPlayerReceiver() {
        LocalBroadcastManager.getInstance(mActivity).unregisterReceiver(mStatusMusicPlayerReceiver);
    }

    /**
     * Init UI when onCreateView() is called
     */
    private void initUIMusicPlayer() {
        // reset start time, end time
        mBinding.tvStartTime.setText(getResources().getString(R.string.default_time_value));
        mBinding.tvEndTime.setText(getResources().getString(R.string.default_time_value));
        // update seek bar
        mBinding.seekBarMP.setProgress(0);
        // set max when start playback
        //mBinding.seekBarMP.setMax();
        // update shuffle mode icon
        if (mSongListViewModel.getCurrentShuffleMode() == ShuffleMode.SHUFFLE) {
            mBinding.ibShuffleMode.setImageResource(R.drawable.ic_shuffle_enable_24dp);
        } else {
            mBinding.ibShuffleMode.setImageResource(R.drawable.ic_shuffle_none_24dp);
        }
        // update repeat mode
        switch (mSongListViewModel.getCurrentRepeatMode()) {
            case REPEAT_ALL:
                mBinding.ibRepeatMode.setImageResource(R.drawable.ic_repeat_all_enable_24dp);
                break;
            case REPEAT_ONE:
                mBinding.ibRepeatMode.setImageResource(R.drawable.ic_repeat_one_enable_24dp);
                break;
            default:
                mBinding.ibRepeatMode.setImageResource(R.drawable.ic_repeat_none_24dp);
                break;
        }
    }

    /**
     * Update play/pause icon by status
     * @param isPlaying
     */
    private void updateUIPlayPause(boolean isPlaying) {
        if (isPlaying) {
             mBinding.ibPlayPause.setImageResource(R.drawable.ic_pause_white_48dp);
        } else {
            mBinding.ibPlayPause.setImageResource(R.drawable.ic_play_arrow_white_48dp);
        }
    }

    /**
     * PLay or pause current song when click play/pause button
     */
    private void playOrPauseSong() {
        if (mMusicPlayerService != null) {
            Logger.d("mMusicPlayerService != null");
            if (mMusicPlayerService.isPlaying()) {
                // play to pause
                mBinding.ibPlayPause.setImageResource(R.drawable.ic_play_arrow_white_48dp);
                mMusicPlayerService.pauseMusicPlayer();
                stopLoopUpdateUI();
            } else {
                // pause to play
                if (mMusicPlayerService.resumeMusicPlayer()) {
                    mBinding.ibPlayPause.setImageResource(R.drawable.ic_pause_white_48dp);
                    startLoopUpdateUI();
                }
            }

        }
    }

    /**
     * Play next song when click next button
     */
    private void playNextSong() {
        if (mMusicPlayerService != null) {
            mMusicPlayerService.playNextSong(true);
        }
    }

    /**
     * Play prev song when click prev button
     */
    private void playPrevSong() {
        if (mMusicPlayerService != null) {
            mMusicPlayerService.playPrevSong();
        }
    }

    /**
     * set shuffle mode when shuffle icon is clicked
     */
    private void setShuffleMode() {
        ShuffleMode currentMode = mSongListViewModel.getCurrentShuffleMode();
        if (currentMode == ShuffleMode.SHUFFLE) {
            mSongListViewModel.setCurrentShuffleMode(ShuffleMode.SHUFFLE_NONE);
            mBinding.ibShuffleMode.setImageResource(R.drawable.ic_shuffle_none_24dp);
        } else {
            mSongListViewModel.setCurrentShuffleMode(ShuffleMode.SHUFFLE);
            mBinding.ibShuffleMode.setImageResource(R.drawable.ic_shuffle_enable_24dp);
        }
        if (mMusicPlayerService != null) {
            mMusicPlayerService.setShuffleMode(mSongListViewModel.getCurrentShuffleMode());
        }
        mPrefManager.putInt(PrefManager.KEY_PREF_SHUFFLE_MODE, mSongListViewModel.getCurrentShuffleMode().ordinal());
    }

    /**
     * Set repeat mode when repeat icon is clicked
     */
    private void setRepeatMode() {
        RepeatMode currentMode = mSongListViewModel.getCurrentRepeatMode();
        switch (currentMode) {
            case REPEAT_ALL:
                // all -> one
                mSongListViewModel.setCurrentRepeatMode(RepeatMode.REPEAT_ONE);
                mBinding.ibRepeatMode.setImageResource(R.drawable.ic_repeat_one_enable_24dp);
                break;
            case REPEAT_ONE:
                // one -> none
                mSongListViewModel.setCurrentRepeatMode(RepeatMode.REPEAT_NONE);
                mBinding.ibRepeatMode.setImageResource(R.drawable.ic_repeat_none_24dp);
                break;
            default:
                // none -> all
                mSongListViewModel.setCurrentRepeatMode(RepeatMode.REPEAT_ALL);
                mBinding.ibRepeatMode.setImageResource(R.drawable.ic_repeat_all_enable_24dp);
                break;
        }
        if (mMusicPlayerService != null) {
            mMusicPlayerService.setRepeatMode(mSongListViewModel.getCurrentRepeatMode());
        }
        mPrefManager.putInt(PrefManager.KEY_PREF_REPEAT_MODE, mSongListViewModel.getCurrentRepeatMode().ordinal());
    }

    /**
     * Update highlight for songs on Song list
     */
    private void updateHighlight() {
        if (mMusicPlayerService != null) {
            int currentPos = mMusicPlayerService.getCurrentSongPos();
            int prevPos = mMusicPlayerService.getPrefSongPos();
            Logger.d("prevPos=" + prevPos + ", currentPos=" + currentPos);
            if (currentPos > Constants.DEFAULT_INT_VALUE && currentPos < mSongListViewModel.getSongInfos().size()) {
                Logger.d("update current color");
                // highlight current song
                mSongListViewModel.getSongInfos().get(currentPos).getPlayingOrPause().set(true);
            }
            if (prevPos != currentPos && prevPos > Constants.DEFAULT_INT_VALUE && prevPos < mSongListViewModel.getSongInfos().size()) {
                Logger.d("update prev color");
                // un-highlight prev song
                mSongListViewModel.getSongInfos().get(prevPos).getPlayingOrPause().set(false);
            }
        }
    }

    /**
     * Update start time, end, time, max value for seekbar
     */
    private void updateUIByStartPlayingSong() {
        // set max for seek bar und end time
        if (mMusicPlayerService != null && mMusicPlayerService.getCurrentSongPos() != Constants.DEFAULT_INT_VALUE
                && mMusicPlayerService.getMediaPlayer() != null) {
            Logger.d("update");
            mBinding.tvStartTime.setText(Utils.convertToTime(mMusicPlayerService.getMediaPlayer().getCurrentPosition()));
            mBinding.tvEndTime.setText(mSongListViewModel.getSongInfos().get(mMusicPlayerService.getCurrentSongPos()).getDuration());
            mBinding.seekBarMP.setMax(mMusicPlayerService.getMediaPlayer().getDuration());
        }
    }

    /**
     * Start update UI after each one second
     */
    private void startLoopUpdateUI() {
        if (mMusicPlayerService == null || mMusicPlayerService.getMediaPlayer() == null) {
            return;
        }
        Logger.d("");
        if (mMusicPlayerHandler == null) {
            mMusicPlayerHandler = new Handler(Looper.getMainLooper());
        }
        if (mMusicPlayerRunnable == null) {
            mMusicPlayerRunnable = new Runnable() {
                @Override
                public void run() {
                    startLoopUpdateUI();
                }
            };
        };
        // update UI
        int currentPosPlayer = mMusicPlayerService.getMediaPlayer().getCurrentPosition();
        mBinding.tvStartTime.setText(Utils.convertToTime(currentPosPlayer));
        mBinding.seekBarMP.setProgress(currentPosPlayer);
        mMusicPlayerHandler.postDelayed(mMusicPlayerRunnable, 1000);
    }

    private void stopLoopUpdateUI() {
        if (mMusicPlayerHandler != null && mMusicPlayerRunnable != null) {
            mMusicPlayerHandler.removeCallbacks(mMusicPlayerRunnable);
        }
    }

    @Override
    public int getFragId() {
        return R.id.fragMusicPlayer;
    }

    public void startCountdown() {
        if (mMusicPlayerService != null) {
            mMusicPlayerService.startCountDown();
        }
    }

    public void cancelCountDown() {
        if (mMusicPlayerService != null) {
            mMusicPlayerService.cancelCountDown();
        }
    }

    /**
     * Only update when count down and timer dialog is showing
     */
    private void upUITimerDialogWhenCountDown() {
        // get current Dialog
        FragDialogBase currentDialog = mActivity.getCurrentDialog();
        if (currentDialog != null && currentDialog.isVisible() && currentDialog.getIdMsg() == R.string.dialog_title_msg_timer) {
            ((FragDialogTimer) currentDialog).updateUITimerWhenCountDown();
        }
    }
}
