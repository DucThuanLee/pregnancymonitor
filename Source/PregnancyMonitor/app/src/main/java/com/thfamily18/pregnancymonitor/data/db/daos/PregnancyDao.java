package com.thfamily18.pregnancymonitor.data.db.daos;

import com.thfamily18.pregnancymonitor.data.db.DatabaseConstant;
import com.thfamily18.pregnancymonitor.data.db.entities.Pregnancy;

import java.util.List;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface PregnancyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertPregnancy(Pregnancy pregnancy);
    @Query("SELECT * FROM " + DatabaseConstant.TABLE_PREGNANCIES)
    LiveData<List<Pregnancy>> getAllPregnancies();

    @Delete
    int deletePregnancy(Pregnancy pregnancy);

    @Update
    int updatePregnancy(Pregnancy pregnancy);
}
