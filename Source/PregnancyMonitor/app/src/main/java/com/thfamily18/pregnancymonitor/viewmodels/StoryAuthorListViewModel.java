package com.thfamily18.pregnancymonitor.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class StoryAuthorListViewModel extends BaseViewModel {
    private List<String> mAuthors;

    public StoryAuthorListViewModel(@NonNull Application application){
        super(application);
    }

    public void setAuthors(List<String> mAuthors) {
        this.mAuthors = mAuthors;
    }

    public List<String> getAuthors() {
        if (mAuthors == null) {
            mAuthors = new ArrayList<>();
        }
        return mAuthors;
    }
}
