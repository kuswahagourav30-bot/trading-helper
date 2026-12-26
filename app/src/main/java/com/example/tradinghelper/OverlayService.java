package com.example.tradinghelper;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private LinearLayout panel;
    private boolean on = false;

    @Override
    public void onCreate() {
        super.onCreate();
        startAsForeground();

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 40;
        params.y = 200;

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.argb(230, 25, 25, 35));
        panel.setPadding(24, 24, 24, 24);

        TextView status = new TextView(this);
        status.setText("☰ Trading Helper: OFF");
        status.setTextColor(Color.WHITE);
        status.setPadding(0, 16, 0, 16);

        Button toggle = new Button(this);
        toggle.setText("ON");
        toggle.setOnClickListener(v -> {
            on = !on;
            status.setText(on ? "☰ Trading Helper: ON" : "☰ Trading Helper: OFF");
            toggle.setText(on ? "OFF" : "ON");
        });

        Button close = new Button(this);
        close.setText("बंद करें");
        close.setOnClickListener(v -> stopSelf());

        // ऊपर की पट्टी पकड़कर विंडो खिसकाएँ
        final float[] touch = new float[2];
        final int[] origin = new int[2];
        status.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                touch[0] = e.getRawX();
                touch[1] = e.getRawY();
                origin[0] = params.x;
                origin[1] = params.y;
            } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                params.x = origin[0] + (int) (e.getRawX() - touch[0]);
                params.y = origin[1] + (int) (e.getRawY() - touch[1]);
                windowManager.updateViewLayout(panel, params);
            }
            return true;
        });

        panel.addView(status);
        panel.addView(toggle);
        panel.addView(close);
        windowManager.addView(panel, params);
    }

    private void startAsForeground() {
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(
                "helper", "Trading Helper", NotificationManager.IMPORTANCE_LOW));
        Notification note = new Notification.Builder(this, "helper")
                .setContentTitle("Trading Helper चालू है")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, note, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(1, note);
        }
    }

    @Override
    public void onDestroy() {
        if (panel != null) windowManager.removeView(panel);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
