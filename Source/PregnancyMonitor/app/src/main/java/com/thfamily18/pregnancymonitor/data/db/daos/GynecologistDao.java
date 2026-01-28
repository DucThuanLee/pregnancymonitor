package com.thfamily18.pregnancymonitor.data.db.daos;

import com.thfamily18.pregnancymonitor.data.db.DatabaseConstant;
import com.thfamily18.pregnancymonitor.data.db.entities.Gynecologist;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface GynecologistDao {
   /* @Query("SELECT * FROM  " + DatabaseConstant.TABLE_GYNECOLOGISTS + " WHERE " + DatabaseConstant.COLUMN_ID_PREGNANCY + " = :idPregnancy")*/
   @Query("SELECT * FROM  Gynecologists WHERE id_pregnancy = :idPregnancy")
 LiveData<Gynecologist> getGynecologistInfo(int idPregnancy);
    @Insert
    long insertGynecologist(Gynecologist gynecologistEntity);
    @Update
    int updateGynecologist(Gynecologist gynecologistEntity);
}
