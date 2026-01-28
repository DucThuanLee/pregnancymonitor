package com.thfamily18.pregnancymonitor.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;

import com.thfamily18.pregnancymonitor.data.model.Story;

import java.util.ArrayList;
import java.util.List;

public class StoryListViewModel extends BaseViewModel {
    private List<Story> mStories;

    public StoryListViewModel(@NonNull Application application) {
        super(application);
    }

    public List<Story> getStories() {
        if (mStories == null) {
            mStories = new ArrayList<>();
        }
        return mStories;
    }

    public void setStories(List<Story> mStories) {
        this.mStories = mStories;
    }
}
