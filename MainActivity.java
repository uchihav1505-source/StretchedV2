package com.hypper.aimassist;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int OVERLAY_REQUEST = 410;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        showScreen();
    }

    private void showScreen() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(36, 48, 36, 36);
        layout.setBackgroundColor(0xFF10131B);

        TextView title = new TextView(this);
        title.setText("HYPPER AIM ASSIST");
        title.setTextSize(24);
        title.setTextColor(0xFFFFFFFF);
        layout.addView(title);

        TextView note = new TextView(this);
        note.setText("Floating configuration panel. This build provides visual controls only; it does not read game memory, move the camera, or automate aiming.");
        note.setTextSize(14);
        note.setTextColor(0xFFB8C2D8);
        note.setPadding(0, 18, 0, 24);
        layout.addView(note);

        Button start = new Button(this);
        start.setText("OPEN FLOATING PANEL");
        start.setOnClickListener(v -> requestOverlay());
        layout.addView(start);

        Button close = new Button(this);
        close.setText("CLOSE PANEL");
        close.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));
        layout.addView(close);

        setContentView(layout);
    }

    private void requestOverlay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Intent permission = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(permission, OVERLAY_REQUEST);
            return;
        }
        startService(new Intent(this, OverlayService.class));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OVERLAY_REQUEST && (Build.VERSION.SDK_INT < Build.VERSION_CODES.M
                || Settings.canDrawOverlays(this))) {
            startService(new Intent(this, OverlayService.class));
        }
    }
}
