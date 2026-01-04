package com.example.myapplication;

import java.io.Serializable;

/**
 * Mengimplementasikan Serializable agar objek Makanan bisa dikirim
 * melalui Intent.putExtra ke Activity lain.
 */
public class Makanan implements Serializable {

    private String nama;
    private int kalori;
    private int harga;
    private int gambar;
    private int jumlah; // Untuk menyimpan berapa banyak item ini dipesan

    public Makanan(String nama, int kalori, int harga, int gambar) {
        this.nama = nama;
        this.kalori = kalori;
        this.harga = harga;
        this.gambar = gambar;
        this.jumlah = 0; // Default awal adalah 0
    }

    public String getNama() {
        return nama;
    }

    public int getKalori() {
        return kalori;
    }

    public int getHarga() {
        return harga;
    }

    public int getGambar() {
        return gambar;
    }

    // Getter dan Setter untuk jumlah pesanan
    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }
}