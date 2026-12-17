package com.umko.servisku;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

public class PengingatReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "pengingat_servis";

    // Dipanggil sistem saat waktu alarm tiba
    @Override
    public void onReceive(Context context, Intent intent) {
        tampilkan(context,
                intent.getIntExtra("id", 1),
                intent.getStringExtra("judul"),
                intent.getStringExtra("isi"));
    }

    public static void tampilkan(Context context, int id, String judul, String isi) {
        // Android 13 ke atas butuh izin notifikasi
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        NotificationManager nm = context.getSystemService(NotificationManager.class);

        // Android 8 ke atas butuh channel
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Pengingat servis", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Pengingat jadwal servis kendaraan");
            nm.createNotificationChannel(channel);
        }

        // Ketuk notifikasi = buka aplikasi
        Intent buka = new Intent(context, MainActivity.class);
        buka.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(context, 0, buka,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String teksJudul = judul == null ? "Pengingat servis" : judul;
        String teksIsi = isi == null ? "" : isi;

        Notification n = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_pengingat)
                .setContentTitle(teksJudul)
                .setContentText(teksIsi)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(teksIsi))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();

        nm.notify(id, n);
    }
}