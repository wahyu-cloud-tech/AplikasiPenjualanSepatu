package com.rasimin.sepatu.model;

import java.util.Objects;

/**
 * Model data produk sepatu.
 * Kolom diselaraskan dengan tabel MySQL: products
 * (kode, nama, kategori, merek, warna, ukuran, harga, stok)
 */
public class Product {

    private String  kode;      // PRIMARY KEY (VARCHAR(20))
    private String  nama;
    private String  kategori;
    private String  merek;
    private String  warna;
    private Integer ukuran;    // EU size (boleh null)
    private Double  harga;     // dalam rupiah
    private Integer stok;

    public Product() {
    }

    public Product(String kode, String nama, String kategori, String merek,
                   String warna, Integer ukuran, Double harga, Integer stok) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.merek = merek;
        this.warna = warna;
        this.ukuran = ukuran;
        this.harga = harga;
        this.stok = stok;
    }

    // ---------- Getter & Setter ----------
    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = kode; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getMerek() { return merek; }
    public void setMerek(String merek) { this.merek = merek; }

    public String getWarna() { return warna; }
    public void setWarna(String warna) { this.warna = warna; }

    public Integer getUkuran() { return ukuran; }
    public void setUkuran(Integer ukuran) { this.ukuran = ukuran; }

    public Double getHarga() { return harga; }
    public void setHarga(Double harga) { this.harga = harga; }

    public Integer getStok() { return stok; }
    public void setStok(Integer stok) { this.stok = stok; }

    // ---------- Helper ----------
    /** Teks yang enak dibaca untuk JComboBox/list. */
    @Override
    public String toString() {
        String sUkuran = (ukuran == null ? "-" : String.valueOf(ukuran));
        return nama + " (" + kode + ") • " + merek + " • EU " + sUkuran;
    }

    /** Kesetaraan berbasis 'kode' sebagai identifier unik. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        Product product = (Product) o;
        return Objects.equals(kode, product.kode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kode);
    }

    /** Validasi ringan (opsional, dipanggil saat simpan). */
    public void validate() {
        if (kode == null || kode.isBlank()) throw new IllegalArgumentException("Kode produk wajib diisi.");
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama produk wajib diisi.");
        if (harga == null || harga < 0)     throw new IllegalArgumentException("Harga tidak valid.");
        if (stok  == null || stok  < 0)     throw new IllegalArgumentException("Stok tidak valid.");
    }
}
