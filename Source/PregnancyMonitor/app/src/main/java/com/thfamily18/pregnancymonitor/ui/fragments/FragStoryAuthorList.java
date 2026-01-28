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

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.model.StoryAuthor;
import com.thfamily18.pregnancymonitor.databinding.FragStoryAuthorBinding;
import com.thfamily18.pregnancymonitor.ui.adapters.StoryAuthorAdapter;
import com.thfamily18.pregnancymonitor.utilities.Constants;
import com.thfamily18.pregnancymonitor.viewmodels.StoryAuthorListViewModel;

import java.util.Arrays;

public class FragStoryAuthorList extends FragBase implements StoryAuthorAdapter.OnStoryAuthorItemClickListener {

    private FragStoryAuthorBinding mBinding;
    private StoryAuthorListViewModel mViewModel;
    private StoryAuthorAdapter mAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mBinding = FragStoryAuthorBinding.inflate(inflater, container, false);
        initView();
        return mBinding.getRoot();
    }

    @Override
    protected void initView() {
        mViewModel = ViewModelProviders.of(this).get(StoryAuthorListViewModel.class);
        // get authors
        if (mViewModel.getAuthors().size() == 0) {
            mViewModel.setAuthors(Arrays.asList(getResources().getStringArray(R.array.story_authors)));
        }
        mAdapter = new StoryAuthorAdapter(mViewModel.getAuthors(), this);
        mBinding.rvStoryAuthors.addItemDecoration( new DividerItemDecoration(mActivity, DividerItemDecoration.VERTICAL));
        mBinding.rvStoryAuthors.setAdapter(mAdapter);
    }

    @Override
    public int getFragId() {
        return R.id.fragStoryAuthorList;
    }

    @Override
    public void onClick(View v) {

    }

    @Override
    public void onStoryAuthorClick(String author, int position) {
        switch (StoryAuthor.values()[position]) {
            case GRIMMS_MAERCHEN_1:
                Navigation.findNavController(mActivity, R.id.my_nav_host_fragment).navigate(FragStoryAuthorListDirections.actionFragStoryAuthorListToFragStoryList(Constants.GRIMMS_MAERCHEN_1_STORY_FILE_NAME));
                break;
            case GRIMMS_MAERCHEN_2:
                Navigation.findNavController(mActivity, R.id.my_nav_host_fragment).navigate(FragStoryAuthorListDirections.actionFragStoryAuthorListToFragStoryList(Constants.GRIMMS_MAERCHEN_2_STORY_FILE_NAME));
                break;
            case HANS_CHRISTIAN_ANDERSEN:
                Navigation.findNavController(mActivity, R.id.my_nav_host_fragment).navigate(FragStoryAuthorListDirections.actionFragStoryAuthorListToFragStoryList(Constants.HANS_CHRISTIAN_ANDERSEN_STORY_FILE_NAME));
                break;
            case LUDWIG_BECHSTEIN:
                Navigation.findNavController(mActivity, R.id.my_nav_host_fragment).navigate(FragStoryAuthorListDirections.actionFragStoryAuthorListToFragStoryList(Constants.LUDWIG_BECHSTEIN_STORY_FILE_NAME));
                break;
            case JOHANN_WILHELM_WOLF:
                Navigation.findNavController(mActivity, R.id.my_nav_host_fragment).navigate(FragStoryAuthorListDirections.actionFragStoryAuthorListToFragStoryList(Constants.JOHANN_WILHELM_WOLF_STORY_FILE_NAME));
                break;
            default:
                break;
        }
    }
}
