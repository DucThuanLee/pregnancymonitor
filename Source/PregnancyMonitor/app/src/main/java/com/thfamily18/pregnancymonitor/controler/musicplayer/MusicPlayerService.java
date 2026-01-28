package com.thfamily18.pregnancymonitor.controler.musicplayer;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.graphics.BitmapFactory;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.IBinder;
import android.os.PowerManager;
import android.widget.RemoteViews;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.controler.pref.PrefManager;
import com.thfamily18.pregnancymonitor.data.model.RepeatMode;
import com.thfamily18.pregnancymonitor.data.model.ShuffleMode;
import com.thfamily18.pregnancymonitor.data.model.SongInfo;
import com.thfamily18.pregnancymonitor.ui.activities.ActivityMain;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MusicPlayerService extends Service implements MediaPlayer.OnPreparedListener, MediaPlayer.OnErrorListener,
        MediaPlayer.OnCompletionListener, AudioManager.OnAudioFocusChangeListener {

    private IBinder mMpBinder = new MpBinder();
    private NotificationManager mNotificationManager;
    private MediaPlayer mMediaPlayer;
    private AudioManager mAudioManager;
    private AudioAttributes mAudioAttributes;
    private AudioFocusRequest mAudioFocusRequest;
    private List<SongInfo> mSongInfos;
    private int mCurrentSongPos = Constants.DEFAULT_INT_VALUE;
    private int mPrefSongPos = Constants.DEFAULT_INT_VALUE;
    private RemoteViews mNotificationViews;
    private Notification mNotification;
    private ShuffleMode mCurrentShuffleMode = ShuffleMode.SHUFFLE_NONE;
    private RepeatMode mCurrentRepeatMode = RepeatMode.REPEAT_NONE;
    private PrefManager mPrefManager;
    private CountDownTimer mCountDownTimer;
    private boolean mIsEnablePlayWhenLostFocus = false;

    @Override
    public void onCreate() {
        super.onCreate();
        Logger.d("");
        mNotificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        mAudioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        mPrefManager = new PrefManager(getApplicationContext());
        createNotificationChannel();
        startForegroundServiceCondition();
        mSongInfos = new ArrayList<>();
        // get shuffle mode and repeat mode
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Logger.d("");
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            Logger.d("action=" + action);
            switch (action) {
                case Constants.NOTIFICATION_EVENT_CLICK_PLAY_PAUSE:
                    updateUINotificationByClickingPlayPause();
                    sendBroadcastMusicPlayer(Constants.EXTRA_NAME_NOTIFICATION_CLICK_PLAY_PAUSE);
                    break;
                case Constants.NOTIFICATION_EVENT_CLICK_NEXT:
                    playNextSong(true);
                    sendBroadcastMusicPlayer(Constants.EXTRA_NAME_NOTIFICATION_CLICK_NEXT);
                    break;
                case Constants.NOTIFICATION_EVENT_CLICK_PREV:
                    playPrevSong();
                    sendBroadcastMusicPlayer(Constants.EXTRA_NAME_NOTIFICATION_CLICK_PREV);
                    break;
                case Constants.NOTIFICATION_EVENT_CLICK_CANCEL:
                    cancelNotification();
                    releaseMusicPlayer();
                    sendBroadcastMusicPlayer(Constants.EXTRA_NAME_NOTIFICATION_CLICK_CANCEL);
                    //stopForeground(true);
                    stopSelf();
                    break;
                default:
                    // do nothing
                    break;
            }
        }
        return START_NOT_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        Logger.d("");
        return mMpBinder;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Logger.d("");
        abandonAudioFocus();
        releaseMusicPlayer();
        // reset timer
        resetTimer();
    }

    /**
     * Called when the media file is ready for playback.
     *
     * @param mp the MediaPlayer that is ready for playback
     */
    @Override
    public void onPrepared(MediaPlayer mp) {
        Logger.d("");
        int resultGainFocus = requestAudioFocus();
        Logger.d("resultGainFocus=" + resultGainFocus);
        if (resultGainFocus == AudioManager.AUDIOFOCUS_GAIN) {
            mp.start();
            sendBroadcastMusicPlayer(Constants.EXTRA_NAME_PREPARED);
            showNotification();
        }
    }

    /**
     * Called to indicate an error
     * @param mp
     * @param what
     * @param extra
     * @return
     */
    @Override
    public boolean onError(MediaPlayer mp, int what, int extra) {
        Logger.d("");
        return false;
    }

    /**
     * Called when the end of a media source is reached during playback.
     *
     * @param mp the MediaPlayer that reached the end of the file
     */
    @Override
    public void onCompletion(MediaPlayer mp) {
        Logger.d("");
        sendBroadcastMusicPlayer(Constants.EXTRA_NAME_COMPLETED);
        // play next song
        playNextSong(false);
    }

    /**
     * Called on the listener to notify it the audio focus for this listener has been changed.
     * The focusChange value indicates whether the focus was gained,
     * whether the focus was lost, and whether that loss is transient, or whether the new focus
     * holder will hold it for an unknown amount of time.
     * When losing focus, listeners can use the focus change information to decide what
     * behavior to adopt when losing focus. A music player could for instance elect to lower
     * the volume of its music stream (duck) for transient focus losses, and pause otherwise.
     *
     * @param focusChange the type of focus change, one of {@link AudioManager#AUDIOFOCUS_GAIN},
     *                    {@link AudioManager#AUDIOFOCUS_LOSS}, {@link AudioManager#AUDIOFOCUS_LOSS_TRANSIENT}
     *                    and {@link AudioManager#AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK}.
     */
    @Override
    public void onAudioFocusChange(int focusChange) {
        Logger.d("focusChange=" + focusChange);
        switch (focusChange) {
            case AudioManager.AUDIOFOCUS_GAIN:
            case AudioManager.AUDIOFOCUS_GAIN_TRANSIENT:
            case AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK:
                if (mIsEnablePlayWhenLostFocus) {
                    resumeMusicPlayer();
                    // send broad to update UI
                    sendBroadcastMusicPlayer(Constants.EXTRA_NAME_NOTIFICATION_CLICK_PLAY_PAUSE);
                    mIsEnablePlayWhenLostFocus = false;
                }
                break;
            case AudioManager.AUDIOFOCUS_LOSS:
            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                mIsEnablePlayWhenLostFocus = isPlaying();
                pauseMusicPlayer();
                // send broad to update UI
                sendBroadcastMusicPlayer(Constants.EXTRA_NAME_NOTIFICATION_CLICK_PLAY_PAUSE);
                break;
            default:
                // do nothing
                break;
        }
    }

    public class MpBinder extends Binder {
        public MusicPlayerService getService() {
            return MusicPlayerService.this;
        }
    }

    private void createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Logger.d("createNotificationChannel");
            String id = getString(R.string.chanel_id_music_player);
            String name = getString(R.string.chanel_name_music_player);
            String description = getString(R.string.chanel_description_music_player);
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(id, name, importance);
            channel.setDescription(description);
            // Register the channel with the system; you can't change the importance
            // or other notification behaviors after this
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void startForegroundServiceCondition() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Logger.d("");
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, getString(R.string.chanel_id_music_player))
                    .setSmallIcon(R.mipmap.ic_launcher_round)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setCategory(Notification.CATEGORY_SERVICE);
            startForeground(Constants.NOTIFICATION_START_FOREGROUND_ID_MUSIC_PLAYER, builder.build());
        }

    }

    public boolean startMusicPlayer(int position) {
        if (mSongInfos.size() == 0) {
            Logger.d("mSongInfos.size() == 0");
            return false;
        }
        updateSongPosition(position);
        return startMusicPlayer();
    }

    public boolean startMusicPlayer() {
        if (mSongInfos.size() == 0 || mCurrentSongPos == -1) {
            Logger.d("mSongInfos.size() == 0 || mCurrentSongPos == -1");
            return false;
        }
        releaseMusicPlayer();
        try {
            SongInfo songInfo = mSongInfos.get(mCurrentSongPos);
            mMediaPlayer = new MediaPlayer();
            mMediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
            mMediaPlayer.setOnPreparedListener(this);
            mMediaPlayer.setOnErrorListener(this);
            mMediaPlayer.setOnCompletionListener(this);
            mMediaPlayer.setWakeMode(getApplicationContext(), PowerManager.PARTIAL_WAKE_LOCK);
            AssetFileDescriptor descriptor = getAssets().openFd(Constants.MUSIC_ASSERT_FOLDER_NAME + songInfo.getFileName());
            mMediaPlayer.setDataSource(descriptor.getFileDescriptor(), descriptor.getStartOffset(), descriptor.getLength());
            mMediaPlayer.prepareAsync();
        } catch (IOException | IndexOutOfBoundsException exception) {
            exception.printStackTrace();
            if (mMediaPlayer != null) {
                mMediaPlayer = null;
            }
            return false;
        }
        return true;
    }

    public void pauseMusicPlayer() {
        if (mMediaPlayer != null && mMediaPlayer.isPlaying()) {
            mMediaPlayer.pause();
            // update notification
            updateUINotificationByPlayPauseStatus(false);

        }
    }

    public boolean resumeMusicPlayer() {
        if (mMediaPlayer != null && !mMediaPlayer.isPlaying()) {
            if (requestAudioFocus() == AudioManager.AUDIOFOCUS_GAIN) {
                mMediaPlayer.start();
                // update notification
                updateUINotificationByPlayPauseStatus(true);
                Logger.d("resumeMusicPlayer=true");
                return true;
            }
        }
        Logger.d("resumeMusicPlayer=false");
        return false;
    }

    /**
     * user click next button (manual) or auto next song
     * @param isManual
     */
    public void playNextSong(boolean isManual) {
        if (mSongInfos.size() == 0) {
            Logger.d("mSongInfos.size() == 0");
            return;
        }
        if (isManual) {
            if (mCurrentShuffleMode == ShuffleMode.SHUFFLE_NONE) {
                startMusicPlayer(calculateCurrentPos(true));
            } else {
                // ran dom
                startMusicPlayer(calculateCurrentPosRandom());
            }
        } else {
            // auto play
            switch (mCurrentRepeatMode) {
                case REPEAT_ALL:
                    if (mCurrentShuffleMode == ShuffleMode.SHUFFLE_NONE) {
                        startMusicPlayer(calculateCurrentPos(true));
                    } else {
                        // ran dom
                        startMusicPlayer(calculateCurrentPosRandom());
                    }
                    break;
                case REPEAT_ONE:
                    // play with current song
                    startMusicPlayer();
                    break;
                case REPEAT_NONE:
                    break;
                default:
                    // do nothing
                    break;
            }
        }
    }

    /**
     * Calcuate position when there is a request to play next song
     * @return
     */
    private int calculateCurrentPos(boolean isNext) {
        int currentPos = mCurrentSongPos;
        if (currentPos > 0 && currentPos < mSongInfos.size() - 1) {
            if (isNext) {
                currentPos++;
            } else {
                // prev
                currentPos--;
            }
        } else if (currentPos == 0) {
            if (isNext) {
                currentPos++;
            } else {
                currentPos = mSongInfos.size() - 1;
            }
        } else if (currentPos == (mSongInfos.size() - 1)) {
            if (isNext) {
                currentPos = 0;
            } else {
                currentPos = mSongInfos.size() - 2;
            }
        } else {
            // do nothing
        }
        return currentPos;
    }

    /**
     * Calcuate position random when there is a request to play next song
     * @return
     */
    private int calculateCurrentPosRandom() {
        Random rd = new Random();
        // range: 0 -> size  - 1
        return rd.nextInt(mSongInfos.size());
    }

    /**
     * Only have mode manual
     */
    public void playPrevSong() {
        if (mSongInfos.size() == 0) {
            Logger.d("mSongInfos.size() == 0");
            return;
        }
        if (mCurrentShuffleMode == ShuffleMode.SHUFFLE_NONE) {
            startMusicPlayer(calculateCurrentPos(false));
        } else {
            // ran dom
            startMusicPlayer(calculateCurrentPosRandom());
        }
    }

    public void releaseMusicPlayer() {
        if (mMediaPlayer != null) {
            mMediaPlayer.release();
            mMediaPlayer = null;
        }
    }


    /**
     * Check is playing or not
     * @return
     */
    public boolean isPlaying() {
        return mMediaPlayer != null && mMediaPlayer.isPlaying();
    }

    public void setSongInfos(List<SongInfo> songInfos) {
        if (songInfos == null) {
            Logger.d("songInfos == null");
            return;
        }
        mSongInfos.clear();
        mSongInfos.addAll(songInfos);
    }

    /**
     * Notify to Music player screen (when onPrepared(), onCompleted() of MediaPlayer)
     * @param extraName
     */
    private void sendBroadcastMusicPlayer(String extraName) {
        if (extraName == null || extraName.isEmpty()) {
            Logger.d("extraName == null || extraName.isEmpty()");
            return;
        }
        Logger.d("send local broadcast with extra name=" + extraName);
        Intent localIntent =
                new Intent(Constants.ACTION_BROADCAST_MUSIC_PLAYER);
        localIntent.putExtra(extraName, true);
        LocalBroadcastManager.getInstance(this).sendBroadcast(localIntent);
    }

    private void showNotification() {
        if (mNotificationManager == null) {
            Logger.d("mNotificationManager == null");
            return;
        }
        if (mSongInfos.size() == 0 || mCurrentSongPos == Constants.DEFAULT_INT_VALUE) {
            Logger.d("mSongInfos.size() == 0 || mCurrentSongPos == Constants.DEFAULT_INT_VALUE");
            return;
        }
        try {
            SongInfo songInfo = mSongInfos.get(mCurrentSongPos);
            // set content for view
            mNotificationViews = new RemoteViews(getPackageName(), R.layout.music_notification);
            mNotificationViews.setTextViewText(R.id.tvNotificationTitle, songInfo.getTitle());
            mNotificationViews.setTextViewText(R.id.tvNotificationArtist, songInfo.getArtist());
            // intent for play play action
            int flag = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                flag = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE;
            }
            Intent playPauseIntent = new Intent(getApplicationContext(), MusicPlayerService.class);
            playPauseIntent.setAction(Constants.NOTIFICATION_EVENT_CLICK_PLAY_PAUSE);
            PendingIntent playPausePendingIntent = PendingIntent.getService(getApplicationContext(), Constants.NOTIFICATION_EVENT_CLICK_MUSIC_PLAYER_REQUEST_CODE,
                    playPauseIntent, flag);
            // intent for  pre playback action
            Intent preIntent = new Intent(getApplicationContext(), MusicPlayerService.class);
            preIntent.setAction(Constants.NOTIFICATION_EVENT_CLICK_PREV);
            PendingIntent prePendingIntent = PendingIntent.getService(getApplicationContext(), Constants.NOTIFICATION_EVENT_CLICK_MUSIC_PLAYER_REQUEST_CODE,
                    preIntent, flag);
            // intent for next playback action
            Intent nextIntent = new Intent(getApplicationContext(), MusicPlayerService.class);
            nextIntent.setAction(Constants.NOTIFICATION_EVENT_CLICK_NEXT);
            PendingIntent nextPendingIntent = PendingIntent.getService(getApplicationContext(), Constants.NOTIFICATION_EVENT_CLICK_MUSIC_PLAYER_REQUEST_CODE,
                    nextIntent, flag);
            // intent for cancel notification playback action
            Intent cancelIntent = new Intent(getApplicationContext(), MusicPlayerService.class);
            cancelIntent.setAction(Constants.NOTIFICATION_EVENT_CLICK_CANCEL);
            PendingIntent cancelPendingIntent = PendingIntent.getService(getApplicationContext(), Constants.NOTIFICATION_EVENT_CLICK_MUSIC_PLAYER_REQUEST_CODE,
                    cancelIntent, flag);

            mNotificationViews.setOnClickPendingIntent(R.id.ibNotificationPlayPause, playPausePendingIntent);
            mNotificationViews.setOnClickPendingIntent(R.id.ibNotificationPrev, prePendingIntent);
            mNotificationViews.setOnClickPendingIntent(R.id.ibNotificationNext, nextPendingIntent);
            mNotificationViews.setOnClickPendingIntent(R.id.ibNotificationCancel, cancelPendingIntent);
            // start activity
            Intent intentStartActivity = new Intent(this, ActivityMain.class);
            PendingIntent pendingIntentStartActivity = PendingIntent.getActivity(this, Constants.NOTIFICATION_CLICK_REQUEST_CODE, intentStartActivity, flag);
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, getString(R.string.chanel_id_music_player))
                    .setSmallIcon(R.mipmap.ic_launcher_round)
                    .setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher_background))
                    .setStyle(new NotificationCompat.DecoratedCustomViewStyle())
                    .setCustomContentView(mNotificationViews)
                    .setContentIntent(pendingIntentStartActivity)
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                 /*   .setColor(ContextCompat.getColor(this, R.color.colorBgMusicPlayer))
                    .setColorized(true)*/
                    .setCategory(NotificationCompat.CATEGORY_SERVICE);
            //startForeground(NOTIFICATION_ID, builder.build());
            mNotification = builder.build();
            mNotificationManager.notify(Constants.NOTIFICATION_START_FOREGROUND_ID_MUSIC_PLAYER, mNotification);
        } catch (IndexOutOfBoundsException e) {
            e.printStackTrace();
        }
    }


    private void cancelNotification() {
        Logger.d("");
        if (mNotificationManager == null) {
            Logger.d("mNotificationManager == null");
            return;
        }
        mNotificationManager.cancel(Constants.NOTIFICATION_START_FOREGROUND_ID_MUSIC_PLAYER);
        mNotificationViews = null;
        mNotification = null;
    }

    private void updateUINotificationByClickingPlayPause() {
        if (mMediaPlayer != null) {
            if (mMediaPlayer.isPlaying()) {
                // playing -> pause
                pauseMusicPlayer();
                //updateUINotificationByPlayPauseStatus(false);
            } else {
                // pause -> playing
                resumeMusicPlayer();
                //updateUINotificationByPlayPauseStatus(true);
            }
        }
    }

    private void updateUINotificationByPlayPauseStatus(boolean isPlaying) {
        if (mNotificationViews != null && mNotificationManager != null) {
            if (isPlaying) {
                mNotificationViews.setImageViewResource(R.id.ibNotificationPlayPause, R.drawable.ic_pause_black_36dp);
            } else {
                mNotificationViews.setImageViewResource(R.id.ibNotificationPlayPause, R.drawable.ic_play_arrow_black_36dp);
            }
            mNotificationManager.notify(Constants.NOTIFICATION_START_FOREGROUND_ID_MUSIC_PLAYER, mNotification);
        }
    }

    public void setShuffleMode(ShuffleMode shuffleMode) {
        if (shuffleMode != null) {
            this.mCurrentShuffleMode = shuffleMode;
        }
    }

    public void setRepeatMode(RepeatMode repeatMode) {
        if (repeatMode != null) {
            this.mCurrentRepeatMode = repeatMode;
        }
    }

    public int getCurrentSongPos() {
        return mCurrentSongPos;
    }

    public int getPrefSongPos() {
        return mPrefSongPos;
    }

    private void updateSongPosition(int newPos) {
        if (newPos == Constants.DEFAULT_INT_VALUE) {
            return;
        }
        mPrefSongPos = mCurrentSongPos;
        mCurrentSongPos = newPos;
        Logger.d("mPrefSongPos=" + mPrefSongPos + ", mCurrentSongPos=" + mCurrentSongPos);
        sendBroadcastMusicPlayer(Constants.EXTRA_NAME_COMPLETED_UPDATE_NEW_SONG_POSITION);
    }

    public MediaPlayer getMediaPlayer() {
        return mMediaPlayer;
    }

    /**
     * Update current pos of player when user changes seekbar
     */
    public void updateCurrentPosPlayer(int pos) {
        if (mMediaPlayer != null) {
            mMediaPlayer.seekTo(pos);
        }
    }

    private int requestAudioFocus() {
        if (mAudioAttributes == null) {
            mAudioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build();
        }
        int result;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (mAudioFocusRequest == null) {
                mAudioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                        .setAudioAttributes(mAudioAttributes)
                        .setAcceptsDelayedFocusGain(true)
                        /*.setWillPauseWhenDucked(true)*/
                        .setOnAudioFocusChangeListener(this)
                        .build();
            }
            result = mAudioManager.requestAudioFocus(mAudioFocusRequest);
        } else {
            result = mAudioManager.requestAudioFocus(this, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        }
        Logger.d("result=" + result);
        return result;
    }

    private void abandonAudioFocus() {
        if (mAudioManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && mAudioFocusRequest != null) {
                mAudioManager.abandonAudioFocusRequest(mAudioFocusRequest);
            } else {
                mAudioManager.abandonAudioFocus(this);
            }
        }
    }

    public void startCountDown() {
        cancelCountDown();
        Logger.d("Thread=" + Thread.currentThread().getName());
       int minutes = mPrefManager.getInt(PrefManager.KEY_PREF_TIMER_REMAIN_MINUTES);
       if (minutes == Constants.DEFAULT_INT_VALUE || minutes == 0) {
           Logger.d("minutes == Constants.DEFAULT_INT_VALUE || minutes == 0");
           return;
       }
       long millisInFuture = minutes * 60 * 1000;
       // 1 min
       long countDownInterval = 60 * 1000;
       Logger.d("millisInFuture=" + millisInFuture + ", countDownInterval=" + countDownInterval);
       mCountDownTimer = new CountDownTimer(millisInFuture, countDownInterval) {
           @Override
           public void onTick(long millisUntilFinished) {
               Logger.d("millisUntilFinished=" + millisUntilFinished);
               int remainMinutes = (int) (millisUntilFinished / (1000 * 60));
               Logger.d("minuted=" + remainMinutes);
               mPrefManager.putInt(PrefManager.KEY_PREF_TIMER_REMAIN_MINUTES, (int) (millisUntilFinished / (1000 * 60)));
               // send to update ui
               sendBroadcastMusicPlayer(Constants.EXTRA_NAME_TIMER_COUNT_DOWN);
           }

           @Override
           public void onFinish() {
               Logger.d("");
               // pause music player
               pauseMusicPlayer();
               // reset timer
               resetTimer();
               // send to update ui
               sendBroadcastMusicPlayer(Constants.EXTRA_NAME_COMPLETED_UPDATE_TIMER);
           }
       };
       mCountDownTimer.start();
    }

    public void cancelCountDown() {
        Logger.d("");
        if (mCountDownTimer != null) {
            mCountDownTimer.cancel();
            mCountDownTimer = null;
        }
    }

    private void resetTimer() {
        // off timer
        mPrefManager.putBoolean(PrefManager.KEY_PREF_TIMER_ON_OFF, false);
        // selected radio button
        mPrefManager.putInt(PrefManager.KEY_PREF_TIMER_SELECTED_RB, Constants.DEFAULT_INT_VALUE);
        // input minutes
        mPrefManager.putString(PrefManager.KEY_PREF_TIMER_INPUT_MINUTES_EDT, PrefManager.DEF_STRING);
        // reset remain time
        mPrefManager.putInt(PrefManager.KEY_PREF_TIMER_REMAIN_MINUTES, Constants.DEFAULT_INT_VALUE);
    }
}
