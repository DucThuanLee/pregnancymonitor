package com.thfamily18.pregnancymonitor.viewmodels;

import android.app.Application;
import android.os.AsyncTask;

import com.thfamily18.pregnancymonitor.data.db.entities.Appointment;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

public class AppointmentViewModel extends BaseViewModel {

    public AppointmentViewModel(@NonNull Application application) {
        super(application);
    }

    public void insertAppointment(Appointment appointment) {
        mAppRepository.insertAppointment(appointment);
    }

    public void updateAppointment(Appointment appointment) {
        mAppRepository.updateAppointment(appointment);
    }

    public void deleteAppointment(Appointment appointment) {
        mAppRepository.deleteAppointment(appointment);
    }

    public LiveData<List<Appointment>> getAppointments(int idPregnancy) {
        return mAppRepository.getAppointments(idPregnancy);
    }

    public LiveData<Appointment> getAppointment(int idPregnancy, String date, String time) {
        return mAppRepository.getAppointment(idPregnancy, date, time);
    }
}
