package com.thfamily18.pregnancymonitor.data.db.entities;

import com.thfamily18.pregnancymonitor.data.db.DatabaseConstant;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.Insert;
import androidx.room.PrimaryKey;

import static androidx.room.ForeignKey.CASCADE;

@Entity(tableName = DatabaseConstant.TABLE_BIRTH_TERM,
        foreignKeys = @ForeignKey(entity = Pregnancy.class,
                parentColumns = DatabaseConstant.COLUMN_ID, childColumns = DatabaseConstant.COLUMN_ID_PREGNANCY, onDelete = CASCADE),
        indices = {@Index(DatabaseConstant.COLUMN_ID_PREGNANCY)})
public class BirthTerm {
    // time in millisecond
    @PrimaryKey
    @ColumnInfo(name = DatabaseConstant.COLUMN_ID)
    @NonNull
    private String mId;
    // format DD.MM.YYYY
    @ColumnInfo(name = DatabaseConstant.COLUMN_BIRTH_TERM)
    @NonNull
    private String mBirthTerm;
    @ColumnInfo(name = DatabaseConstant.COLUMN_LAST_PERIOD)
    private String mLastPeriod;
    @ColumnInfo(name = DatabaseConstant.COLUMN_ID_PREGNANCY)
    private int mIdPregnancy;

    @NonNull
    public String getId() {
        return mId;
    }

    public void setId(@NonNull String mId) {
        this.mId = mId;
    }

    @NonNull
    public String getBirthTerm() {
        return mBirthTerm;
    }

    public void setBirthTerm(@NonNull String mBirthTerm) {
        this.mBirthTerm = mBirthTerm;
    }

    public String getLastPeriod() {
        return mLastPeriod;
    }

    public void setLastPeriod(String mLastPeriod) {
        this.mLastPeriod = mLastPeriod;
    }

    public int getIdPregnancy() {
        return mIdPregnancy;
    }

    public void setIdPregnancy(int mIdPregnancy) {
        this.mIdPregnancy = mIdPregnancy;
    }

    public BirthTerm() {

    }

    @Ignore
    public BirthTerm(@NonNull String id, @NonNull String birthTerm, String lastPeriod, int idPregnancy) {
        mId = id;
        mBirthTerm = birthTerm;
        mLastPeriod = lastPeriod;
        mIdPregnancy = idPregnancy;
    }
}
