package com.thfamily18.pregnancymonitor.data.db.entities;

import com.thfamily18.pregnancymonitor.data.db.DatabaseConstant;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = DatabaseConstant.TABLE_PREGNANCY_COURSE)
public class PregnancyCourse {
    @PrimaryKey
    @ColumnInfo(name = DatabaseConstant.COLUMN_WEEK_NUMBER)
    @NonNull
    private int mWeekNumber;
    @ColumnInfo(name = DatabaseConstant.COLUMN_MONTH_NUMBER)
    private int mMonthNumber;
    @ColumnInfo(name = DatabaseConstant.COLUMN_CONTENT)
    private String mContent;

    public int getWeekNumber() {
        return mWeekNumber;
    }

    public void setWeekNumber(int weekNumber) {
        mWeekNumber = weekNumber;
    }

    public int getMonthNumber() {
        return mMonthNumber;
    }

    public void setMonthNumber(int monthNumber) {
        mMonthNumber = monthNumber;
    }

    @NonNull
    public String getContent() {
        return mContent;
    }

    public void setContent(@NonNull String content) {
        mContent = content;
    }

    public PregnancyCourse() {

    }

    @Ignore
    public PregnancyCourse(int weekNumber, int monthNumber, @NonNull String content) {
        mWeekNumber = weekNumber;
        mMonthNumber = monthNumber;
        mContent = content;
    }
}
