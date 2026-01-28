package com.thfamily18.pregnancymonitor.data.db;


import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.db.daos.AppointmentDao;
import com.thfamily18.pregnancymonitor.data.db.daos.BirthDao;
import com.thfamily18.pregnancymonitor.data.db.daos.BirthTermDao;
import com.thfamily18.pregnancymonitor.data.db.daos.DevelopmentDao;
import com.thfamily18.pregnancymonitor.data.db.daos.GynecologistDao;
import com.thfamily18.pregnancymonitor.data.db.daos.PregnancyCourseDao;
import com.thfamily18.pregnancymonitor.data.db.daos.PregnancyDao;
import com.thfamily18.pregnancymonitor.data.db.entities.Appointment;
import com.thfamily18.pregnancymonitor.data.db.entities.Birth;
import com.thfamily18.pregnancymonitor.data.db.entities.BirthTerm;
import com.thfamily18.pregnancymonitor.data.db.entities.Development;
import com.thfamily18.pregnancymonitor.data.db.entities.Gynecologist;
import com.thfamily18.pregnancymonitor.data.db.entities.Pregnancy;
import com.thfamily18.pregnancymonitor.data.db.entities.PregnancyCourse;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Appointment.class, Birth.class, BirthTerm.class, Development.class, Gynecologist.class,
        Pregnancy.class, PregnancyCourse.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase sInstance;

    public static final String DATABASE_NAME = "Pregnancy-Monitor-db";

    public abstract AppointmentDao appointmentDao();
    public abstract BirthDao birthDao();
    public abstract BirthTermDao birthTermDao();
    public abstract DevelopmentDao developmentDao();
    public abstract GynecologistDao gynecologistDao();
    public abstract PregnancyDao pregnancyDao();
    public abstract PregnancyCourseDao pregnancyCourseDao();

    private final MutableLiveData<Boolean> mIsDatabaseCreated = new MutableLiveData<>();

    public static synchronized AppDatabase getInstance(Context context) {
        if (sInstance == null) {
            sInstance = buildDatabase(context);
        }
        return sInstance;
    }

    /**
     * Function to build database
     * @param context
     * @return
     */
    private static AppDatabase buildDatabase(final Context context) {
        return Room.databaseBuilder(context, AppDatabase.class, DATABASE_NAME)
                .addCallback(new Callback() {
                    /**
                     * Called when the database is created for the first time. This is called after all the
                     * tables are created.
                     *
                     * @param db The database.
                     */
                    @Override
                    public void onCreate(@NonNull SupportSQLiteDatabase db) {
                        super.onCreate(db);
                        Logger.d("");
                        final AppDatabase database = getInstance(context);
                        database.setDatabaseCreated();
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                // insert default one Pregnancy when db is created
                                database.insertPregnancy(new Pregnancy("1" + context.getResources().getString(R.string.txt_pregnancy)));
                                // insert development table
                                Gson gson = new Gson();
                                try {
                                    List<Development> developments = gson.fromJson(new BufferedReader(
                                            new InputStreamReader(context.getAssets().open(Constants.DEVELOPMENT_FILE_NAME
                                            ))), new TypeToken<List<Development>>() {
                                    }.getType());
                                    if (developments != null) {
                                        Logger.d("developments.size=" + developments.size());
                                        database.insertDevelopments(developments);
                                    }
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }

                        }).start();
                    }

                    /**
                     * Called when the database has been opened.
                     *
                     * @param db The database.
                     */
                    @Override
                    public void onOpen(@NonNull SupportSQLiteDatabase db) {
                        super.onOpen(db);
                        Logger.d("");
                    }
                }).build();
    }

    /**
     * Check whether the database already exists
     */
    private void updateDatabaseCreated(final Context context) {
        Logger.d("");
        if (context.getDatabasePath(DATABASE_NAME).exists()) {
            setDatabaseCreated();
        }
    }

    private void setDatabaseCreated(){
        Logger.d("");
        mIsDatabaseCreated.postValue(true);
    }

    // Pregnancy table

    /**
     * Insrt pregnancy
     * @param pregnancy
     * @return
     */
    public long insertPregnancy (final Pregnancy pregnancy) {
        long result = pregnancyDao().insertPregnancy(pregnancy);
        Logger.d("result=" + result);
        return result;
    }

    /**
     * Get all pregnancy is inserted
     * @return
     */
    public LiveData<List<Pregnancy>> getAllPregnancies() {
        return pregnancyDao().getAllPregnancies();
    }

    public int deletePregnancy(Pregnancy pregnancy) {
        int result = pregnancyDao().deletePregnancy(pregnancy);
        Logger.d("result=" + result);
        return result;
    }

    public int updatePregnancy(Pregnancy pregnancy) {
        int result = pregnancyDao().updatePregnancy(pregnancy);
        Logger.d("result=" + result);
        return result;
    }
    // Pregnancy table

    // Gynecologist table

    /**
     * Function to insert gynecologist information
     * @param gynecologistEntity
     */
    public long insertGynecologist(final Gynecologist gynecologistEntity) {
        long result = gynecologistDao().insertGynecologist(gynecologistEntity);
        Logger.d("result=" + result);
        return result;
    }

    /**
     * Function to update gynecologist
     * @param gynecologistEntity
     */
    public int updateGynecologist(final Gynecologist gynecologistEntity) {
//        runInTransaction(new Runnable() {
//            @Override
//            public void run() {
//                int result = gynecologistDao().updateGynecologist(gynecologistEntity);
//                Logger.d("result=" + result);
//            }
//        });
        int result = gynecologistDao().updateGynecologist(gynecologistEntity);
        Logger.d("result=" + result);
        return result;
    }

    public LiveData<Gynecologist> getGynecologist(int idPregnancy) {
        return gynecologistDao().getGynecologistInfo(idPregnancy);
    };
    // Gynecologist table

    // Development table
    public long[] insertDevelopments(List<Development> developmentEntities) {
        return developmentDao().insertDevelopments(developmentEntities);
    }
    // Development table


    // Birth term table
    public long insertBirthTerm(BirthTerm birthTerm) {
        return birthTermDao().insertBirthTerm(birthTerm);
    }

    public int updateBirthTerm(BirthTerm birthTerm) {
        return birthTermDao().updateBirthTerm(birthTerm);
    }

    public LiveData<BirthTerm> getBirthTerm(int idPregnancy) {
        return birthTermDao().getBirthTerm(idPregnancy);
    }
    // Birth term table

    // Development table
    public LiveData<Development> getDevelopmentByWeek(int week) {
        return developmentDao().getDevelopmentByWeek(week);
    }
    // Development table

    // Birth table
    public long insertBirth(Birth birth) {
        return birthDao().insertBirth(birth);
    }

    public int updateBirth(Birth birth) {
        return birthDao().updateBirth(birth);
    }

    public LiveData<Birth> getBirth(int idPregnancy) {
        return birthDao().getBirth(idPregnancy);
    }
    // Birth table

    // Appointment table
    public long insertAppointment(Appointment appointment) {
        return appointmentDao().insertAppointment(appointment);
    }

    public int updateAppointment(Appointment appointment) {
        return appointmentDao().updateAppointment(appointment);
    }

    public int deleteAppointment(Appointment appointment) {
        return appointmentDao().deleteAppointment(appointment);
    }

    public LiveData<List<Appointment>> getAppointments(int idPregnancy) {
        return appointmentDao().getAppointments(idPregnancy);
    }

    public LiveData<Appointment> getAppointment(int idPregnancy, String date, String time) {
        return appointmentDao().getAppointment(idPregnancy, date, time);
    }
    // Appointment table
}
