package com.bolaassistant;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.Manifest;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.View;
import android.graphics.Color;
import android.graphics.Typeface;
import android.content.ActivityNotFoundException;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int REQ_MIC = 42;
    private static final int REQ_SPEECH = 43;
    private CameraManager cameraManager;
    private String cameraId;
    private boolean torchOn = false;
    private TextView status;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        try {
            for (String id : cameraManager.getCameraIdList()) {
                if (cameraManager.getCameraCharacteristics(id).get(
                        android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) != null
                        && Boolean.TRUE.equals(cameraManager.getCameraCharacteristics(id).get(
                        android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE))) {
                    cameraId = id; break;
                }
            }
        } catch (Exception ignored) {}

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 44, 28, 28);
        root.setBackgroundColor(Color.rgb(15, 17, 28));

        TextView title = new TextView(this);
        title.setText("BOLA ASSISTANT");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        status = new TextView(this);
        status.setText("Asisten Android • siap digunakan");
        status.setTextColor(Color.LTGRAY);
        status.setPadding(0, 10, 0, 24);
        root.addView(status);

        addButton(root, "🎙  Perintah suara", v -> startVoice());
        addButton(root, "🔦  Senter ON / OFF", v -> toggleTorch());
        addButton(root, "🔔  Buka panel notifikasi", v -> {
            if (!BolaAccessibilityService.expandNotifications()) {
                status.setText("Aktifkan layanan Aksesibilitas Bola Assistant di Pengaturan.");
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        });
        addButton(root, "🔊  Volume naik", v -> adjustVolume(AudioManager.ADJUST_RAISE));
        addButton(root, "🔉  Volume turun", v -> adjustVolume(AudioManager.ADJUST_LOWER));
        addButton(root, "📶  Pengaturan Wi-Fi", v -> openSettings(Settings.ACTION_WIFI_SETTINGS));
        addButton(root, "ᛒ  Pengaturan Bluetooth", v -> openSettings(Settings.ACTION_BLUETOOTH_SETTINGS));
        addButton(root, "🌙  Pengaturan Jangan Ganggu", v -> openSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
        addButton(root, "＋  Aktifkan tombol mengambang", v -> enableFloating());
        addButton(root, "⚙  Semua izin & pengaturan", v -> openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                "package:" + getPackageName()));

        TextView note = new TextView(this);
        note.setText("\nCatatan: Wi-Fi/Bluetooth dan Jangan Ganggu dibuka lewat Pengaturan Android. Panel notifikasi memerlukan izin Aksesibilitas. Tombol mengambang memerlukan izin tampil di atas aplikasi lain.");
        note.setTextColor(Color.GRAY);
        note.setTextSize(12);
        root.addView(note);
        setContentView(root);
    }

    private void addButton(LinearLayout root, String label, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(action);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = 8;
        root.addView(b, p);
    }

    private void toggleTorch() {
        if (cameraId == null) { status.setText("Flash tidak ditemukan di perangkat."); return; }
        try {
            torchOn = !torchOn;
            cameraManager.setTorchMode(cameraId, torchOn);
            status.setText(torchOn ? "Senter menyala." : "Senter mati.");
        } catch (CameraAccessException | SecurityException e) {
            status.setText("Tidak bisa mengubah senter. Periksa izin kamera.");
        }
    }

    private void adjustVolume(int direction) {
        AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI);
    }

    private void openSettings(String action) { openSettings(action, null); }
    private void openSettings(String action, String data) {
        Intent i = new Intent(action);
        if (data != null) i.setData(android.net.Uri.parse(data));
        try { startActivity(i); } catch (Exception e) { status.setText("Menu pengaturan tidak tersedia."); }
    }

    private void enableFloating() {
        if (!Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:" + getPackageName()));
            startActivity(i);
        } else {
            startService(new Intent(this, FloatingService.class));
            status.setText("Tombol B mengambang aktif.");
        }
    }

    private void startVoice() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Ucapkan perintah, misalnya nyalakan senter");
        try { startActivityForResult(i, REQ_SPEECH); }
        catch (ActivityNotFoundException e) { status.setText("Layanan pengenal suara tidak tersedia."); }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SPEECH && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results == null || results.isEmpty()) return;
            String command = results.get(0).toLowerCase(Locale.ROOT);
            status.setText("Perintah: " + command);
            if (command.contains("senter") || command.contains("flash")) toggleTorch();
            else if (command.contains("notifikasi")) {
                if (!BolaAccessibilityService.expandNotifications())
                    status.setText("Aktifkan Aksesibilitas untuk membuka notifikasi.");
            } else if (command.contains("volume naik")) adjustVolume(AudioManager.ADJUST_RAISE);
            else if (command.contains("volume turun")) adjustVolume(AudioManager.ADJUST_LOWER);
            else if (command.contains("wifi")) openSettings(Settings.ACTION_WIFI_SETTINGS);
            else if (command.contains("bluetooth")) openSettings(Settings.ACTION_BLUETOOTH_SETTINGS);
            else status.setText("Perintah belum dikenali. Coba: senter, notifikasi, volume naik, Wi-Fi.");
        }
    }
}
