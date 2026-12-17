package com.umko.servisku;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class PenjadwalPengingat {

    private static final int INTERVAL_KM = 5000;
    private static final int KODE_OLI = 1;

    // Atur ulang alarm sesuai saklar dan catatan servis terakhir
    public static void perbarui(Context context) {
        AlarmManager am = context.getSystemService(AlarmManager.class);

        Intent intent = new Intent(context, PengingatReceiver.class);
        intent.putExtra("id", KODE_OLI);
        intent.putExtra("judul", "Waktunya ganti oli mesin");

        // Batalkan alarm lama dulu
        PendingIntent lama = PendingIntent.getBroadcast(context, KODE_OLI, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(lama);

        boolean aktif = context.getSharedPreferences("pengingat", Context.MODE_PRIVATE)
                .getBoolean("oli", true);
        if (!aktif) {
            return;
        }

        List<ServisModel> semua = PenyimpananServis.ambilSemua(context);
        if (semua.isEmpty()) {
            return;
        }

        // Target: 5.000 km atau 1 bulan dari catatan terakhir
        ServisModel terakhir = semua.get(0);
        int targetKm = terakhir.km + INTERVAL_KM;

        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(terakhir.tanggalMillis);
        target.add(Calendar.MONTH, 1);

        String tanggalTarget = new SimpleDateFormat("d MMMM yyyy", new Locale("id", "ID"))
                .format(target.getTime());

        // Notifikasi dikirim 3 hari sebelumnya, pukul 08.00
        target.add(Calendar.DAY_OF_MONTH, -3);
        target.set(Calendar.HOUR_OF_DAY, 8);
        target.set(Calendar.MINUTE, 0);
        target.set(Calendar.SECOND, 0);
        target.set(Calendar.MILLISECOND, 0);

        // Kalau waktunya sudah lewat, tidak perlu dijadwalkan
        if (target.getTimeInMillis() <= System.currentTimeMillis()) {
            return;
        }

        intent.putExtra("isi", "Servis berkala dijadwalkan pada " + tanggalTarget
                + " atau di " + targetKm + " km.");

        PendingIntent baru = PendingIntent.getBroadcast(context, KODE_OLI, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.getTimeInMillis(), baru);
    }
}