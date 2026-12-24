package com.my.messenger;

import android.app.*;
import android.content.*;
import android.os.*;

// Держит приложение в памяти, чтобы сообщения приходили, пока оно свёрнуто
public class KeepAlive extends Service {
    static PendingIntent open(Context c) {
        Intent i = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(c, 0, i, PendingIntent.FLAG_IMMUTABLE);
    }

    @Override public int onStartCommand(Intent intent, int flags, int id) {
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel("bg", "Фоновая работа", NotificationManager.IMPORTANCE_MIN));
            b = new Notification.Builder(this, "bg");
        } else b = new Notification.Builder(this);
        startForeground(1, b.setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle("Luna ждёт сообщения").setContentIntent(open(this)).build());
        return START_NOT_STICKY;
    }

    @Override public IBinder onBind(Intent i) { return null; }
}
