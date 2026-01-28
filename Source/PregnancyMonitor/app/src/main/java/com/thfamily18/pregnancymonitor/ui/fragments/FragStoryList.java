package com.thfamily18.pregnancymonitor.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProviders;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.DividerItemDecoration;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.controler.pref.PrefManager;
import com.thfamily18.pregnancymonitor.data.model.Story;
import com.thfamily18.pregnancymonitor.databinding.FragStoryListBinding;
import com.thfamily18.pregnancymonitor.ui.adapters.StoryAdapter;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.utilities.Logger;
import com.thfamily18.pregnancymonitor.viewmodels.StoryListViewModel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Comparator;
import java.util.List;

public class FragStoryList extends FragBase implements StoryAdapter.OnStoryItemClickListener{
    private FragStoryListBinding mBinding;
    private StoryListViewModel mStoryListViewModel;
    private StoryAdapter mAdapter;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        mBinding = FragStoryListBinding.inflate(inflater, container, false);
        initView();
        return mBinding.getRoot();
    }

    @Override
    protected void initView() {
        // get position of story that user already read
        int savedPosition = mPrefManager.getInt(PrefManager.KEY_PREF_STORY_POS);
        String savedTitle = mPrefManager.getString(PrefManager.KEY_PREF_STORY_TITLE);
        mAdapter = new StoryAdapter(mActivity, this);
        mAdapter.setSavedPos(savedPosition);
        mAdapter.setSavedTitle(savedTitle);
        mBinding.rvStories.setAdapter(mAdapter);
        mBinding.rvStories.addItemDecoration(new DividerItemDecoration(mActivity, DividerItemDecoration.VERTICAL));

        mStoryListViewModel = ViewModelProviders.of(this).get(StoryListViewModel.class);
        boolean isEnableScrolling = false;
        if (mStoryListViewModel.getStories().size() == 0) {
            // read from json file
            Gson gson = new Gson();
            try {
                String fileName = Constants.GRIMMS_MAERCHEN_1_STORY_FILE_NAME;
                if (getArguments() != null) {
                    fileName = FragStoryListArgs.fromBundle(getArguments()).getStoryFileName();
                }
                List<Story> stories = gson.fromJson(new BufferedReader(new InputStreamReader(mActivity.getAssets().open(fileName))),
                        new TypeToken<List<Story>>(){}.getType());
                if (stories != null) {
                    Logger.d("stories=" + stories.size());
                    //Collections.sort(stories, new SortStory());
                    mStoryListViewModel.setStories(stories);
                    isEnableScrolling = true;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        mAdapter.updateStoryList(mStoryListViewModel.getStories());
        if (isEnableScrolling && savedPosition != PrefManager.DEF_INT && savedTitle != null) {
            mBinding.rvStories.scrollToPosition(savedPosition);
        }

        loadBannerAds(mBinding.includeBanner.addViewBanner);
    }

    @Override
    public void onClick(View v) {

    }

    @Override
    public void onStoryClick(Story story, int position) {
        Logger.d("position=" + position);
        // save position and title
        mPrefManager.putInt(PrefManager.KEY_PREF_STORY_POS, position);
        mPrefManager.putString(PrefManager.KEY_PREF_STORY_TITLE, story.getTitle());
        Navigation.findNavController(mActivity, R.id.my_nav_host_fragment).navigate(FragStoryListDirections.actionFragStoryListToFragDetailStory(story));
    }

    @Override
    public int getFragId() {
        return R.id.fragStoryList;
    }

    private static class SortStory implements Comparator<Story> {

        @Override
        public int compare(Story o1, Story o2) {
            return o1.getTitle().compareTo(o2.getTitle());
        }
    }
}
