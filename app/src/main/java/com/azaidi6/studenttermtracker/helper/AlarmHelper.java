package com.azaidi6.studenttermtracker.helper;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.azaidi6.studenttermtracker.R;

import java.util.Calendar;
import java.util.Date;

public class AlarmHelper extends BroadcastReceiver {

    public void setAlarm(Context context, Date date, String msg, int id)
    {
        Calendar cal = Calendar.getInstance();

        cal.setTime(date);

        cal.set(Calendar.HOUR_OF_DAY, 8);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(context, AlarmHelper.class);
        i.putExtra("msg", msg);
        i.putExtra("id", id);
        PendingIntent pi = PendingIntent.getBroadcast(context, id, i, PendingIntent.FLAG_IMMUTABLE);
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTime().getTime(), pi); // Millisec * Second * Minute
        Log.d("ALARM MANAGER", "Alarm set for " + id + " with message: " + msg + " at " + cal.getTime());
    }

    public void cancelAlarm(Context context, int id)
    {
        Intent i = new Intent(context, AlarmHelper.class);
        i.putExtra("id", id);
        PendingIntent sender = PendingIntent.getBroadcast(context, id, i, PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        alarmManager.cancel(sender);
    }

    @Override
    public void onReceive(Context context, Intent intent) {

        if(intent.hasExtra("msg") & intent.hasExtra("id")) {
            String msg = intent.getStringExtra("msg");
            int id = intent.getIntExtra("id", -1);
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
