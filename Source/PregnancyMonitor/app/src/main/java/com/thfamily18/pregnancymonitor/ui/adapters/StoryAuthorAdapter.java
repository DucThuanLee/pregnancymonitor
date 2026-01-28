package com.thfamily18.pregnancymonitor.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.databinding.ItemRowStoryAuthorBinding;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import java.util.ArrayList;
import java.util.List;

public class StoryAuthorAdapter extends RecyclerView.Adapter<StoryAuthorAdapter.StoryAuthorViewHolder> {

    private List<String> mAuthors;
    private OnStoryAuthorItemClickListener mOnStoryItemClickListener;

    public StoryAuthorAdapter(List<String> authors, OnStoryAuthorItemClickListener listener) {
        mOnStoryItemClickListener = listener;
        if (authors == null) {
          authors = new ArrayList<>();
        }
        mAuthors = authors;
    }
    // callback
    public interface OnStoryAuthorItemClickListener {
        void onStoryAuthorClick(String author, int position);
    }

    @NonNull
    @Override
    public StoryAuthorAdapter.StoryAuthorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //Logger.d("");
        ItemRowStoryAuthorBinding binding = DataBindingUtil.inflate( LayoutInflater.from(parent.getContext()), R.layout.item_row_story_author, parent, false);
        return new StoryAuthorAdapter.StoryAuthorViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StoryAuthorAdapter.StoryAuthorViewHolder holder, int position) {
        //Logger.d("position=" + position);
        holder.mBinding.setOnItemClick(mOnStoryItemClickListener);
        holder.mBinding.setAuthor(mAuthors.get(position));
        holder.mBinding.setPosition(position);
    }

    @Override
    public int getItemCount() {
        return mAuthors.size();
    }

    static class StoryAuthorViewHolder extends RecyclerView.ViewHolder {
        private ItemRowStoryAuthorBinding mBinding;
        StoryAuthorViewHolder(ItemRowStoryAuthorBinding binding) {
            super(binding.getRoot());
            mBinding = binding;
        }
    }

    /**
     * Update story list
     * @param stories
     */
    public void updateStoryAuthorList(List<String> stories) {
        if (stories == null) {
            Logger.d("stories == null");
            return;
        }
        mAuthors.clear();
        mAuthors.addAll(stories);
        notifyDataSetChanged();
    }
}
