package com.my.messenger;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import java.io.*;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<android.net.Uri[]> files;

    @Override protected void onActivityResult(int req, int res, android.content.Intent data) {
        if (req == 1 && files != null) {
            files.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
            files = null;
        }
    }

    // Ask Android to use the highest supported display mode up to 120 Hz.
    // If the device supports only a lower refresh rate, it keeps that mode.
    private void preferHighRefreshRate() {
        if (android.os.Build.VERSION.SDK_INT < 23) return;
        try {
            android.view.Display display = getWindowManager().getDefaultDisplay();
            android.view.Display.Mode[] modes = display.getSupportedModes();
            android.view.Display.Mode best = null;
            for (android.view.Display.Mode mode : modes) {
                float rate = mode.getRefreshRate();
                if (rate <= 120.5f && (best == null || rate > best.getRefreshRate())) best = mode;
            }
            if (best != null) {
                android.view.WindowManager.LayoutParams params = getWindow().getAttributes();
                params.preferredDisplayModeId = best.getModeId();
                getWindow().setAttributes(params);
            }
        } catch (Exception ignored) { }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        preferHighRefreshRate();
        web = new WebView(this);
        web.setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        getWindow().setStatusBarColor(0xFF090B12);
        getWindow().setNavigationBarColor(0xFF090B12);
        web.setBackgroundColor(0xFF090B12);
        web.getSettings().setMediaPlaybackRequiresUserGesture(false);
        String[] perms = {"android.permission.CAMERA", "android.permission.RECORD_AUDIO", "android.permission.POST_NOTIFICATIONS"};
        startForegroundService(new android.content.Intent(this, KeepAlive.class));
        requestPermissions(perms, 2);
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onPermissionRequest(PermissionRequest r) {
                runOnUiThread(() -> r.grant(r.getResources()));
            }
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<android.net.Uri[]> cb, FileChooserParams p) {
                if (files != null) files.onReceiveValue(null);
                files = cb;
                startActivityForResult(p.createIntent(), 1);
                return true;
            }
        });
        web.addJavascriptInterface(this, "Android");
        setContentView(web);
        // Страница открывается как обычный сайт https://localhost/, чтобы вход сохранялся между запусками
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                android.net.Uri u = r.getUrl();
                if (!"localhost".equals(u.getHost())) return null;
                try {
                    if ("/index.html".equals(u.getPath()))
                        return new WebResourceResponse("text/html", "UTF-8", getAssets().open("index.html"));
                } catch (IOException e) { throw new RuntimeException(e); }
                return new WebResourceResponse("text/plain", "UTF-8", new ByteArrayInputStream(new byte[0]));
            }
        });
        web.loadUrl("https://localhost/index.html");
    }

    private volatile boolean visible;
    @Override protected void onResume() { super.onResume(); visible = true; preferHighRefreshRate(); }
    @Override protected void onPause() { visible = false; super.onPause(); }
    @Override protected void onDestroy() { stopService(new android.content.Intent(this, KeepAlive.class)); super.onDestroy(); }

    @JavascriptInterface public void notify(String id, String title, String text, boolean open, boolean vibrate) {
        if (visible && open) return;
        android.app.NotificationManager nm = getSystemService(android.app.NotificationManager.class);
        String channel = vibrate ? "msg" : "msg_quiet";
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            android.app.NotificationChannel c = new android.app.NotificationChannel(channel,
                vibrate ? "Сообщения" : "Сообщения без вибрации", android.app.NotificationManager.IMPORTANCE_HIGH);
            c.enableVibration(vibrate);
            nm.createNotificationChannel(c);
        }
        android.app.Notification.Builder b = android.os.Build.VERSION.SDK_INT >= 26
            ? new android.app.Notification.Builder(this, channel)
            : new android.app.Notification.Builder(this).setDefaults(vibrate ? -1 : android.app.Notification.DEFAULT_SOUND)
                .setPriority(android.app.Notification.PRIORITY_HIGH);
        nm.notify(id.hashCode(), b.setSmallIcon(android.R.drawable.stat_notify_chat).setContentTitle(title)
            .setContentText(text).setAutoCancel(true).setContentIntent(KeepAlive.open(this)).build());
    }

    @JavascriptInterface public void bars(String color) {
        runOnUiThread(() -> { int c = android.graphics.Color.parseColor(color);
            getWindow().setStatusBarColor(c); getWindow().setNavigationBarColor(c); });
    }

    @JavascriptInterface public void save(String b64) {
        String msg = "Фото сохранено в Загрузки";
        try {
            byte[] data = android.util.Base64.decode(b64, android.util.Base64.DEFAULT);
            String name = "luna_" + System.currentTimeMillis() + ".jpg";
            OutputStream out;
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues v = new android.content.ContentValues();
                v.put("_display_name", name);
                v.put("mime_type", "image/jpeg");
                out = getContentResolver().openOutputStream(getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, v));
            } else {
                File f = new File(getExternalFilesDir(null), name);
                out = new FileOutputStream(f);
                msg = "Сохранено: " + f.getPath();
            }
            try (OutputStream o = out) { o.write(data); }
        } catch (Exception e) { msg = "Не удалось сохранить фото"; }
        final String text = msg;
        runOnUiThread(() -> android.widget.Toast.makeText(this, text, android.widget.Toast.LENGTH_LONG).show());
    }

    @Override public void onBackPressed() {
        web.evaluateJavascript("back()", r -> { if (!"true".equals(r)) moveTaskToBack(true); });
    }
}
