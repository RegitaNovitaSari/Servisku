package com.umko.servisku;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.switchmaterial.SwitchMaterial;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class PengingatFragment extends Fragment {

    private static final String NAMA_PREF = "pengingat";
    private static final int INTERVAL_KM = 5000;

    private SharedPreferences pref;
    private TextView tvNama, tvOliSisa, tvOliTarget;

    private final Locale indo = new Locale("id", "ID");
    private final NumberFormat angka = NumberFormat.getInstance(indo);
    private final SimpleDateFormat formatTanggal =
            new SimpleDateFormat("d MMMM yyyy", indo);

    // Permintaan izin notifikasi (Android 13 ke atas)
    private final ActivityResultLauncher<String> mintaIzin =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    diberi -> {
                        if (!diberi) {
                            Toast.makeText(requireContext(),
                                    "Izin notifikasi ditolak, pengingat tidak akan muncul",
                                    Toast.LENGTH_LONG).show();
                        }
                    });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pengingat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        pref = requireContext().getSharedPreferences(NAMA_PREF, Context.MODE_PRIVATE);

        tvNama = view.findViewById(R.id.tv_nama_kendaraan);
        tvOliSisa = view.findViewById(R.id.tv_oli_sisa);
        tvOliTarget = view.findViewById(R.id.tv_oli_target);

        aturSaklar(view.findViewById(R.id.sw_oli), "oli", true);
        aturSaklar(view.findViewById(R.id.sw_pajak), "pajak", true);
        aturSaklar(view.findViewById(R.id.sw_km), "km", false);

        mintaIzinNotifikasi();
    }

    // Dipanggil juga saat kembali dari layar lain
    @Override
    public void onResume() {
        super.onResume();
        tampilkanData();
    }

    private boolean sudahAdaIzin() {
        return Build.VERSION.SDK_INT < 33
                || ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void mintaIzinNotifikasi() {
        if (!sudahAdaIzin()) {
            mintaIzin.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    // Pulihkan posisi saklar yang tersimpan, lalu simpan dan jadwalkan saat diubah
    private void aturSaklar(SwitchMaterial saklar, String kunci, boolean awal) {
        saklar.setChecked(pref.getBoolean(kunci, awal));
        saklar.setOnCheckedChangeListener((CompoundButton tombol, boolean aktif) -> {
            pref.edit().putBoolean(kunci, aktif).apply();
            if (aktif) {
                mintaIzinNotifikasi();
            }
            PenjadwalPengingat.perbarui(requireContext());
        });
    }

    private void tampilkanData() {
        // Nama kendaraan mengikuti data dari layar Edit kendaraan
        PenyimpananKendaraan.DataKendaraan k = PenyimpananKendaraan.ambil(requireContext());
        tvNama.setText(k.merek + " " + k.model + "  •  " + k.plat);

        List<ServisModel> semua = PenyimpananServis.ambilSemua(requireContext());

        if (semua.isEmpty()) {
            tvOliSisa.setText("Belum ada jadwal");
            tvOliTarget.setText("Catat servis pertama Anda");
            return;
        }

        // Daftar sudah urut dari yang terbaru
        ServisModel terakhir = semua.get(0);

        // Target: 5.000 km atau 1 bulan dari catatan terakhir
        int targetKm = terakhir.km + INTERVAL_KM;

        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(terakhir.tanggalMillis);
        target.add(Calendar.MONTH, 1);

        tvOliTarget.setText(formatTanggal.format(target.getTime())
                + "  •  " + angka.format(targetKm) + " km");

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
            tvOliSisa.setText(sisaHari + " hari lagi");
        } else if (sisaHari == 0) {
            tvOliSisa.setText("Hari ini");
        } else {
            tvOliSisa.setText("Terlambat " + (-sisaHari) + " hari");
        }
    }
}