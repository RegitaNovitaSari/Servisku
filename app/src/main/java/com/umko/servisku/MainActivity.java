package com.umko.servisku;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Supaya isi layar tidak tertutup bar status di atas
        View wadah = findViewById(R.id.wadah_fragment);
        ViewCompat.setOnApplyWindowInsetsListener(wadah, (v, insets) -> {
            Insets bar = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(0, bar.top, 0, 0);
            return insets;
        });

        BottomNavigationView navigasi = findViewById(R.id.navigasi_bawah);
        navigasi.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_kendaraan) {
                tampilkan(new KendaraanFragment());
                return true;
            } else if (id == R.id.nav_riwayat) {
                tampilkan(new RiwayatFragment());
                return true;
            } else if (id == R.id.nav_pengingat) {
                tampilkan(new PengingatFragment());
                return true;
            }
            return false;
        });

        // Layar pertama saat aplikasi dibuka
        if (savedInstanceState == null) {
            navigasi.setSelectedItemId(R.id.nav_kendaraan);
        }
    }

    // Jadwalkan ulang notifikasi setiap kali kembali ke layar utama
    @Override
    protected void onResume() {
        super.onResume();
        PenjadwalPengingat.perbarui(this);
    }

    // Dipakai fragment untuk berpindah tab
    public void bukaTab(int idMenu) {
        BottomNavigationView navigasi = findViewById(R.id.navigasi_bawah);
        navigasi.setSelectedItemId(idMenu);
    }

    private void tampilkan(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.wadah_fragment, fragment)
                .commit();
    }
}