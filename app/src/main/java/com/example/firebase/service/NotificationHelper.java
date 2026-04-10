package com.example.firebase.service;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;

import androidx.core.app.NotificationCompat;

import com.example.firebase.MyTicketsActivity;
import com.example.firebase.R;

public class NotificationHelper {

    private static final String CHANNEL_ID = "movie_ticket_channel";

    // Schedule notification 15 giây sau khi đặt vé
    public static void scheduleShowtimeReminder(Context context, String ticketId,
                                                 String movieTitle, String theaterName,
                                                 String date, String time) {
        long reminderTime = System.currentTimeMillis() + 15_000;

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("ticketId", ticketId);
        intent.putExtra("movieTitle", movieTitle);
        intent.putExtra("theaterName", theaterName);
        intent.putExtra("date", date);
        intent.putExtra("time", time);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                ticketId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent);
        }
    }

    public static void showImmediateNotification(Context context, String title, String body) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Nhắc giờ chiếu", NotificationManager.IMPORTANCE_HIGH);
        manager.createNotificationChannel(channel);

        Intent intent = new Intent(context, MyTicketsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                .setContentIntent(pendingIntent);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    public static class ReminderReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            String movieTitle = intent.getStringExtra("movieTitle");
            String theaterName = intent.getStringExtra("theaterName");
            String date = intent.getStringExtra("date");
            String time = intent.getStringExtra("time");

            String title = "🎬 Nhắc nhở đặt vé thành công!";
            String body = movieTitle + " | " + date + " " + time + " tại " + theaterName;

            showImmediateNotification(context, title, body);
        }
    }
}
