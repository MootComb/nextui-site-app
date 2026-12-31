package com.MootComb.NextUI;

import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.JavascriptInterface;

import org.json.JSONObject;

public class PushBridge {

    private final Context ctx;

    public PushBridge(Context ctx) {
        this.ctx = ctx;
    }

    @JavascriptInterface
    public String getSubscription() {
        SharedPreferences sp = ctx.getSharedPreferences("push", Context.MODE_PRIVATE);
        String endpoint = sp.getString("endpoint", "");
        String p256dh = sp.getString("p256dh", "");
        String auth = sp.getString("auth", "");
        try {
            JSONObject sub = new JSONObject();
            sub.put("endpoint", endpoint);
            JSONObject keys = new JSONObject();
            keys.put("p256dh", p256dh);
            keys.put("auth", auth);
            sub.put("keys", keys);
            return sub.toString();
        } catch (Exception e) {
            return "{}";
        }
    }

    @JavascriptInterface
    public void requestPermission() {
        if (ctx instanceof MainActivity) {
            ((MainActivity) ctx).runOnUiThread(() ->
                    ((MainActivity) ctx).requestNotificationPermissionPublic());
        }
    }

    @JavascriptInterface
    public void showNotification(String title, String body, String url) {
        NotificationHelper.show(ctx, title, body, url);
    }
}
