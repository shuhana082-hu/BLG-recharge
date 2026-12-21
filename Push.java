package com.rechargezone.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.google.firebase.messaging.FirebaseMessaging;

/** নোটিফিকেশনের সহায়ক কোড। Firebase সেট করা না থাকলে চুপচাপ বাদ যায়, অ্যাপ ক্র্যাশ করে না। */
final class Push {
    static final String CHANNEL = "orders";
    private Push() { }

    static void createChannel(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "অর্ডার ও আপডেট", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("রিচার্জ, ব্যালেন্স ও ঘোষণার নোটিফিকেশন");
            c.getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }

    static void saveToken(Context c, String token) {
        c.getSharedPreferences("push", Context.MODE_PRIVATE).edit().putString("token", token).apply();
        try { FirebaseMessaging.getInstance().subscribeToTopic("all"); } catch (Throwable ignored) { }
    }

    static String token(Context c) {
        return c.getSharedPreferences("push", Context.MODE_PRIVATE).getString("token", "");
    }

    static void fetchToken(final Context c) {
        try {
            FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) saveToken(c, task.getResult());
            });
        } catch (Throwable ignored) { /* google-services.json নেই */ }
    }

    static void show(Context c, String title, String body) {
        createChannel(c);
        Intent i = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 0, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CHANNEL) : new Notification.Builder(c);
        b.setSmallIcon(R.drawable.ic_notify).setContentTitle(title).setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setAutoCancel(true).setContentIntent(pi);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.notify((int) (System.currentTimeMillis() & 0x7fffffff), b.build());
    }
}
