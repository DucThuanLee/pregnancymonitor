package com.thfamily18.pregnancymonitor.data.db.entities;

import com.thfamily18.pregnancymonitor.data.db.DatabaseConstant;

import androidx.annotation.NonNull;
import androidx.databinding.ObservableBoolean;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = DatabaseConstant.TABLE_PREGNANCIES)
public class Pregnancy {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = DatabaseConstant.COLUMN_ID)
    private int mId;
    @ColumnInfo(name = DatabaseConstant.COLUMN_NAME)
    @NonNull
    private String mName;
    @Ignore
    private ObservableBoolean mIsShowBtnOptions = new ObservableBoolean(false);

    public int getId() {
        return mId;
    }

    public void setId(int id) {
        mId = id;
    }

    @NonNull
    public String getName() {
        return mName;
    }

    public void setName(@NonNull String name) {
        mName = name;
    }

    @Ignore
    public ObservableBoolean getIsShowBtnOptions() {
        return mIsShowBtnOptions;
    }


    public Pregnancy() {

    }

    @Ignore
    public Pregnancy(@NonNull String name) {
        mName = name;
    }
}
