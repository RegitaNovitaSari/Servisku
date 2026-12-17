package com.umko.servisku;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ServisBerikutnyaActivity extends AppCompatActivity {

    private static final int INTERVAL_KM = 5000;

    private TextView tvNama, tvInfoKm, tvLabelHari, tvJenis, tvTargetKm, tvTargetTanggal;

    private final Locale indo = new Locale("id", "ID");
    private final NumberFormat angka = NumberFormat.getInstance(indo);
    private final SimpleDateFormat formatTanggal =
            new SimpleDateFormat("d MMM yyyy", indo);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_servis_berikutnya);

        // Supaya tidak tertutup bar status dan bar navigasi sistem
        View root = findViewById(R.id.root_servis);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bar = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, bar.top, 0, bar.bottom);
            return insets;
        });

        tvNama = findViewById(R.id.tv_nama);
        tvInfoKm = findViewById(R.id.tv_info_km);
        tvLabelHari = findViewById(R.id.tv_label_hari);
        tvJenis = findViewById(R.id.tv_jenis_berikutnya);
        tvTargetKm = findViewById(R.id.tv_target_km);
        tvTargetTanggal = findViewById(R.id.tv_target_tanggal);

        // Tombol kembali
        findViewById(R.id.btn_kembali).setOnClickListener(v -> finish());

        // Tombol catat servis sekarang
        findViewById(R.id.btn_catat_sekarang).setOnClickListener(v ->
                startActivity(new Intent(this, CatatServisActivity.class)));
    }

    // Dipanggil juga saat kembali dari layar Catat servis
    @Override
    protected void onResume() {
        super.onResume();
        tampilkanData();
    }

    private void tampilkanData() {
        // Data kendaraan (dari layar Edit kendaraan)
        PenyimpananKendaraan.DataKendaraan k = PenyimpananKendaraan.ambil(this);
        tvNama.setText(k.merek + " " + k.model);

        List<ServisModel> semua = PenyimpananServis.ambilSemua(this);

        // Kilometer saat ini = yang tertinggi antara data kendaraan dan catatan
        int kmSekarang = k.km;
        for (ServisModel s : semua) {
            if (s.km > kmSekarang) {
                kmSekarang = s.km;
            }
        }
        tvInfoKm.setText(k.plat + "  •  " + angka.format(kmSekarang) + " km saat ini");

        if (semua.isEmpty()) {
            tvLabelHari.setText("BELUM ADA JADWAL");
            tvJenis.setText("Catat servis pertama");
            tvTargetKm.setText("-");
            tvTargetTanggal.setText("-");
            return;
        }

        // Daftar sudah urut dari yang terbaru
        ServisModel terakhir = semua.get(0);

        // Target: 5.000 km atau 1 bulan dari catatan terakhir
        int targetKm = terakhir.km + INTERVAL_KM;

        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(terakhir.tanggalMillis);
        target.add(Calendar.MONTH, 1);

        tvJenis.setText("Servis berkala");
        tvTargetKm.setText(angka.format(targetKm) + " km");
        tvTargetTanggal.setText(formatTanggal.format(target.getTime()));

        // Hitung sisa hari sampai tanggal target
        Calendar hariIni = Calendar.getInstance();
        hariIni.set(Calendar.HOUR_OF_DAY, 0);
        hariIni.set(Calendar.MINUTE, 0);
        hariIni.set(Calendar.SECOND, 0);
        hariIni.set(Calendar.MILLISECOND, 0);

        target.set(Calendar.HOUR_OF_DAY, 0);
        target.set(Calendar.MINUTE, 0);
        target.set(Calendar.SECOND, 0);
        target.set(Calendar.MILLISECOND, 0);

        long selisih = target.getTimeInMillis() - hariIni.getTimeInMillis();
        long sisaHari = Math.round(selisih / (1000.0 * 60 * 60 * 24));

        if (sisaHari > 0) {
            tvLabelHari.setText("DALAM " + sisaHari + " HARI");
        } else if (sisaHari == 0) {
            tvLabelHari.setText("HARI INI");
        } else {
            tvLabelHari.setText("TERLAMBAT " + (-sisaHari) + " HARI");
        }
    }
}