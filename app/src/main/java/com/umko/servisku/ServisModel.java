package com.umko.servisku;

public class ServisModel {
    public long tanggalMillis;
    public int km;
    public String jenis;
    public String bengkel;
    public long biaya;
    public String catatan;
    public String kategori; // "Berkala" atau "Perbaikan"

    public ServisModel(long tanggalMillis, int km, String jenis, String bengkel,
                       long biaya, String catatan, String kategori) {
        this.tanggalMillis = tanggalMillis;
        this.km = km;
        this.jenis = jenis;
        this.bengkel = bengkel;
        this.biaya = biaya;
        this.catatan = catatan;
        this.kategori = kategori;
    }
}