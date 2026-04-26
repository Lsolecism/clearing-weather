package com.example.weather.ui;

import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.example.weather.R;

import java.util.ArrayList;
import java.util.List;

public class DateEventAdapter extends BaseQuickAdapter<String, BaseViewHolder> {

    public DateEventAdapter(List<String> itemList) {
        super(R.layout.layout_add_date_event_item, new ArrayList<>(itemList));
    }

    @Override
    protected void convert(BaseViewHolder holder, String item) {
        TextView tvEvent = holder.getView(R.id.tv_event);
        if (tvEvent != null) {
            tvEvent.setText(item);
        }
    }
}