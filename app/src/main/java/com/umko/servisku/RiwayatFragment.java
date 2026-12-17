package com.umko.servisku;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RiwayatFragment extends Fragment {

    private LinearLayout daftar;
    private TextView tvKosong, tvTotalServis, tvTotalBiaya;
    private TextView chipSemua, chipBerkala, chipPerbaikan;
    private String filter = "Semua";

    private final Locale indo = new Locale("id", "ID");
    private final NumberFormat angka = NumberFormat.getInstance(indo);
    private final SimpleDateFormat formatTanggal = new SimpleDateFormat("d MMM yyyy", indo);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_riwayat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        daftar = view.findViewById(R.id.daftar_riwayat);
        tvKosong = view.findViewById(R.id.tv_kosong);
        tvTotalServis = view.findViewById(R.id.tv_total_servis);
        tvTotalBiaya = view.findViewById(R.id.tv_total_biaya);
        chipSemua = view.findViewById(R.id.chip_semua);
        chipBerkala = view.findViewById(R.id.chip_berkala);
        chipPerbaikan = view.findViewById(R.id.chip_perbaikan);

        chipSemua.setOnClickListener(v -> pilihFilter("Semua"));
        chipBerkala.setOnClickListener(v -> pilihFilter("Berkala"));
        chipPerbaikan.setOnClickListener(v -> pilihFilter("Perbaikan"));
    }

    // Dipanggil juga saat kembali dari layar Catat servis
    @Override
    public void onResume() {
        super.onResume();
        tampilkanData();
    }

    private void pilihFilter(String baru) {
        filter = baru;
        tampilkanData();
    }

    private void aturChip(TextView chip, boolean aktif) {
        chip.setBackgroundResource(aktif ? R.drawable.bg_chip_aktif : R.drawable.bg_chip_pasif);
        chip.setTextColor(requireContext().getColor(aktif ? R.color.putih : R.color.teks_abu));
    }

    private void tampilkanData() {
        aturChip(chipSemua, filter.equals("Semua"));
        aturChip(chipBerkala, filter.equals("Berkala"));
        aturChip(chipPerbaikan, filter.equals("Perbaikan"));

        List<ServisModel> semua = PenyimpananServis.ambilSemua(requireContext());

        // Ringkasan dihitung dari semua catatan
        long totalBiaya = 0;
        for (ServisModel s : semua) {
            totalBiaya += s.biaya;
        }
        tvTotalServis.setText(semua.size() + " kali");
        tvTotalBiaya.setText("Rp" + angka.format(totalBiaya));

        // Daftar mengikuti filter
        daftar.removeAllViews();
        int tampil = 0;
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (ServisModel s : semua) {
            if (!filter.equals("Semua") && !s.kategori.equals(filter)) {
                continue;
            }

            View item = inflater.inflate(R.layout.item_riwayat, daftar, false);
            ((TextView) item.findViewById(R.id.tv_tanggal_km)).setText(
                    formatTanggal.format(new Date(s.tanggalMillis))
                            + "  •  " + angka.format(s.km) + " km");
            ((TextView) item.findViewById(R.id.tv_kategori)).setText(s.kategori);
            ((TextView) item.findViewById(R.id.tv_jenis)).setText(s.jenis);
            ((TextView) item.findViewById(R.id.tv_bengkel)).setText(
                    s.bengkel.isEmpty() ? "-" : s.bengkel);
            ((TextView) item.findViewById(R.id.tv_biaya)).setText("Rp" + angka.format(s.biaya));

            daftar.addView(item);
            tampil++;
        }

        tvKosong.setVisibility(tampil == 0 ? View.VISIBLE : View.GONE);
    }
}