package com.hypper.aimassist;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private LinearLayout panel;

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        createPanel();
    }

    private void createPanel() {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(24, 20, 24, 20);
        panel.setBackgroundColor(0xEE151B2B);

        TextView heading = new TextView(this);
        heading.setText("HYPPER • CONTROL HUB");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(17);
        panel.addView(heading);

        TextView status = new TextView(this);
        status.setText("Aim assist: UI demo only");
        status.setTextColor(0xFF9FE7C0);
        status.setPadding(0, 12, 0, 8);
        panel.addView(status);

        Button toggle = new Button(this);
        toggle.setText("VISUAL TOGGLE: OFF");
        toggle.setOnClickListener(v -> {
            boolean enabled = "VISUAL TOGGLE: OFF".contentEquals(toggle.getText());
            toggle.setText(enabled ? "VISUAL TOGGLE: ON" : "VISUAL TOGGLE: OFF");
            status.setText(enabled ? "Preset enabled (display only)" : "Preset disabled");
        });
        panel.addView(toggle);

        addSlider("Intensity (display)", 0, 100, 50);
        addSlider("Range (display)", 1, 100, 35);

        Button hide = new Button(this);
        hide.setText("CLOSE");
        hide.setOnClickListener(v -> stopSelf());
        panel.addView(hide);

        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 24;
        params.y = 120;
        windowManager.addView(panel, params);
    }

    private void addSlider(String label, int min, int max, int initial) {
        TextView text = new TextView(this);
        text.setText(label + ": " + initial);
        text.setTextColor(Color.WHITE);
        text.setPadding(0, 8, 0, 0);
        panel.addView(text);

        SeekBar seek = new SeekBar(this);
        seek.setMax(max - min);
        seek.setProgress(initial - min);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                text.setText(label + ": " + (value + min));
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        panel.addView(seek);
    }

    @Override
    public void onDestroy() {
        if (panel != null && panel.getParent() != null) windowManager.removeView(panel);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
