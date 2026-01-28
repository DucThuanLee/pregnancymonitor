package com.thfamily18.pregnancymonitor.ui.adapters;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.databinding.ObservableBoolean;

import com.thfamily18.pregnancymonitor.R;
import com.thfamily18.pregnancymonitor.utilities.Logger;

public class BindingAdapter {
    @androidx.databinding.BindingAdapter("selection")
    public static void setSelection(EditText edt, String text) {
        Logger.d("");
        if (text != null && !text.isEmpty()) {
            edt.setSelection(text.length());
        }
    }

    @androidx.databinding.BindingAdapter("customVisibility")
    public static void setCustomVisibility(View v, ObservableBoolean value) {
        Logger.d("");
        if (value == null) {
            return;
        }
        if (value.get()) {
            v.setVisibility(View.VISIBLE);
        } else {
            v.setVisibility(View.GONE);
        }
    }

    @androidx.databinding.BindingAdapter("customTextColor")
    public static void setCustomTextColor(TextView tv, ObservableBoolean value) {
        Logger.d("");
        if (value == null) {
            return;
        }
        if (value.get()) {
            tv.setTextColor(ContextCompat.getColor(tv.getContext(), R.color.colorPrimary));
        } else {
            tv.setTextColor(ContextCompat.getColor(tv.getContext(), android.R.color.black));
        }
    }

    /**
     * Fixed image (multiple parameters -> @BindingAdapter(value={"imageUrl", "placeholder"}, requireAll=false))
     * @param tv
     * @param value
     */
    @androidx.databinding.BindingAdapter("customDrawableStart")
    public static void setCustomDrawableStart(TextView tv, ObservableBoolean value) {
        Logger.d("");
        if (value == null) {
            return;
        }
        Drawable image;
        if (value.get()) {
            image = tv.getContext().getResources().getDrawable( R.drawable.ic_expand_less_black_48dp);
        } else {
            image = tv.getContext().getResources().getDrawable( R.drawable.ic_expand_more_black_48dp);
        }
        if (image != null) {
            Logger.d("add image");
            image.setBounds(0,0, image.getIntrinsicWidth(), image.getIntrinsicHeight());
            tv.setCompoundDrawables(image, null, null, null);
        }
    }

}
