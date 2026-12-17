package com.umko.servisku;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public class EditKendaraanActivity extends AppCompatActivity {

    private EditText etModel, etPlat, etWarna, etCc, etKm;
    private Spinner spMerek, spTahun;

    private final String[] merek = {"Honda", "Yamaha", "Suzuki", "Kawasaki", "Lainnya"};
    private final List<String> tahun = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_kendaraan);

        // Supaya tidak tertutup bar status dan bar navigasi sistem
        View root = findViewById(R.id.root_edit);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bar = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, bar.top, 0, bar.bottom);
            return insets;
        });

        etModel = findViewById(R.id.et_model);
        etPlat = findViewById(R.id.et_plat);
        etWarna = findViewById(R.id.et_warna);
        etCc = findViewById(R.id.et_cc);
        etKm = findViewById(R.id.et_km_sekarang);
        spMerek = findViewById(R.id.sp_merek);
        spTahun = findViewById(R.id.sp_tahun);

        // Pilihan merek
        spMerek.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, merek));

        // Pilihan tahun: dari tahun sekarang sampai 2000
        int tahunIni = Calendar.getInstance().get(Calendar.YEAR);
        for (int t = tahunIni; t >= 2000; t--) {
            tahun.add(String.valueOf(t));
        }
        spTahun.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, tahun));

        isiDariPenyimpanan();

        // Tombol kembali
        findViewById(R.id.btn_kembali).setOnClickListener(v -> finish());

        // Tombol simpan
        findViewById(R.id.btn_simpan_perubahan).setOnClickListener(v -> simpan());
    }

    // Tampilkan data yang tersimpan ke dalam formulir
    private void isiDariPenyimpanan() {
        PenyimpananKendaraan.DataKendaraan d = PenyimpananKendaraan.ambil(this);

        etModel.setText(d.model);
        etPlat.setText(d.plat);
        etWarna.setText(d.warna);
        etCc.setText(String.valueOf(d.cc));
        etKm.setText(String.valueOf(d.km));

        int posisiMerek = Arrays.asList(merek).indexOf(d.merek);
        if (posisiMerek >= 0) {
            spMerek.setSelection(posisiMerek);
        }

        int posisiTahun = tahun.indexOf(String.valueOf(d.tahun));
        if (posisiTahun >= 0) {
            spTahun.setSelection(posisiTahun);
        }
    }

    private void simpan() {
        String model = etModel.getText().toString().trim();
        String plat = etPlat.getText().toString().trim();
        String kmText = etKm.getText().toString().trim();

        if (model.isEmpty()) {
            etModel.setError("Model wajib diisi");
            return;
        }
        if (plat.isEmpty()) {
            etPlat.setError("Nomor polisi wajib diisi");
            return;
        }
        if (kmText.isEmpty()) {
            etKm.setError("Kilometer wajib diisi");
            return;
        }

        PenyimpananKendaraan.DataKendaraan d = new PenyimpananKendaraan.DataKendaraan();
        d.merek = spMerek.getSelectedItem().toString();
        d.model = model;
        d.tahun = Integer.parseInt(spTahun.getSelectedItem().toString());
        d.plat = plat;
        d.warna = etWarna.getText().toString().trim();

        try {
            String ccText = etCc.getText().toString().trim();
            d.cc = ccText.isEmpty() ? 0 : Integer.parseInt(ccText);
            d.km = Integer.parseInt(kmText);
        } catch (NumberFormatException e) {
            etKm.setError("Angka terlalu besar");
            return;
        }

        PenyimpananKendaraan.simpan(this, d);

        Toast.makeText(this, "Perubahan disimpan", Toast.LENGTH_SHORT).show();
        finish();
    }
}