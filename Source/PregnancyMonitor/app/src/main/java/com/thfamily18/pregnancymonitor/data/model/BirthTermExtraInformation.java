package com.thfamily18.pregnancymonitor.data.model;

public class BirthTermExtraInformation {
    private String mBirthTermRangePredict;
    private int mTrimester;
    private int mMonthOfPregnancy;
    private int mWeekOfPregnancy;
    private String mPregnancyTime;
    private int mDistanceCurrentToBirthTerm;

    public BirthTermExtraInformation() {

    }

    public BirthTermExtraInformation(String birthTermRangePredict, int trimester, int monthOfPregnancy, int weekOfPregnancy, String pregnancyTime,
                                     int distanceCurrentToBirthTerm) {
        mBirthTermRangePredict = birthTermRangePredict;
        mTrimester = trimester;
        mMonthOfPregnancy = monthOfPregnancy;
        mWeekOfPregnancy = weekOfPregnancy;
        mPregnancyTime = pregnancyTime;
        mDistanceCurrentToBirthTerm = distanceCurrentToBirthTerm;
    }

    public String getBirthTermRangePredict() {
        return mBirthTermRangePredict;
    }

    public void setBirthTermRangePredict(String mBirthTermRangePredict) {
        this.mBirthTermRangePredict = mBirthTermRangePredict;
    }

    public int getTrimester() {
        return mTrimester;
    }

    public void setTrimester(int mTrimester) {
        this.mTrimester = mTrimester;
    }

    public int getMonthOfPregnancy() {
        return mMonthOfPregnancy;
    }

    public void setMonthOfPregnancy(int mMonthOfPregnancy) {
        this.mMonthOfPregnancy = mMonthOfPregnancy;
    }

    public int getWeekOfPregnancy() {
        return mWeekOfPregnancy;
    }

    public void setWeekOfPregnancy(int mWeekOfPregnancy) {
        this.mWeekOfPregnancy = mWeekOfPregnancy;
    }

    public String getPregnancyTime() {
        return mPregnancyTime;
    }

    public void setPregnancyTime(String mPregnancyTime) {
        this.mPregnancyTime = mPregnancyTime;
    }

    public int getDistanceCurrentToBirthTerm() {
        return mDistanceCurrentToBirthTerm;
    }

    public void setDistanceCurrentToBirthTerm(int mDistanceCurrentToBirthTerm) {
        this.mDistanceCurrentToBirthTerm = mDistanceCurrentToBirthTerm;
    }
}
