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
 * This table always has one record.
 */
@Entity(tableName = DatabaseConstant.TABLE_GYNECOLOGISTS,
        foreignKeys = @ForeignKey(entity = Pregnancy.class,
        parentColumns = DatabaseConstant.COLUMN_ID, childColumns = DatabaseConstant.COLUMN_ID_PREGNANCY, onDelete = CASCADE),
        indices = {@Index(DatabaseConstant.COLUMN_ID_PREGNANCY)})
public class Gynecologist {
    @PrimaryKey
    @ColumnInfo(name = DatabaseConstant.COLUMN_ID)
    @NonNull
    // current time in millisecond
    private String mId;
    @ColumnInfo(name = DatabaseConstant.COLUMN_NAME)
    @NonNull
    private String mName;
    @ColumnInfo(name = DatabaseConstant.COLUMN_ADDRESS)
    @NonNull
    private String mAddress;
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
    public String getAddress() {
        return mAddress;
    }

    public void setAddress(@NonNull String address) {
        mAddress = address;
    }

    public int getIdPregnancy() {
        return mIdPregnancy;
    }

    public void setIdPregnancy(int idPregnancy) {
        mIdPregnancy = idPregnancy;
    }

    public Gynecologist() {

    }

    @Ignore
    public Gynecologist(@NonNull String id, @NonNull String name, @NonNull String address, int idPregnancy) {
        mId = id;
        mName = name;
        mAddress = address;
        mIdPregnancy = idPregnancy;
    }

    @NonNull
    @Override
    public String toString() {
        return "[name=" + mName + ", address=" + mAddress + "]";
    }
}
