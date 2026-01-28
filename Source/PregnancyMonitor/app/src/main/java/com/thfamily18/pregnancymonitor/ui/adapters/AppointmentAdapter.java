package com.thfamily18.pregnancymonitor.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.data.db.entities.Appointment;
import com.thfamily18.pregnancymonitor.databinding.ItemRowAppointmentBinding;
import com.thfamily18.pregnancymonitor.databinding.ItemRowAppointmentHeaderBinding;
import com.thfamily18.pregnancymonitor.utilities.Logger;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

public class AppointmentAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>  {
    private List<Appointment> mAppointments;
    private static final int TYPE_HEADER = 10;

    private OnItemClickListener mItemClickListener;
    // callback
    public interface OnItemClickListener {
        /**
         * Date is clicked
         * @param appointment data
         */
        void onDateClick(View v, Appointment appointment);

        /**
         * Time is clicked
         * @param appointment data
         */
        void onTimeClick(View v, Appointment appointment);

        /**
         * Row is long clicked
         * @param appointment data
         */
        boolean onLongClick(View v, Appointment appointment);

    }
    // callback

    public AppointmentAdapter (OnItemClickListener listener) {
        mItemClickListener = listener;
        mAppointments = new ArrayList<>();
    }
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Logger.d("viewType=" + viewType);
        if (viewType == TYPE_HEADER) {
            ItemRowAppointmentHeaderBinding headerBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.item_row_appointment_header, parent, false);
            return new HeaderHolder(headerBinding);
        }
        ItemRowAppointmentBinding appointmentBinding = DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.item_row_appointment, parent, false);
        return new AppointmentHolder(appointmentBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Logger.d("position=" + position);
        if (holder instanceof HeaderHolder) {
            Logger.d("holder instanceof HeaderHolder");
        } else if (holder instanceof AppointmentHolder) {
            Logger.d("holder instanceof AppointmentHolder");
            AppointmentHolder appointmentHolder = (AppointmentHolder) holder;
            Appointment appointment = mAppointments.get(position - 1);
            if (position != appointment.getPositionInList()) {
                appointment.setPositionInList(position);
            }
            appointmentHolder.mBinding.setAppointment(appointment);
            appointmentHolder.mBinding.setOnItemClick(mItemClickListener);
        }
    }

    @Override
    public int getItemCount() {
        if (mAppointments == null) {
            return 0;
        }
        return mAppointments.size() + 1;
    }

    @Override
    public int getItemViewType(int position) {
        if (position == 0) {
            return TYPE_HEADER;
        }
        return super.getItemViewType(position);
    }

    class AppointmentHolder extends RecyclerView.ViewHolder {
        private ItemRowAppointmentBinding mBinding;
        AppointmentHolder(ItemRowAppointmentBinding binding) {
            super(binding.getRoot());
            mBinding = binding;
        }
    }

    class HeaderHolder extends RecyclerView.ViewHolder {
        private ItemRowAppointmentHeaderBinding mBinding;
        HeaderHolder(ItemRowAppointmentHeaderBinding binding) {
            super(binding.getRoot());
            mBinding = binding;
        }
    }

    /**
     * Function to update list
     * @param appointments list
     */
    public void updateList(final List<Appointment> appointments) {
        if (appointments == null) {
            return;
        }
        if (mAppointments == null) {
            mAppointments = appointments;
            notifyDataSetChanged();
        }
        DiffUtil.DiffResult result = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return mAppointments.size();
            }

            @Override
            public int getNewListSize() {
                return appointments.size();
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                return mAppointments.get(oldItemPosition).getId().equals(appointments.get(newItemPosition).getId());
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                Appointment oldA = mAppointments.get(oldItemPosition);
                Appointment newA = appointments.get(newItemPosition);

                return oldA.getId().equals(newA.getId()) && oldA.getDate().equals(newA.getDate()) &&
                        oldA.getTime().equals(newA.getTime()) && oldA.getIdPregnancy() == newA.getIdPregnancy() &&
                        oldA.getPositionInList() == newA.getPositionInList();
            }

            @Nullable
            @Override
            public Object getChangePayload(int oldItemPosition, int newItemPosition) {
                Logger.d("oldItemPosition=" + oldItemPosition + ", newItemPosition=" + newItemPosition);
                return super.getChangePayload(oldItemPosition, newItemPosition);
            }
        });
        mAppointments.clear();
        mAppointments.addAll(appointments);
        result.dispatchUpdatesTo(this);
    }

    /*
     * Delete a appointment
     * @param position deleted position
     */
    public void deleteAppointment(int position) {
        if (mAppointments == null || mAppointments.size() <= 0) {
            return;
        }
        int pos = position - 1; // position in item list
        if (pos >= 0 && pos <= mAppointments.size() - 1) {
            mAppointments.remove(pos);
            // position in adapter
            notifyItemRemoved(position);
            // notify to update index;
            // position in adapter
            notifyItemRangeChanged(position, mAppointments.size());
        }
    }

    public void insertAppointment(Appointment appointment) {
        mAppointments.add(appointment);
        notifyItemInserted(mAppointments.size());
    }

    public void updateAppointment(Appointment appointment) {
        mAppointments.set(appointment.getPositionInList() - 1, appointment);
        notifyItemChanged(appointment.getPositionInList());
    }
}
