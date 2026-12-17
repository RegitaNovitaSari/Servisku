package com.umko.servisku;

import android.content.Context;
import android.content.SharedPreferences;

public class PenyimpananKendaraan {

    private static final String NAMA_PREF = "kendaraan";

    public static class DataKendaraan {
        public String merek;
        public String model;
        public int tahun;
        public String plat;
        public String warna;
        public int cc;
        public int km;
    }

    // Ambil data kendaraan. Kalau belum pernah disimpan, pakai data awal.
    public static DataKendaraan ambil(Context context) {
        SharedPreferences pref =
                context.getSharedPreferences(NAMA_PREF, Context.MODE_PRIVATE);

        DataKendaraan d = new DataKendaraan();
        d.merek = pref.getString("merek", "Honda");
        d.model = pref.getString("model", "Vario 160");
        d.tahun = pref.getInt("tahun", 2023);
        d.plat = pref.getString("plat", "B 4821 SJT");
        d.warna = pref.getString("warna", "Putih");
        d.cc = pref.getInt("cc", 160);
        d.km = pref.getInt("km", 12450);
        return d;
    }

    public static void simpan(Context context, DataKendaraan d) {
        context.getSharedPreferences(NAMA_PREF, Context.MODE_PRIVATE)
                .edit()
                .putString("merek", d.merek)
                .putString("model", d.model)
                .putInt("tahun", d.tahun)
                .putString("plat", d.plat)
                .putString("warna", d.warna)
                .putInt("cc", d.cc)
                .putInt("km", d.km)
                .apply();
    }
}