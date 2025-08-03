package com.azaidi6.studenttermtracker.helper;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;

import com.azaidi6.studenttermtracker.R;

public class BroadcastReceiver extends android.content.BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        //Toast.makeText(context, "Test alarm", Toast.LENGTH_SHORT).show();
        Log.d("Receiver", "id: " + intent.getIntExtra("id", 31) + "\nmsg: " + intent.getStringExtra("msg"));
        if(intent.hasExtra("msg") & intent.hasExtra("id")) {
            Log.d("Receiver", "We made it in the if statement");
            String msg = intent.getStringExtra("msg");
            int id = intent.getIntExtra("id", 0);
            NotificationChannel nc = new NotificationChannel(String.valueOf(id), "channel", NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, String.valueOf(id));
            builder.setContentTitle("Student Term Tracker");
            builder.setContentText(msg);
            builder.setSmallIcon(R.drawable.ic_launcher_foreground);
            nm.createNotificationChannel(nc);
            nm.notify(id, builder.build());
        }
    }
}
