package com.thfamily18.pregnancymonitor.data.db.entities;

import com.google.gson.annotations.SerializedName;
import com.thfamily18.pregnancymonitor.data.db.DatabaseConstant;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = DatabaseConstant.TABLE_DEVELOPMENT)
public class Development {
    @PrimaryKey
    @ColumnInfo(name = DatabaseConstant.COLUMN_WEEK_NUMBER)
    @NonNull
    @SerializedName("week")
    private int mWeekNumber;
    @ColumnInfo(name = DatabaseConstant.COLUMN_CONTENT)
    @NonNull
    @SerializedName("development")
    private String mDevelopmentContent;
    @ColumnInfo(name = DatabaseConstant.COLUMN_LENGTH)
    @SerializedName("length")
    private double mLength;
    @ColumnInfo(name = DatabaseConstant.COLUMN_WEIGHT)
    @SerializedName("weight")
    private double mWeight;

    public int getWeekNumber() {
        return mWeekNumber;
    }

    public void setWeekNumber(int weekNumber) {
        mWeekNumber = weekNumber;
    }

    @NonNull
    public String getDevelopmentContent() {
        return mDevelopmentContent;
    }

    public void setDevelopmentContent(@NonNull String developmentContent) {
        mDevelopmentContent = developmentContent;
    }

    public double getLength() {
        return mLength;
    }

    public void setLength(double length) {
        mLength = length;
    }

    public double getWeight() {
        return mWeight;
    }

    public void setWeight(double weight) {
        mWeight = weight;
    }

    public Development() {

    }

    @Ignore
    public Development(int weekNumber, @NonNull String developmentContent, float length, float weight) {
        mWeekNumber = weekNumber;
        mDevelopmentContent = developmentContent;
        mLength = length;
        mWeight = weight;
    }
}
