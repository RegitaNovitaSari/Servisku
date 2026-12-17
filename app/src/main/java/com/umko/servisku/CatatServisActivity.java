package com.umko.servisku;

import android.app.DatePickerDialog;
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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class CatatServisActivity extends AppCompatActivity {

    private EditText etTanggal, etKm, etBengkel, etBiaya, etCatatan;
    private Spinner spJenis;
    private final Calendar kalender = Calendar.getInstance();
    private final SimpleDateFormat format =
            new SimpleDateFormat("d MMMM yyyy", new Locale("id", "ID"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catat_servis);

        // Supaya tidak tertutup bar status dan bar navigasi sistem
        View root = findViewById(R.id.root_catat);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bar = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, bar.top, 0, bar.bottom);
            return insets;
        });

        etTanggal = findViewById(R.id.et_tanggal);
        etKm = findViewById(R.id.et_km);
        etBengkel = findViewById(R.id.et_bengkel);
        etBiaya = findViewById(R.id.et_biaya);
        etCatatan = findViewById(R.id.et_catatan);
        spJenis = findViewById(R.id.sp_jenis);

        // Isi pilihan jenis servis
        String[] jenis = {
                "Ganti oli mesin",
                "Servis berkala & ganti oli",
                "Ganti kampas rem depan",
                "Ganti kampas rem belakang",
                "Periksa filter udara",
                "Ganti ban",
                "Lainnya"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, jenis);
        spJenis.setAdapter(adapter);

        // Tanggal hari ini sebagai isian awal
        etTanggal.setText(format.format(kalender.getTime()));
        etTanggal.setOnClickListener(v -> tampilkanKalender());

        // Tombol kembali
        findViewById(R.id.btn_kembali).setOnClickListener(v -> finish());

        // Tombol simpan
        findViewById(R.id.btn_simpan).setOnClickListener(v -> simpan());
    }

    private void tampilkanKalender() {
        new DatePickerDialog(this, (view, tahun, bulan, hari) -> {
            kalender.set(tahun, bulan, hari);
            etTanggal.setText(format.format(kalender.getTime()));
        },
                kalender.get(Calendar.YEAR),
                kalender.get(Calendar.MONTH),
                kalender.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void simpan() {
        String kmText = etKm.getText().toString().trim();
        if (kmText.isEmpty()) {
            etKm.setError("Kilometer wajib diisi");
            return;
        }

        String biayaText = etBiaya.getText().toString().trim();
        long biaya = biayaText.isEmpty() ? 0 : Long.parseLong(biayaText);

        String jenis = spJenis.getSelectedItem().toString();

        // Oli dan servis berkala = Berkala, sisanya = Perbaikan
        String kategori = (jenis.contains("oli") || jenis.contains("berkala"))
                ? "Berkala" : "Perbaikan";

        ServisModel baru = new ServisModel(
                kalender.getTimeInMillis(),
                Integer.parseInt(kmText),
                jenis,
                etBengkel.getText().toString().trim(),
                biaya,
                etCatatan.getText().toString().trim(),
                kategori);

        PenyimpananServis.tambah(this, baru);

        int total = PenyimpananServis.ambilSemua(this).size();
        Toast.makeText(this, "Tersimpan. Total catatan: " + total,
                Toast.LENGTH_SHORT).show();
        finish();
    }
}