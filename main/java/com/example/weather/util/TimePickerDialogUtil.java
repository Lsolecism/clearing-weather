package com.example.weather.util;

import android.app.TimePickerDialog;
import android.content.Context;
import android.widget.TimePicker;

import java.util.Calendar;

public class TimePickerDialogUtil {
    
    public interface OnTimeSelectedListener {
        void onTimeSelected(int hourOfDay, int minute);
    }
    
    public static void showTimePicker(Context context, OnTimeSelectedListener listener) {
        Calendar calendar = Calendar.getInstance();
        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
        int currentMinute = calendar.get(Calendar.MINUTE);
        
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                context,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        if (listener != null) {
                            listener.onTimeSelected(hourOfDay, minute);
                        }
                    }
                },
                currentHour,
                currentMinute,
                true // 24小时制
        );
        
        timePickerDialog.setTitle("选择时间");
        timePickerDialog.show();
    }
} 