package com.thfamily18.pregnancymonitor.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.model.SongInfo;
import com.thfamily18.pregnancymonitor.databinding.ItemRowSongBinding;

import java.util.ArrayList;
import java.util.List;

public class SongAdapter extends RecyclerView.Adapter<SongAdapter.SongViewHolder> {
    private Context mContext;
    private List<SongInfo> mSongInfos;
    private OnSongItemClickListener mOnSongItemClickListener;
    // callback
    public interface OnSongItemClickListener {
        void onSongClick(SongInfo songInfo, int position);
    }

    public SongAdapter(Context context, OnSongItemClickListener listener) {
        mContext = context;
        mOnSongItemClickListener = listener;
        mSongInfos = new ArrayList<>();
    }

    public void setOnSongItemClickListener(OnSongItemClickListener mOnSongItemClickListener) {
        this.mOnSongItemClickListener = mOnSongItemClickListener;
    }

    @NonNull
    @Override
    public SongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new SongViewHolder((ItemRowSongBinding) DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.item_row_song, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull SongViewHolder holder, int position) {
        //Logger.d("position=" + position);
        SongInfo songInfo = mSongInfos.get(position);
        holder.mBinding.setSongInfo(songInfo);
        holder.mBinding.setPosition(position);
        if (mOnSongItemClickListener != null) {
            holder.mBinding.setListener(mOnSongItemClickListener);
        }
    }

    @Override
    public int getItemCount() {
        return mSongInfos.size();
    }

    class SongViewHolder extends RecyclerView.ViewHolder {
        private ItemRowSongBinding mBinding;
        public SongViewHolder(@NonNull ItemRowSongBinding binding) {
            super(binding.getRoot());
            mBinding = binding;
        }
    }

    public void updateSongList(List<SongInfo> songInfos) {
        if (songInfos == null) {
            return;
        }
        mSongInfos.clear();
        mSongInfos.addAll(songInfos);
        notifyDataSetChanged();

    }
}
