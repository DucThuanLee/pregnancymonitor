package com.thfamily18.pregnancymonitor.utilities;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Pair;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.db.entities.BirthTerm;
import com.thfamily18.pregnancymonitor.data.db.entities.Pregnancy;
import com.thfamily18.pregnancymonitor.data.model.BirthTermExtraInformation;
import com.thfamily18.pregnancymonitor.data.model.TimeStatus;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.logging.SocketHandler;

public class Utils {
    /**
     * Compare time with current time
     * @param year
     * @param month
     * @param dayOfMonth
     * @return
     */
    public static TimeStatus getTimeStatus(int year, int month, int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();
        int cYear = calendar.get(Calendar.YEAR);
        int cMonth = calendar.get(Calendar.MONTH);
        int cDayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        if (year < cYear) {
            return TimeStatus.PAST;
        } else if (year == cYear) {
            if (month < cMonth) {
                return TimeStatus.PAST;
            } else if (month == cMonth) {
                if (dayOfMonth < cDayOfMonth) {
                    return TimeStatus.PAST;
                } else if (dayOfMonth == cDayOfMonth) {
                    return TimeStatus.PRESENT;
                } else {
                    return TimeStatus.FUTURE;
                }
            } else {
                return TimeStatus.FUTURE;
            }
        } else {
            return TimeStatus.FUTURE;
        }
    }

    /**
     * Year is leap year not
     * @param year
     * @return
     */
    public static boolean isLeapYear(int year) {
        if (year % 400 == 0) {
            return true;
        }
        if (year % 4 == 0 && year % 100 != 0) {
            return true;
        }
        return false;
    }

    public static int getNumberOfDaysFromMonth(int year, int month) {
        int numberOfDay = 0;
        switch (month) {
            case 1:
            case 3:
            case 5:
            case 7:
            case 8:
            case 10:
            case 12:
                numberOfDay = 31;
                break;
            case 4:
            case 6:
            case 9:
            case 11:
                numberOfDay = 30;
                break;
            case 2:
                boolean isLeapYear = isLeapYear(year);
                if (isLeapYear) {
                    numberOfDay = 29;
                } else {
                    numberOfDay = 28;
                }
                break;
            default:
                break;
        }
        return numberOfDay;
    }

    /**
     * Calculate birth term from last period
     * @param context
     * @param year
     * @param month
     * @param dayOfMonth
     * @return
     */
    public static String calculateBirthTermFromLastPeriod(Context context, int year, int month, int dayOfMonth) {
        if (context == null) {
            return null;
        }
        int totalDayAdded = 0;
        while ( totalDayAdded < Constants.DISTANCE_DAYS_LAST_PERIOD_AND_BIRTH_TERM) {
            int remainDays = Constants.DISTANCE_DAYS_LAST_PERIOD_AND_BIRTH_TERM - totalDayAdded;
            // get number of day in month
            int dayInMonth = getNumberOfDaysFromMonth(year, month);
            if (remainDays >=  dayInMonth) {
                totalDayAdded += dayInMonth;
                // increase month or year
                if (month < 12) {
                    month += 1;
                } else {
                    year += 1;
                    month = 1;
                }
            } else {
                if ((dayInMonth - dayOfMonth) <  remainDays) {
                    totalDayAdded += remainDays;
                    dayOfMonth = remainDays - (dayInMonth - dayOfMonth);
                    // increase
                    if (month < 12) {
                        month += 1;
                    } else {
                        year += 1;
                        month = 1;
                    }
                    // exit
                    break;
                } else {
                    // not increase month or year
                    // only crease day
                    totalDayAdded += remainDays;
                    dayOfMonth += remainDays;
                    // exit loop
                    break;
                }
            }
        }
        Logger.d("totalDayAdded=" + totalDayAdded);
        Logger.d("year=" + year + ", month=" + month + ", dayOfMonth=" + dayOfMonth);
        return checkToNumber0AtBeginning(dayOfMonth) + context.getResources().getString(R.string.txt_dot) + checkToNumber0AtBeginning(month) +
                context.getResources().getString(R.string.txt_dot) + year;
    }

    /**
     * Calculate last period from birth term (March has 31 day: 1->15: 15 day, 16->31: 16 day)
     * @param context
     * @param year
     * @param month
     * @param dayOfMonth
     * @return
     */
    public static String calculateLastPeriodFromBirthTerm(Context context, int year, int month, int dayOfMonth) {
        if (context == null) {
            return null;
        }
        int totalDaysSub = 0;
        while ( totalDaysSub < Constants.DISTANCE_DAYS_LAST_PERIOD_AND_BIRTH_TERM) {
            int remainDays = Constants.DISTANCE_DAYS_LAST_PERIOD_AND_BIRTH_TERM - totalDaysSub;
            // get number of day in month
            if (remainDays >=  dayOfMonth) {
                //subtract month or year
                if (month <= 1) {
                    month = 12;
                    year -= 1;
                } else {
                    month -= 1;
                }
                int dayInMonth = getNumberOfDaysFromMonth(year, month);
                if (remainDays >= dayInMonth) {
                    totalDaysSub += dayInMonth;
                    // continues loop
                } else {
                    totalDaysSub += remainDays;
                    dayOfMonth = dayInMonth - (remainDays - dayOfMonth);
                    // exit loop
                    break;
                }
            } else {
                totalDaysSub += remainDays;
                // keep month and year
                // sub day of month
                dayOfMonth = dayOfMonth - remainDays;
                // exit
                break;
            }
        }
        Logger.d("totalDaysSub=" + totalDaysSub);
        Logger.d("year=" + year + ", month=" + month + ", dayOfMonth=" + dayOfMonth);
        return checkToNumber0AtBeginning(dayOfMonth) + context.getResources().getString(R.string.txt_dot) + checkToNumber0AtBeginning(month) +
                context.getResources().getString(R.string.txt_dot) + year;
    }

    /**
     * Calculate birth day range predict
     * @param context
     * @param year
     * @param month
     * @param dayOfMonth
     * @return
     */
    public static String calculatePredictBirthdayRange(Context context, int year, int month, int dayOfMonth) {
        if (context == null) {
            return null;
        }
        // birth term - 7
        int dayOfMonthSub = dayOfMonth;
        int monthSub = month;
        int yearSub = year;
        if (dayOfMonthSub > 7) {
            dayOfMonthSub -= 7;
        } else {
           if (monthSub <= 1) {
               // sub year
               yearSub -= 1;
               monthSub = 12;
           } else {
               monthSub -= 1;
           }
            int dayInMonthSub = getNumberOfDaysFromMonth(yearSub, monthSub);
           dayOfMonthSub = dayInMonthSub - (7 - dayOfMonthSub);

        }
        String birthTermSub = checkToNumber0AtBeginning(dayOfMonthSub) + context.getResources().getString(R.string.txt_dot) + checkToNumber0AtBeginning(monthSub) +
                context.getResources().getString(R.string.txt_dot) + yearSub;
        Logger.d("birthTermSub=" + birthTermSub);
        // birth term +7
        int dayOfMonthAdd = dayOfMonth;
        int monthAdd = month;
        int yearAdd = year;
        int dayInMonthAdd = getNumberOfDaysFromMonth(yearAdd, monthAdd);
        if ((dayOfMonthAdd + 7) > dayInMonthAdd) {
            dayOfMonthAdd = 7 - (dayInMonthAdd - dayOfMonthAdd);
            // next month
            if (monthAdd >= 12) {
                monthAdd = 1;
                yearAdd += 1;
            } else {
                monthAdd += monthAdd;
            }
        } else {
            // in current month
            dayOfMonthAdd += 7;
        }
        String birthTermAdd = checkToNumber0AtBeginning(dayOfMonthAdd) + context.getResources().getString(R.string.txt_dot) + checkToNumber0AtBeginning(monthAdd) +
                context.getResources().getString(R.string.txt_dot) + yearAdd;
        Logger.d("birthTermAdd=" + birthTermAdd);
        return birthTermSub + " - " + birthTermAdd;
    }

    /**
     * Input is last period
     * @param year
     * @param month
     * @param dayOfMonth
     * @return
     */
    public static int getDaysFromLastPeriodToCurrent(int year, int month, int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();
        int cYear = calendar.get(Calendar.YEAR);
        int cMonth = calendar.get(Calendar.MONTH) + 1;
        int cDayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        int numberOfDays = 0;
        int offset = cDayOfMonth - dayOfMonth;
        if (year == cYear) {
            if (month < cMonth) {
                for (int i = month; i < cMonth; i++) {
                    numberOfDays += getNumberOfDaysFromMonth(year, i);
                }
                numberOfDays += offset;
            } else {
                // month = cMonth
                numberOfDays = offset;
            }
        } else {
            // year < cYear
            for (int i = month; i <= 12; i++) {
                numberOfDays += getNumberOfDaysFromMonth(year, i);
            }
            for (int i = 1; i < cMonth; i++) {
                numberOfDays += getNumberOfDaysFromMonth(cYear, i);
            }
            numberOfDays += offset;
        }
        Logger.d("numberOfDays=" + numberOfDays);
        return numberOfDays;
    }

    /**
     * Input is birth term
     * @param year
     * @param month
     * @param dayOfMonth
     * @return
     */
    public static int getDaysFromCurrentToBirthTerm(int year, int month, int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();
        int cYear = calendar.get(Calendar.YEAR);
        int cMonth = calendar.get(Calendar.MONTH) + 1;
        int cDayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        int numberOfDays = 0;
        int offset = dayOfMonth - cDayOfMonth;
        if (cYear == year) {
            if (cMonth < month) {
                for (int i = cMonth; i < month; i++) {
                    numberOfDays += getNumberOfDaysFromMonth(year, i);
                }
                numberOfDays += offset;
            } else {
                // month = cMonth
                numberOfDays = offset;
            }
        } else {
            // cYear < year
            for (int i = cMonth; i <= 12; i++) {
                numberOfDays += getNumberOfDaysFromMonth(cYear, i);
            }
            for (int i = 1; i < month; i++) {
                numberOfDays += getNumberOfDaysFromMonth(year, i);
            }
            numberOfDays += offset;
        }
        Logger.d("numberOfDays=" + numberOfDays);
        return numberOfDays;
    }
    /**
     * Calculate trimester from number of weeks between last period and current day
     * @param numberOfWeeks
     * @return
     */
    public static int getTrimester(int numberOfWeeks) {
        if (numberOfWeeks >= 1 && numberOfWeeks <= 13) {
            return 1;
        } else if (numberOfWeeks >= 14 && numberOfWeeks <= 27) {
            return 2;
        } else {
            // numberOfWeeks >= 28 && numberOfWeeks <= 40
            return 3;
        }
    }

    /**
     * Calculate month of pregnancy from last period
     * @param numberOfWeeks
     * @return
     */
    public static int getMonthOfPregnancy(int numberOfWeeks) {
        int month = numberOfWeeks / 4;
        return (numberOfWeeks % 4 == 0) ? month : (month + 1);
    }

    /**
     * Calculate week of pregnancy from number of days from last period to current
     * @param numberOfDays
     * @return
     */
    public static int getWeekOfPregnancy(int numberOfDays) {
        int weeks = numberOfDays / 7;
        return (numberOfDays % 7) == 0 ? weeks : (weeks + 1);
    }

    /**
     * Get pregnancy time
     * @param numberOfDays
     * @return Pair: first is weeks, second is extra day
     */
    public static Pair<Integer, Integer> getPregnancyTime(int numberOfDays) {
        return new Pair<>(numberOfDays / 7, numberOfDays % 7);
    }

    /**
     * Get extra information from birth term
     * @param birthTerm
     * @return
     */
    public static BirthTermExtraInformation getBirthTermExtraInformation(Context context, BirthTerm birthTerm) {
        if (birthTerm == null || context == null) {
            return null;
        }
        BirthTermExtraInformation information = new BirthTermExtraInformation();
        String[] splits = birthTerm.getBirthTerm().split(Constants.REGEX_DOT);
        if (splits.length == 3) {
            int dayOfMonth = Integer.valueOf(splits[0]);
            int month = Integer.valueOf(splits[1]);
            int year = Integer.valueOf(splits[2]);
            information.setBirthTermRangePredict(calculatePredictBirthdayRange(context, year, month, dayOfMonth));
            information.setDistanceCurrentToBirthTerm(getDaysFromCurrentToBirthTerm(year, month, dayOfMonth));
        }
        splits = birthTerm.getLastPeriod().split(Constants.REGEX_DOT);
        if (splits.length == 3) {
            int dayOfMonth = Integer.valueOf(splits[0]);
            int month = Integer.valueOf(splits[1]);
            int year = Integer.valueOf(splits[2]);
            int numberOfDays = getDaysFromLastPeriodToCurrent(year, month, dayOfMonth);
            int weeks = getWeekOfPregnancy(numberOfDays);
            Pair<Integer, Integer> pregnancyTime = getPregnancyTime(numberOfDays);
            information.setWeekOfPregnancy(weeks);
            information.setMonthOfPregnancy(getMonthOfPregnancy(weeks));
            information.setTrimester(getTrimester(weeks));
            information.setPregnancyTime(String.format(context.getResources().getText(R.string.txt_pregnancy_time_value).toString(), pregnancyTime.first, pregnancyTime.second));
        }
        return information;
    }

    public static String checkToNumber0AtBeginning(int input) {
        if (input < 10) {
            return "0" + input;
        }
        return String.valueOf(input);
    }

    /**
     * Time is valid or not
     * @param date
     * @return true: valid, false: invalid
     */
    public static boolean isValidAppointmentTime(Date date) {
        Logger.d("");
        if (date == null) {
            Logger.d("date == null");
            return false;
        }
        // current time
        Calendar calendar1 = Calendar.getInstance();
        int cYear = calendar1.get(Calendar.YEAR);
        int cMonth = calendar1.get(Calendar.MONTH);
        int cDayOfMonth = calendar1.get(Calendar.DAY_OF_MONTH);
        int cHour = calendar1.get(Calendar.HOUR_OF_DAY);
        int cMin = calendar1.get(Calendar.MINUTE);
        // appointment time
        Calendar calendar2 = Calendar.getInstance();
        calendar2.setTime(date);
        int aYear = calendar2.get(Calendar.YEAR);
        int aMonth = calendar2.get(Calendar.MONTH);
        int aDayOfMonth = calendar2.get(Calendar.DAY_OF_MONTH);
        int aHour = calendar2.get(Calendar.HOUR_OF_DAY);
        int aMin = calendar2.get(Calendar.MINUTE);
        if (aYear != cYear) {
            return false;
        }
        if (aMonth != cMonth) {
            return false;
        }
        if (aDayOfMonth != cDayOfMonth) {
            return false;
        }
        if (aHour != cHour) {
            return false;
        }
        if (aMin != cMin) {
            return false;
        }
        return true;
    }

    /**
     * Network is connected or not
     * @param context
     * @return
     */
    public static boolean isConnectedNetwork(Context context) {
        if (context == null) {
            return false;
        }
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null &&
                activeNetwork.isConnected();
    }

    public static int getPregnancyOrdinalNumbers(List<Pregnancy> pregnancies) {
        if (pregnancies == null || pregnancies.size() == 0) {
            return 1;
        }
        List<Integer> integerList = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            integerList.add(i);
        }
        for (Pregnancy p : pregnancies) {
            String name = p.getName();
            char numberS = name.charAt(0);
            if (Character.isDigit(numberS)) {
                Integer number = Integer.valueOf(String.valueOf(numberS));
                if (integerList.contains(number)) {
                    Logger.d("remove number=" + number);
                    integerList.remove(number);
                }
            }
        }
        if (integerList.size() == 1) {
            return integerList.get(0);
        } else if (integerList.size() > 1) {
            Collections.sort(integerList);
            return integerList.get(0);
        } else {
            return 1;
        }
    }

    public static String convertToHour(long timeMillis){
        int hour = (int) (timeMillis / (1000 * 60 * 60)) % 24;
        return String.valueOf(hour);
    }

    public static String convertToMinute(long timeMillis){
        //int second = (int) (timeMillis / 1000) % 60 ;
        int minute = (int) ((timeMillis / (1000 * 60)) % 60);
        //int hour   = (int) ((timeMillis / (1000 * 60 * 60)) % 24);
        Logger.d("min=" + minute);
        return String.valueOf(minute);
    }

    public static String convertToSecond(long timeMillis){
        int second = (int) (timeMillis / 1000) % 60;
        String sSecond;
        if(second < 10){
            sSecond = "0" + second;
        } else{
            sSecond = String.valueOf(second);
        }
        Logger.d("second=" + second);
        return sSecond;
    }

    public static String convertToTime(long duration){
        return  Utils.convertToMinute(duration) + ":" + Utils.convertToSecond(duration);
    }

    public static String convertToHourMinute(int minutes) {
        if (minutes <= 0) {
            return "00:00";
        }
        int hour = minutes / 60;
        String sHour;
        if (hour < 10) {
            sHour = "0" + hour;
        } else {
            sHour = String.valueOf(hour);
        }
        int min = minutes % 60;
        String sMin;
        if (min < 10) {
            sMin = "0" + min;
        } else {
            sMin = String.valueOf(min);
        }
        return sHour + ":" + sMin;
    }
}
