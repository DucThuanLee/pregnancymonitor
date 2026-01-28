package com.thfamily18.pregnancymonitor.data.db.daos;

import com.thfamily18.pregnancymonitor.data.db.DatabaseConstant;
import com.thfamily18.pregnancymonitor.data.db.entities.BirthTerm;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface BirthTermDao {
    //@Query("SELECT * FROM " + DatabaseConstant.TABLE_BIRTH_TERM + " WHERE " + DatabaseConstant.COLUMN_ID_PREGNANCY + " = :idPregnancy")
    @Query("SELECT * FROM Birth_Term WHERE id_pregnancy = :idPregnancy")
    LiveData<BirthTerm> getBirthTerm(int idPregnancy);
    @Insert
    long insertBirthTerm(BirthTerm birthTerm);
    @Update
    int updateBirthTerm(BirthTerm birthTerm);
}
