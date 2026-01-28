package com.thfamily18.pregnancymonitor.controler.alarm;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.thfamily18.pregnancymonitor.data.db.entities.Appointment;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import java.util.Calendar;

public class AppointmentAlarmManager {
    private Context mContext;
    private AlarmManager mAlarmMgr;
    private PendingIntent mAlarmIntent;

    public AppointmentAlarmManager(Context context) {
        mContext = context;
        mAlarmMgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    }

    /**
     * Set alarm with time
     * @param appointmentTime hh:mm
     * @param alarmCalender
     */
    private void setAlarm(String appointmentTime, Calendar alarmCalender, int requestCode) {
        if (mContext == null || mAlarmMgr == null) {
            Logger.d("mContext == null || mAlarmMgr == null");
            return;
        }
        Logger.d("hour=" + alarmCalender.get(Calendar.HOUR_OF_DAY) + ", min=" + alarmCalender.get(Calendar.MINUTE));
        Intent intent = new Intent(mContext, AppointmentAlarmService.class);
        intent.setAction(Constants.ACTION_REMIND_APPOINTMENT);
        intent.putExtra(Constants.APPOINTMENT_TIME, appointmentTime);
        intent.putExtra(Constants.ALARM_TIME, alarmCalender.getTime());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mAlarmIntent = PendingIntent.getForegroundService(mContext, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        } else {
            mAlarmIntent = PendingIntent.getService(mContext, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        }
        //mAlarmMgr.setAlarmClock(new AlarmManager.AlarmClockInfo(alarmCalender.getTimeInMillis(), mAlarmIntent), mAlarmIntent);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            mAlarmMgr.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmCalender.getTimeInMillis(), mAlarmIntent);
        } else {
            mAlarmMgr.setExact(AlarmManager.RTC_WAKEUP, alarmCalender.getTimeInMillis(), mAlarmIntent);
        }
    }

    private void cancelAlarm(int requestCode) {
        if (mContext == null || mAlarmMgr == null) {
            Logger.d("mContext == null || mAlarmMgr == null");
            return;
        }
        Intent intent = new Intent(mContext, AppointmentAlarmService.class);
        intent.setAction(Constants.ACTION_REMIND_APPOINTMENT);
        PendingIntent pendingIntent;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            pendingIntent = PendingIntent.getForegroundService(mContext, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        } else {
            pendingIntent = PendingIntent.getService(mContext, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        }
        if (pendingIntent != null) {
            Logger.d("pendingIntent != null");
            mAlarmMgr.cancel(pendingIntent);
        }
}

    public void setAppointmentAlarm(Appointment appointment) {
        Logger.d("");
        if (appointment == null) {
            Logger.d("appointment == null");
            return;
        }
        int year = 0;
        int month = 0;
        int dayOfMonth = 0;
        int hour = 0;
        int min = 0;
        String[] dates = appointment.getDate().split(Constants.REGEX_DOT);
        Logger.d("length date=" + dates.length);
        if (dates.length == 3) {
            dayOfMonth = Integer.valueOf(dates[0]);
            month = Integer.valueOf(dates[1]);
            year = Integer.valueOf(dates[2]);
        }
        String[] times = appointment.getTime().split(Constants.REGEX_DASH);
        Logger.d("length time=" + times.length);
        if (times.length == 2) {
            hour = Integer.valueOf(times[0]);
            min = Integer.valueOf(times[1]);
        }
        Logger.d("year=" + year + ", month=" + month + ", dayOfMonth=" + dayOfMonth + ", hour=" +
                hour + ", min=" + min);
        long requestCode = Long.valueOf(appointment.getId());
        int requestCode1 = (int) requestCode;
        int requestCode2 = requestCode1 + 1;
        Logger.d("requestCode1=" + requestCode1 + ", requestCode2=" + requestCode2);
        // before 60 minute
        Calendar c1 = Calendar.getInstance();
        c1.set(Calendar.YEAR, year);
        c1.set(Calendar.MONTH, month - 1);
        c1.set(Calendar.DAY_OF_MONTH, dayOfMonth);
        c1.set(Calendar.HOUR_OF_DAY, hour - 1);
        c1.set(Calendar.MINUTE, min);
        setAlarm(appointment.getTime(), c1, requestCode1);

        // before 30 minute
//        Calendar c2 = Calendar.getInstance();
//        c2.set(Calendar.YEAR, year);
//        c2.set(Calendar.MONTH, month - 1);
//        c2.set(Calendar.DAY_OF_MONTH, dayOfMonth);
//        if (min >= 30) {
//            c2.set(Calendar.HOUR_OF_DAY, hour);
//            c2.set(Calendar.MINUTE, min - 30);
//        } else {
//            c2.set(Calendar.HOUR_OF_DAY, hour - 1);
//            c2.set(Calendar.MINUTE, 60 - 30 + min);
//        }
//        setAlarm(appointment.getTime(), c2, requestCode2);
    }

    public void updateAppointmentAlarm(Appointment appointment) {
        cancelAppointmentAlarm(appointment);
        setAppointmentAlarm(appointment);
    }

    public void cancelAppointmentAlarm(Appointment appointment) {
        Logger.d("");
        if (appointment == null) {
            Logger.d("appointment == null");
            return;
        }
        long requestCode = Long.valueOf(appointment.getId());
        int requestCode1 = (int) requestCode;
        //int requestCode2 = requestCode1 + 1;
        //Logger.d("requestCode1=" + requestCode1 + ", requestCode2=" + requestCode2);
        cancelAlarm(requestCode1);
        //cancelAlarm(requestCode2);
    }
}
