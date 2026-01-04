package com.example.myapplication;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail); // Pastikan nama layout XML benar

        // 1. Inisialisasi View
        ImageView imgMakanan = findViewById(R.id.imgMakanan);
        TextView tvNama = findViewById(R.id.tvNama);
        TextView tvKalori = findViewById(R.id.tvKalori);
        TextView tvHarga = findViewById(R.id.tvHarga);

        // 2. Ambil data dari Intent (Kunci harus SAMA PERSIS dengan Adapter)
        String nama = getIntent().getStringExtra("NAMA");
        int harga = getIntent().getIntExtra("HARGA", 0);
        int kalori = getIntent().getIntExtra("KALORI", 0);
        int gambar = getIntent().getIntExtra("GAMBAR", 0);

        // 3. Tampilkan data ke View
        if (nama != null) {
            tvNama.setText(nama);
            tvHarga.setText("Rp " + harga);
            tvKalori.setText(kalori + " kkal");
            imgMakanan.setImageResource(gambar);
        }
    }
}