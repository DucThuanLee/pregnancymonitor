package com.thfamily18.pregnancymonitor.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.controler.pref.PrefManager;
import com.thfamily18.pregnancymonitor.data.model.Story;
import com.thfamily18.pregnancymonitor.databinding.ItemRowStoryBinding;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import java.util.ArrayList;
import java.util.List;

public class StoryAdapter extends RecyclerView.Adapter<StoryAdapter.StoryViewHolder>{

    private List<Story> mStories;
    private OnStoryItemClickListener mOnStoryItemClickListener;
    private int mSavedPos = PrefManager.DEF_INT;
    private String mSavedTitle;
    private Context mContext;
    // callback
    public interface OnStoryItemClickListener {
        void onStoryClick(Story story, int position);
    }

    public StoryAdapter(Context context, OnStoryItemClickListener listener) {
        mContext = context;
        mOnStoryItemClickListener = listener;
        mStories = new ArrayList<>();
    }

    public void setSavedPos(int mSelectedPos) {
        this.mSavedPos = mSelectedPos;
    }

    public void setSavedTitle(String mSavedTitle) {
        this.mSavedTitle = mSavedTitle;
    }

    @NonNull
    @Override
    public StoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //Logger.d("");
        ItemRowStoryBinding binding = DataBindingUtil.inflate( LayoutInflater.from(parent.getContext()), R.layout.item_row_story, parent, false);
        return new StoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StoryViewHolder holder, int position) {
        //Logger.d("position=" + position);
        Story story = mStories.get(position);
        holder.mBinding.setOnItemClick(mOnStoryItemClickListener);
        holder.mBinding.setStory(story);
        holder.mBinding.setPosition(position);
        if (mSavedPos == position && story.getTitle().equals(mSavedTitle)) {
            holder.mBinding.tvTitle.setTextColor(ContextCompat.getColor(mContext, R.color.colorPrimary));
        } else {
            holder.mBinding.tvTitle.setTextColor(ContextCompat.getColor(mContext, android.R.color.black));
        }
    }

    @Override
    public int getItemCount() {
        return mStories.size();
    }

    static class StoryViewHolder extends RecyclerView.ViewHolder {
        private ItemRowStoryBinding mBinding;
        StoryViewHolder(ItemRowStoryBinding binding) {
            super(binding.getRoot());
            mBinding = binding;
        }
    }

    /**
     * Update story list
     * @param stories
     */
    public void updateStoryList(List<Story> stories) {
        if (stories == null) {
            Logger.d("stories == null");
            return;
        }
        mStories.clear();
        mStories.addAll(stories);
        notifyDataSetChanged();
    }

}
