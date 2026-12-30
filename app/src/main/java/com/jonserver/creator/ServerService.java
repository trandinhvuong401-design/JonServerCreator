
package com.jonserver.creator;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

public class ServerService extends Service {

    public static final String ACTION_START =
        "com.jonserver.creator.START";

    public static final String ACTION_STOP =
        "com.jonserver.creator.STOP";

    private static final String CHANNEL = "jonserver_status";
    private static final int NOTIFICATION_ID = 41;

    @Override
    public void onCreate() {
        super.onCreate();

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel =
                new NotificationChannel(
                    CHANNEL,
                    "JonServer Status",
                    NotificationManager.IMPORTANCE_LOW
                );

            getSystemService(NotificationManager.class)
                .createNotificationChannel(channel);
        }
    }

    @Override
    public int onStartCommand(
        Intent intent,
        int flags,
        int startId
    ) {

        if (intent == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        String action = intent.getAction();

        if (ACTION_STOP.equals(action)) {
            Log.i("JonServer", "Server stop requested");
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        }

        if (ACTION_START.equals(action)) {

            String edition =
                intent.getStringExtra("edition");

            int port = intent.getIntExtra("port", 25565);
            int ram = intent.getIntExtra("ram", 2048);
            int players = intent.getIntExtra("players", 10);

            startForeground(
                NOTIFICATION_ID,
                createNotification("Đang kiểm tra engine...")
            );

            Log.i("JonServer",
                "Edition: " + edition);

            Log.i("JonServer",
                "Port: " + port);

            Log.i("JonServer",
                "RAM: " + ram);

            Log.i("JonServer",
                "Players: " + players);

            Log.w("JonServer",
                "Minecraft engine chưa được tích hợp.");
        }

        return START_NOT_STICKY;
    }

    private Notification createNotification(String message) {

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(this, CHANNEL);
        } else {
            builder = new Notification.Builder(this);
        }

        return builder
            .setContentTitle("JonServer Creator")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .build();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
