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

/**
 * Have only one record in this table
 */
@Entity(tableName = DatabaseConstant.TABLE_BIRTH,
        foreignKeys = @ForeignKey(entity = Pregnancy.class,
        parentColumns = DatabaseConstant.COLUMN_ID, childColumns = DatabaseConstant.COLUMN_ID_PREGNANCY, onDelete = CASCADE),
        indices = {@Index(DatabaseConstant.COLUMN_ID_PREGNANCY)})
public class Birth {
    @PrimaryKey
    @ColumnInfo(name = DatabaseConstant.COLUMN_ID)
    @NonNull
    // current time in millisecond
    private String mId;
    @ColumnInfo(name = DatabaseConstant.COLUMN_NAME)
    @NonNull
    private String mName;
    @ColumnInfo(name = DatabaseConstant.COLUMN_DATE)
    @NonNull
    // DD.MM.YYYY
    private String mDate;
    @ColumnInfo(name = DatabaseConstant.COLUMN_TIME)
    @NonNull
    // hh:mm
    private String mTime;
    @ColumnInfo(name = DatabaseConstant.COLUMN_SIZE)
    private int mSize;
    @ColumnInfo(name = DatabaseConstant.COLUMN_WEIGHT)
    private int mWeight;
    @ColumnInfo(name = DatabaseConstant.COLUMN_ID_PREGNANCY)
    private int mIdPregnancy;

    @NonNull
    public String getId() {
        return mId;
    }

    public void setId(@NonNull String id) {
        mId = id;
    }

    @NonNull
    public String getName() {
        return mName;
    }

    public void setName(@NonNull String name) {
        mName = name;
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

    public int getSize() {
        return mSize;
    }

    public void setSize(int size) {
        mSize = size;
    }

    public int getWeight() {
        return mWeight;
    }

    public void setWeight(int weight) {
        mWeight = weight;
    }

    public int getIdPregnancy() {
        return mIdPregnancy;
    }

    public void setIdPregnancy(int idPregnancy) {
        mIdPregnancy = idPregnancy;
    }

    public Birth() {

    }

    @Ignore
    public Birth(@NonNull String id, @NonNull String name, @NonNull String date, @NonNull String time, int size, int weight, int idPregnancy) {
        mId = id;
        mName = name;
        mDate = date;
        mTime = time;
        mSize = size;
        mWeight = weight;
        mIdPregnancy = idPregnancy;
    }
}
