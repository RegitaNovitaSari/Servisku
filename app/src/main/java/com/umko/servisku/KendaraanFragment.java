package com.umko.servisku;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class KendaraanFragment extends Fragment {

    private static final int INTERVAL_KM = 5000;

    private TextView tvNama, tvInfo;
    private TextView tvJenis, tvTanggal, tvBengkel, tvBiaya;
    private TextView tvKilometer, tvBerikutnya, tvTarget, btnLihatDetail;
    private ProgressBar progress;

    private final Locale indo = new Locale("id", "ID");
    private final NumberFormat angka = NumberFormat.getInstance(indo);
    private final SimpleDateFormat formatTanggal =
            new SimpleDateFormat("d MMMM yyyy", indo);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_kendaraan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvNama = view.findViewById(R.id.tv_nama_kendaraan);
        tvInfo = view.findViewById(R.id.tv_info_kendaraan);

        tvJenis = view.findViewById(R.id.tv_terakhir_jenis);
        tvTanggal = view.findViewById(R.id.tv_terakhir_tanggal);
        tvBengkel = view.findViewById(R.id.tv_terakhir_bengkel);
        tvBiaya = view.findViewById(R.id.tv_terakhir_biaya);

        tvKilometer = view.findViewById(R.id.tv_kilometer);
        tvBerikutnya = view.findViewById(R.id.tv_servis_berikutnya);
        tvTarget = view.findViewById(R.id.tv_target);
        btnLihatDetail = view.findViewById(R.id.btn_lihat_detail);
        progress = view.findViewById(R.id.progress_servis);

        btnLihatDetail.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ServisBerikutnyaActivity.class)));

        view.findViewById(R.id.btn_catat_servis).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CatatServisActivity.class)));

        view.findViewById(R.id.btn_edit).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), EditKendaraanActivity.class)));

        // "Lihat semua" membuka tab Riwayat
        view.findViewById(R.id.btn_lihat_semua).setOnClickListener(v ->
                ((MainActivity) requireActivity()).bukaTab(R.id.nav_riwayat));
    }

    // Dipanggil juga saat kembali dari layar Catat servis atau Edit kendaraan
    @Override
    public void onResume() {
        super.onResume();
        tampilkanData();
    }

    private void tampilkanData() {
        // ----- Data kendaraan (dari layar Edit kendaraan) -----
        PenyimpananKendaraan.DataKendaraan k = PenyimpananKendaraan.ambil(requireContext());
        tvNama.setText(k.merek + " " + k.model);
        tvInfo.setText(k.plat + " • " + k.tahun + " • " + k.warna);

        List<ServisModel> semua = PenyimpananServis.ambilSemua(requireContext());

        // ----- Kilometer saat ini = yang tertinggi antara data kendaraan dan catatan -----
        int kmSekarang = k.km;
        for (ServisModel s : semua) {
            if (s.km > kmSekarang) {
                kmSekarang = s.km;
            }
        }
        tvKilometer.setText(angka.format(kmSekarang) + " km");

        if (semua.isEmpty()) {
            tvJenis.setText("Belum ada catatan servis");
            tvTanggal.setText("Tekan \"Catat servis baru\" untuk memulai");
            tvBengkel.setText("-");
            tvBiaya.setText("Rp0");

            tvBerikutnya.setText("Belum ada jadwal");
            tvTarget.setText("Catat servis pertama Anda");
            progress.setProgress(0);
            btnLihatDetail.setText("Lihat detail →");
            return;
        }

        // ----- Servis terakhir (daftar sudah urut dari yang terbaru) -----
        ServisModel terakhir = semua.get(0);
        tvJenis.setText(terakhir.jenis);
        tvTanggal.setText(formatTanggal.format(new Date(terakhir.tanggalMillis))
                + "  •  " + angka.format(terakhir.km) + " km");
        tvBengkel.setText(terakhir.bengkel.isEmpty() ? "-" : terakhir.bengkel);
        tvBiaya.setText("Rp" + angka.format(terakhir.biaya));

        // ----- Servis berikutnya: 5.000 km atau 1 bulan dari catatan terakhir -----
        int targetKm = terakhir.km + INTERVAL_KM;

        Calendar kal = Calendar.getInstance();
        kal.setTimeInMillis(terakhir.tanggalMillis);
        kal.add(Calendar.MONTH, 1);
        String targetTanggal = formatTanggal.format(kal.getTime());

        tvBerikutnya.setText("Servis berkala");
        tvTarget.setText(angka.format(targetKm) + " km atau " + targetTanggal);

        // Progress: seberapa jauh dari km servis terakhir menuju target
        int jarakTempuh = kmSekarang - terakhir.km;
        int persen = (int) (jarakTempuh * 100L / INTERVAL_KM);
        if (persen < 0) persen = 0;
        if (persen > 100) persen = 100;
        progress.setProgress(persen);

        int sisa = targetKm - kmSekarang;
        String teksSisa = sisa > 0
                ? angka.format(sisa) + " km lagi"
                : "Sudah melewati target";
        btnLihatDetail.setText(teksSisa + "  ·  Lihat detail →");
    }
}