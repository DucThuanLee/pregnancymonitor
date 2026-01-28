package com.thfamily18.pregnancymonitor;

import android.app.Application;

import com.thfamily18.pregnancymonitor.data.repositories.AppRepository;
import com.thfamily18.pregnancymonitor.data.db.AppDatabase;
import com.thfamily18.pregnancymonitor.utilities.Logger;

public class ApplicationBase extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Logger.d("");
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        Logger.d("");
    }

    public AppDatabase getDatabase() {
        return AppDatabase.getInstance(this);
    }

    public AppRepository getRepository() {
        return AppRepository.getInstance(getDatabase());
    }

}
