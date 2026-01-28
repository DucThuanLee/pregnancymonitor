package com.thfamily18.pregnancymonitor.controler.alarm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.VibrationEffect;
import android.os.Vibrator;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.ui.activities.ActivityMain;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import com.thfamily18.pregnancymonitor.utilities.Utils;

import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;

public class AppointmentAlarmService extends Service {
    private MediaPlayer mMediaPlayer;
    private Vibrator mVibrator;
    private NotificationManager mNotificationManager;
    private MyBinder mBinder = new MyBinder();

    @Override
    public void onCreate() {
        super.onCreate();
        Logger.d("");
        mVibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        mNotificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        createNotificationChannel();
        startForegroundServiceCondition();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Logger.d("");
        if (intent == null) {
            Logger.d("intent == null");
            return START_NOT_STICKY;
        }
        String action = intent.getAction();
        if (action == null) {
            Logger.d("action == null");
            return START_NOT_STICKY;
        }
        Logger.d("action=" + action);
        if (action.equals(Constants.ACTION_REMIND_APPOINTMENT)) {
            Serializable serializable = intent.getSerializableExtra(Constants.ALARM_TIME);
            String appointmentTime = intent.getStringExtra(Constants.APPOINTMENT_TIME);
            if (serializable instanceof Date) {
                Logger.d("serializable instanceof Date");
                if (Utils.isValidAppointmentTime((Date) serializable)) {
                    Logger.d("valid");
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime((Date) serializable);
                    showNotification(appointmentTime);
                    playSound();
                    startVibration();
                }
            }
        } else if (action.equals(Constants.ACTION_NOTIFICATION_CANCEL_CLICK)) {
            // cancel notification
            stopSound();
            stopVibration();
            cancelNotification();
            // stop service
            stopSelf();
        }

        return START_NOT_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        Logger.d("");
        return mBinder;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Logger.d("");
        releasePlayer();
    }

    public class MyBinder extends Binder {
       public AppointmentAlarmService getService() {
            return AppointmentAlarmService.this;
        }
    }
    private void createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Logger.d("createNotificationChannel");
            String id = getString(R.string.chanel_id);
            String name = getString(R.string.chanel_name);
            String description = getString(R.string.chanel_description);
            int importance = NotificationManager.IMPORTANCE_HIGH;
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
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, getString(R.string.chanel_id))
                    .setSmallIcon(R.mipmap.ic_launcher_round)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setCategory(Notification.CATEGORY_SERVICE);
            startForeground(Constants.NOTIFICATION_START_FOREGROUND_ID, builder.build());
        }

    }
    private void showNotification(String time) {
        if (mNotificationManager == null) {
            Logger.d("mNotificationManager == null");
            return;
        }
        if (time == null) {
            Logger.d("time == null");
            return;
        }
        Logger.d("time=" + time);
        // start activity
        Intent intentStartActivity = new Intent(this, ActivityMain.class);
        PendingIntent pendingIntentStartActivity = PendingIntent.getActivity(this, Constants.NOTIFICATION_CLICK_REQUEST_CODE, intentStartActivity, PendingIntent.FLAG_UPDATE_CURRENT);
        // start this service to cancel
        Intent intentCancel = new Intent(this, AppointmentAlarmService.class);
        intentCancel.setAction(Constants.ACTION_NOTIFICATION_CANCEL_CLICK);
        PendingIntent pendingIntentCancel;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            pendingIntentCancel = PendingIntent.getForegroundService(this, Constants.NOTIFICATION_CLICK_CANCEL_REQUEST_CODE, intentCancel, PendingIntent.FLAG_UPDATE_CURRENT);
        } else {
            pendingIntentCancel = PendingIntent.getService(this, Constants.NOTIFICATION_CLICK_CANCEL_REQUEST_CODE, intentCancel, PendingIntent.FLAG_UPDATE_CURRENT);
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, getString(R.string.chanel_id))
                .setSmallIcon(R.mipmap.ic_launcher_round)
                .setContentTitle(getResources().getString(R.string.txt_attention))
                .setContentText(String.format(getResources().getString(R.string.txt_remind_appointment), time))
                .setContentIntent(pendingIntentStartActivity)
                .setVibrate(new long[Notification.DEFAULT_VIBRATE])
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(Notification.CATEGORY_ALARM)
                .addAction(R.drawable.ic_date_range_black_36dp, getResources().getString(R.string.btn_cancel), pendingIntentCancel);
        //startForeground(NOTIFICATION_ID, builder.build());
        mNotificationManager.notify(Constants.NOTIFICATION_APPOINTMENT_ID, builder.build());

    }

    private void cancelNotification() {
        Logger.d("");
        if (mNotificationManager == null) {
            Logger.d("mNotificationManager == null");
            return;
        }
        mNotificationManager.cancel(Constants.NOTIFICATION_APPOINTMENT_ID);
    }

    private void playSound() {
        Logger.d("");
        if (mMediaPlayer == null) {
            mMediaPlayer = MediaPlayer.create(this, R.raw.emotional);
        }
        mMediaPlayer.start();
        mMediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                Logger.d("");
                // stop service
                stopSelf();
            }
        });

    }

    private void stopSound() {
        Logger.d("");
        if (mMediaPlayer != null) {
            mMediaPlayer.stop();
        }
    }

    private void releasePlayer() {
        Logger.d("");
        if (mMediaPlayer != null) {
            mMediaPlayer.release();
            mMediaPlayer = null;
        }
    }

    private void startVibration() {
        Logger.d("");
        if (mVibrator != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mVibrator.vibrate(VibrationEffect.createOneShot(Constants.VIBRATION_DURATION, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                mVibrator.vibrate(Constants.VIBRATION_DURATION);
            }
        }
    }

    private void stopVibration() {
        Logger.d("");
        if (mVibrator != null) {
            mVibrator.cancel();
        }
    }
}
