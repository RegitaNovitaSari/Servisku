package com.umko.servisku;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PenyimpananServis {

    private static final String NAMA_FILE = "servis.json";

    // Ambil semua catatan, urut dari yang terbaru
    public static List<ServisModel> ambilSemua(Context context) {
        List<ServisModel> daftar = new ArrayList<>();
        File file = new File(context.getFilesDir(), NAMA_FILE);
        if (!file.exists()) {
            return daftar;
        }

        try (FileInputStream in = new FileInputStream(file)) {
            byte[] data = new byte[(int) file.length()];
            int total = 0;
            while (total < data.length) {
                int n = in.read(data, total, data.length - total);
                if (n < 0) break;
                total += n;
            }

            JSONArray arr = new JSONArray(new String(data, 0, total, StandardCharsets.UTF_8));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                daftar.add(new ServisModel(
                        o.getLong("tanggalMillis"),
                        o.getInt("km"),
                        o.getString("jenis"),
                        o.getString("bengkel"),
                        o.getLong("biaya"),
                        o.getString("catatan"),
                        o.getString("kategori")));
            }
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }

        Collections.sort(daftar, (a, b) -> Long.compare(b.tanggalMillis, a.tanggalMillis));
        return daftar;
    }

    // Tambah satu catatan baru lalu simpan ke file
    public static void tambah(Context context, ServisModel baru) {
        List<ServisModel> daftar = ambilSemua(context);
        daftar.add(baru);
        simpanSemua(context, daftar);
    }

    private static void simpanSemua(Context context, List<ServisModel> daftar) {
        try {
            JSONArray arr = new JSONArray();
            for (ServisModel s : daftar) {
                JSONObject o = new JSONObject();
                o.put("tanggalMillis", s.tanggalMillis);
                o.put("km", s.km);
                o.put("jenis", s.jenis);
                o.put("bengkel", s.bengkel);
                o.put("biaya", s.biaya);
                o.put("catatan", s.catatan);
                o.put("kategori", s.kategori);
                arr.put(o);
            }

            File file = new File(context.getFilesDir(), NAMA_FILE);
            try (FileOutputStream out = new FileOutputStream(file)) {
                out.write(arr.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (JSONException | IOException e) {
            e.printStackTrace();
        }
    }
}