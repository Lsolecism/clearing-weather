package com.example.weather.util;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.haibin.calendarview.CalendarView;

public class MyCalendarView  extends CalendarView {
    public String remark;

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public MyCalendarView(@NonNull Context context) {
        super(context);
    }

    public MyCalendarView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }
}
