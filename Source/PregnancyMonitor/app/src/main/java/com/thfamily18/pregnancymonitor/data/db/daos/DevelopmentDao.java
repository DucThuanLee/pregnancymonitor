package com.thfamily18.pregnancymonitor.data.db.daos;

import com.thfamily18.pregnancymonitor.data.db.DatabaseConstant;
import com.thfamily18.pregnancymonitor.data.db.entities.Development;

import java.util.List;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface DevelopmentDao {
    @Insert
    long[] insertDevelopments(List<Development> developmentEntities);

    //@Query("SELECT * FROM " + DatabaseConstant.TABLE_DEVELOPMENT + " WHERE " + DatabaseConstant.COLUMN_ID + " = :week")
    @Query("SELECT * FROM Development WHERE week_number = :week")
    LiveData<Development> getDevelopmentByWeek(int week);
}
