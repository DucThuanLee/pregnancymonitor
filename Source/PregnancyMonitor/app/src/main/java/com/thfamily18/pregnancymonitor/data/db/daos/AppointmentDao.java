package com.thfamily18.pregnancymonitor.data.db.daos;

import com.thfamily18.pregnancymonitor.data.db.entities.Appointment;

import java.util.List;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface AppointmentDao {
    @Query("SELECT * FROM Appointments WHERE id_pregnancy = :idPregnancy")
    LiveData<List<Appointment>> getAppointments(int idPregnancy);

    @Query("SELECT * FROM Appointments WHERE id_pregnancy = :idPregnancy AND date = :date AND time = :time")
    LiveData<Appointment> getAppointment(int idPregnancy, String date, String time);
    @Insert
    long insertAppointment(Appointment appointment);
    @Update
    int updateAppointment(Appointment appointment);
    @Delete
    int deleteAppointment(Appointment appointment);
}
