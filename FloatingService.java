package com.bolaassistant;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.View;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;

public class FloatingService extends Service {
    private WindowManager wm;
    private View bubble;

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY; }
        if (bubble != null) return START_STICKY;

        TextView button = new TextView(this);
        button.setText("B");
        button.setTextColor(Color.WHITE);
        button.setTextSize(20);
        button.setTypeface(null, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setBackgroundColor(Color.rgb(91, 76, 220));
        button.setElevation(12f);
        button.setOnClickListener(v -> {
            Intent open = new Intent(this, MainActivity.class);
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(open);
        });

        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                56, 56, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;
        params.x = 24;
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        bubble = button;
        wm.addView(bubble, params);
        return START_STICKY;
    }

    @Override public void onDestroy() {
        if (wm != null && bubble != null) wm.removeView(bubble);
        bubble = null;
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
