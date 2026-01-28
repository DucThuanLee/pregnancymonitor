package com.thfamily18.pregnancymonitor.data.db.entities;

import com.thfamily18.pregnancymonitor.data.db.DatabaseConstant;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import static androidx.room.ForeignKey.CASCADE;

@Entity(tableName = DatabaseConstant.TABLE_APPOINTMENTS,
        foreignKeys = @ForeignKey(entity = Pregnancy.class,
        parentColumns = DatabaseConstant.COLUMN_ID, childColumns = DatabaseConstant.COLUMN_ID_PREGNANCY, onDelete = CASCADE),
        indices = {@Index(DatabaseConstant.COLUMN_ID_PREGNANCY)}
)
public class Appointment {
    @PrimaryKey
    @ColumnInfo(name = DatabaseConstant.COLUMN_ID)
    @NonNull
    // current time in millisecond
    private String mId;
    @ColumnInfo(name = DatabaseConstant.COLUMN_DATE)
    @NonNull
    // DD.MM.YYYY
    private String mDate;
    @ColumnInfo(name = DatabaseConstant.COLUMN_TIME)
    @NonNull
    // hh:mm
    private String mTime;
    @ColumnInfo(name = DatabaseConstant.COLUMN_ID_PREGNANCY)
    private int mIdPregnancy;
    @Ignore
    private int mPositionInList;

    @NonNull
    public String getId() {
        return mId;
    }

    public void setId(@NonNull String id) {
        mId = id;
    }

    @NonNull
    public String getDate() {
        return mDate;
    }

    public void setDate(@NonNull String date) {
        mDate = date;
    }

    @NonNull
    public String getTime() {
        return mTime;
    }

    public void setTime(@NonNull String time) {
        mTime = time;
    }

    public int getIdPregnancy() {
        return mIdPregnancy;
    }

    public void setIdPregnancy(int idPregnancy) {
        mIdPregnancy = idPregnancy;
    }

    public void setPositionInList(int mPositionInList) {
        this.mPositionInList = mPositionInList;
    }

    public int getPositionInList() {
        return mPositionInList;
    }

    public Appointment() {

    }

    @Ignore
    public Appointment(@NonNull String id, @NonNull String date, @NonNull String time, int idPregnancy) {
        mId = id;
        mDate = date;
        mTime = time;
        mIdPregnancy = idPregnancy;
    }


    @NonNull
    @Override
    public String toString() {
        return "mId=" + mId + ", mDate=" + mDate + ", mTime=" + mTime + ", mIdPregnancy=" + mIdPregnancy;
    }
}
