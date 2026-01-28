package com.thfamily18.pregnancymonitor.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.db.entities.Pregnancy;
import com.thfamily18.pregnancymonitor.databinding.ItemRowFooterBinding;
import com.thfamily18.pregnancymonitor.databinding.ItemRowPregnancyListBinding;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

public class PregnancyAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private List<Pregnancy> mPregnancyList;
    private static final int TYPE_FOOTER = 11;

    private OnItemClickListener mItemClickListener;
    // callback
    public interface OnItemClickListener {
        /**
         * row is clicked
         * @param pregnancy data
         */
        void onPregnancyClick(Pregnancy pregnancy);

        /**
         * row is clicked
         * @param pregnancy data
         */
        boolean onPregnancyLongClick(Pregnancy pregnancy);

        /**
         * User click Delete button
         * @param pregnancy
         */
        void onDeleteClick(Pregnancy pregnancy);

        /**
         * User click edit button
         */
        void onEditClick(Pregnancy pregnancy);

        /**
         * User click add button
         * @param v view is click
         */
        void onAddClick(View v);
    }
    // callback

    public PregnancyAdapter (OnItemClickListener listener) {
        mItemClickListener = listener;
        mPregnancyList = new ArrayList<>();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        Logger.d("i=" + i);
        if (i == TYPE_FOOTER) {
            ItemRowFooterBinding footerBinding = DataBindingUtil.inflate(LayoutInflater.from(viewGroup.getContext()), R.layout.item_row_footer, viewGroup, false);
            return new FooterHolder(footerBinding);
        }
        ItemRowPregnancyListBinding itemRowPregnancyListBinding = DataBindingUtil.inflate(LayoutInflater.from(viewGroup.getContext()), R.layout.item_row_pregnancy_list, viewGroup, false);
        return new PregnancyHolder(itemRowPregnancyListBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
        Logger.d("i=" + i);
        if (viewHolder instanceof FooterHolder) {
            FooterHolder footerHolder = (FooterHolder) viewHolder;
            footerHolder.mBinding.setOnItemClick(mItemClickListener);
        } else if (viewHolder instanceof PregnancyHolder) {
            PregnancyHolder pregnancyHolder = (PregnancyHolder) viewHolder;
            Pregnancy pregnancy = mPregnancyList.get(i);
            pregnancyHolder.mBinding.setPregnancy(pregnancy);
            pregnancyHolder.mBinding.setOnItemClick(mItemClickListener);
        }
    }

    @Override
    public int getItemCount() {
        if (mPregnancyList == null) {
            return 0;
        }
        return mPregnancyList.size() + 1;
    }

    @Override
    public int getItemViewType(int position) {
        if (position == mPregnancyList.size()) {
            return TYPE_FOOTER;
        }
        return super.getItemViewType(position);
    }

    class PregnancyHolder extends RecyclerView.ViewHolder {
        private ItemRowPregnancyListBinding mBinding;
        PregnancyHolder(ItemRowPregnancyListBinding binding) {
            super(binding.getRoot());
            mBinding = binding;
        }
    }

    class FooterHolder extends RecyclerView.ViewHolder {
        private ItemRowFooterBinding mBinding;
        FooterHolder(ItemRowFooterBinding binding) {
            super(binding.getRoot());
            mBinding = binding;
        }
    }

    /**
     * Function to update list
     * @param pregnancies list
     */
    public void updateList(final List<Pregnancy> pregnancies) {
        if (pregnancies == null) {
            return;
        }
        mPregnancyList = pregnancies;
        // update all
        notifyDataSetChanged();
//        if (mPregnancyList == null) {
//            mPregnancyList = pregnancies;
//            notifyDataSetChanged();
//        }
//        DiffUtil.DiffResult result = DiffUtil.calculateDiff(new DiffUtil.Callback() {
//            @Override
//            public int getOldListSize() {
//                return mPregnancyList.size();
//            }
//
//            @Override
//            public int getNewListSize() {
//                return pregnancies.size();
//            }
//
//            @Override
//            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
//                return mPregnancyList.get(oldItemPosition).getId() == pregnancies.get(newItemPosition).getId();
//            }
//
//            @Override
//            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
//                Pregnancy oldP = mPregnancyList.get(oldItemPosition);
//                Pregnancy newP = pregnancies.get(newItemPosition);
//
//                return oldP.getId() == newP.getId() && oldP.getName().equals(newP.getName());
//            }
//        });
//        mPregnancyList = pregnancies;
//        result.dispatchUpdatesTo(this);
    }
}
