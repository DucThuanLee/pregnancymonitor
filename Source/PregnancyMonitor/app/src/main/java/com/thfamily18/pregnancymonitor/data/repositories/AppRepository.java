package com.thfamily18.pregnancymonitor.data.repositories;

import android.os.AsyncTask;

import com.thfamily18.pregnancymonitor.data.db.AppDatabase;
import com.thfamily18.pregnancymonitor.data.db.entities.Appointment;
import com.thfamily18.pregnancymonitor.data.db.entities.Birth;
import com.thfamily18.pregnancymonitor.data.db.entities.BirthTerm;
import com.thfamily18.pregnancymonitor.data.db.entities.Development;
import com.thfamily18.pregnancymonitor.data.db.entities.Gynecologist;
import com.thfamily18.pregnancymonitor.data.db.entities.Pregnancy;
import com.thfamily18.pregnancymonitor.data.model.DbExecuteTask;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import java.util.List;

import androidx.lifecycle.LiveData;
import androidx.room.util.DBUtil;

public class AppRepository {

    private static AppRepository sInstance;
    private final AppDatabase mDatabase;

    public static synchronized AppRepository getInstance(AppDatabase database) {
        if (sInstance == null) {
            sInstance = new AppRepository(database);
        }
        return sInstance;
    }

    private AppRepository(AppDatabase database) {
        mDatabase = database;
    }

    // Pregnancies table
    public void insertPregnancy(Pregnancy pregnancy) {
        new PregnancyTask(mDatabase, DbExecuteTask.INSERT).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, pregnancy);
    }

    public LiveData<List<Pregnancy>> getAllPregnancies() {
        return mDatabase.getAllPregnancies();
    }

    public void deletePregnancy(Pregnancy pregnancy) {
        new PregnancyTask(mDatabase, DbExecuteTask.DELETE).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, pregnancy);
    }

    public void updatePregnancy(Pregnancy pregnancy) {
        new PregnancyTask(mDatabase, DbExecuteTask.UPDATE).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, pregnancy);
    }

    private static class PregnancyTask extends AsyncTask<Pregnancy, Void, Void> {
        private AppDatabase mAppDatabaseInner;
        private DbExecuteTask mTask;

        PregnancyTask (AppDatabase appDatabase, DbExecuteTask task) {
            mAppDatabaseInner = appDatabase;
            mTask = task;
        }
        @Override
        protected Void doInBackground(Pregnancy... pregnancies) {
            long result = 0;
            switch (mTask) {
                case INSERT:
                    result = mAppDatabaseInner.insertPregnancy(pregnancies[0]);
                    break;
                case DELETE:
                    result = mAppDatabaseInner.deletePregnancy(pregnancies[0]);
                    break;
                case UPDATE:
                    result = mAppDatabaseInner.updatePregnancy(pregnancies[0]);
                    break;
                default:
                    // do nothing
                    break;
            }
            Logger.d("result=" + result);
            return null;
        }
    }

    // Pregnancies table

    // Gynecologist table
    public LiveData<Gynecologist> getGynecologist(int idPregnancy){
        return mDatabase.getGynecologist(idPregnancy);
    }

    public void insertGynecologist(Gynecologist gynecologist) {
        new GynecologistTask(mDatabase, DbExecuteTask.INSERT).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, gynecologist);
    }

    public void updateGynecologist(Gynecologist gynecologistEntity) {
        new GynecologistTask(mDatabase, DbExecuteTask.UPDATE).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, gynecologistEntity);
    }

    private static class GynecologistTask extends AsyncTask<Gynecologist, Void, Void> {
        private AppDatabase mAppDatabaseInner;
        private DbExecuteTask mTask;

        GynecologistTask (AppDatabase appDatabase, DbExecuteTask task) {
            mAppDatabaseInner = appDatabase;
            mTask = task;
        }
        @Override
        protected Void doInBackground(Gynecologist... gynecologists) {
            long result = 0;
            switch (mTask) {
                case INSERT:
                    result = mAppDatabaseInner.insertGynecologist(gynecologists[0]);
                    break;
                case UPDATE:
                    result = mAppDatabaseInner.updateGynecologist(gynecologists[0]);
                    break;
                default:
                    // do nothing
                    break;
            }
            Logger.d("result=" + result);
            return null;
        }
    }

    // Gynecologist table

    // BirthTerm table
    public void insertBirthTerm(BirthTerm birthTerm) {
        new BirthTermTask(mDatabase, DbExecuteTask.INSERT).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, birthTerm);
    }

    public void updateBirthTerm(BirthTerm birthTerm) {
        new BirthTermTask(mDatabase, DbExecuteTask.UPDATE).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, birthTerm);
    }

    public LiveData<BirthTerm> getBirthTerm(int idPregnancy) {
        return mDatabase.getBirthTerm(idPregnancy);
    }

    private static class BirthTermTask extends AsyncTask<BirthTerm, Void, Void> {
        private AppDatabase mAppDatabaseInner;
        private DbExecuteTask mTask;

        BirthTermTask (AppDatabase appDatabase, DbExecuteTask task) {
            mAppDatabaseInner = appDatabase;
            mTask = task;
        }
        @Override
        protected Void doInBackground(BirthTerm... birthTerms) {
            long result = 0;
            switch (mTask) {
                case INSERT:
                    result = mAppDatabaseInner.insertBirthTerm(birthTerms[0]);
                    break;
                case UPDATE:
                    result = mAppDatabaseInner.updateBirthTerm(birthTerms[0]);
                    break;
                default:
                    // do nothing
                    break;
            }
            Logger.d("result=" + result);
            return null;
        }

    }

    // BirthTerm table

    // Development table
    public LiveData<Development> getDevelopmentByWeek(int week) {
        return mDatabase.getDevelopmentByWeek(week);
    }
    // Development table

    // Birth table
    public void insertBirth(Birth birth) {
        new BirthTask(mDatabase, DbExecuteTask.INSERT).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, birth);
    }

    public void updateBirth(Birth birth) {
        new BirthTask(mDatabase, DbExecuteTask.UPDATE).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, birth);
    }

    public LiveData<Birth> getBirth(int idPregnancy) {
        return mDatabase.getBirth(idPregnancy);
    }

    private static class BirthTask extends AsyncTask<Birth, Void, Void> {
        private AppDatabase mAppDatabaseInner;
        private DbExecuteTask mTask;

        BirthTask (AppDatabase appDatabase, DbExecuteTask task) {
            mAppDatabaseInner = appDatabase;
            mTask = task;
        }
        @Override
        protected Void doInBackground(Birth... births) {
            long result = 0;
            switch (mTask) {
                case INSERT:
                    result = mAppDatabaseInner.insertBirth(births[0]);
                    break;
                case UPDATE:
                    result = mAppDatabaseInner.updateBirth(births[0]);
                    break;
                default:
                    // do nothing
                    break;
            }
            Logger.d("result=" + result);
            return null;
        }
    }

    // Birth table

    // Appointment table
    public void insertAppointment(Appointment appointment) {
        new AppointmentTask(mDatabase, DbExecuteTask.INSERT).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, appointment);
    }

    public void updateAppointment(Appointment appointment) {
        new AppointmentTask(mDatabase, DbExecuteTask.UPDATE).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, appointment);
    }

    public void deleteAppointment(Appointment appointment) {
        new AppointmentTask(mDatabase, DbExecuteTask.DELETE).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, appointment);
    }

    public LiveData<List<Appointment>> getAppointments(int idPregnancy) {
        return mDatabase.getAppointments(idPregnancy);
    }

    public LiveData<Appointment> getAppointment(int idPregnancy, String date, String time) {
        return mDatabase.getAppointment(idPregnancy, date, time);
    }

    private static class AppointmentTask extends AsyncTask<Appointment, Void, Void> {
        private AppDatabase mAppDatabaseInner;
        private DbExecuteTask mTask;

        AppointmentTask(AppDatabase appDatabase, DbExecuteTask task) {
            mAppDatabaseInner = appDatabase;
            mTask = task;
        }
        @Override
        protected Void doInBackground(Appointment... appointments) {
            long result = 0;
            switch (mTask) {
                case INSERT:
                    result = mAppDatabaseInner.insertAppointment(appointments[0]);
                    break;
                case UPDATE:
                    result = mAppDatabaseInner.updateAppointment(appointments[0]);
                    break;
                case DELETE:
                    result = mAppDatabaseInner.deleteAppointment(appointments[0]);
                    break;
                default:
                    // do nothing
                    break;
            }
            Logger.d("result=" + result);
            return null;
        }

    }
    // Appointment table
}
