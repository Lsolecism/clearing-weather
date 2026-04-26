package com.example.weather.ui;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class CustomBroadcastReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action.equals("com.example.CUSTOM_ACTION")) {
            String message = intent.getStringExtra("message");
            Toast.makeText(context, "Received message: " + message, Toast.LENGTH_SHORT).show();
        }
    }
}