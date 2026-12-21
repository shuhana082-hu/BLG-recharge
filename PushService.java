package com.rechargezone.app;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class PushService extends FirebaseMessagingService {
    @Override
    public void onNewToken(String token) {
        Push.saveToken(this, token);
    }

    // অ্যাপ খোলা অবস্থায় এখানে আসে (বন্ধ থাকলে সিস্টেম নিজেই দেখায়)
    @Override
    public void onMessageReceived(RemoteMessage m) {
        String title = null, body = null;
        if (m.getNotification() != null) { title = m.getNotification().getTitle(); body = m.getNotification().getBody(); }
        if (title == null) title = m.getData().get("title");
        if (body == null) body = m.getData().get("body");
        if (title != null) Push.show(this, title, body == null ? "" : body);
    }
}
