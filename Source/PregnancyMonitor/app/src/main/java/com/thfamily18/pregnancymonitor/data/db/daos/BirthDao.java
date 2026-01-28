package com.thfamily18.pregnancymonitor.data.db.daos;

import com.thfamily18.pregnancymonitor.data.db.entities.Birth;
import com.thfamily18.pregnancymonitor.data.db.entities.BirthTerm;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface BirthDao {
    @Query("SELECT * FROM Birth WHERE id_pregnancy = :idPregnancy")
    LiveData<Birth> getBirth(int idPregnancy);
    @Insert
    long insertBirth(Birth birth);
    @Update
    int updateBirth(Birth birth);
}
