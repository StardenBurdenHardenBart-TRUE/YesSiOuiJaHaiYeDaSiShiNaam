package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class KonfirmasiPesananActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_konfirmasi_pemesanan);

        TextView tvRingkasan = findViewById(R.id.tvRingkasanPesanan);
        Button btnProses = findViewById(R.id.btnProsesSekarang);
        LinearLayout containerGambar = findViewById(R.id.containerGambar);

        // Ambil data pesanan dari Intent
        ArrayList<Makanan> listPesanan = (ArrayList<Makanan>) getIntent().getSerializableExtra("LIST_PESANAN");

        // AMBIL DATA DARI SHAREDPREFERENCES (User yang sedang Login)
        SharedPreferences sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int idUser = sharedPref.getInt("id_user", 0);
        String namaUserLogin = sharedPref.getString("nama_user", "Guest");

        if (listPesanan != null && !listPesanan.isEmpty()) {
            StringBuilder detailTeks = new StringBuilder();
            int totalHargaKeseluruhan = 0;

            detailTeks.append("PELANGGAN: ").append(namaUserLogin).append("\n\n");

            for (Makanan m : listPesanan) {
                // Tampilkan gambar secara dinamis
                ImageView img = new ImageView(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(150, 150);
                params.setMargins(10, 0, 10, 0);
                img.setLayoutParams(params);
                img.setImageResource(m.getGambar());
                containerGambar.addView(img);

                int subTotalHarga = m.getHarga() * m.getJumlah();
                int subTotalKalori = m.getKalori() * m.getJumlah();

                detailTeks.append(m.getNama()).append(" x").append(m.getJumlah()).append("\n");
                detailTeks.append("  ").append(subTotalKalori).append(" kkal | Rp ").append(subTotalHarga).append("\n\n");

                totalHargaKeseluruhan += subTotalHarga;
            }

            detailTeks.append("----------------------------\n");
            detailTeks.append("TOTAL HARGA  : Rp ").append(totalHargaKeseluruhan);
            tvRingkasan.setText(detailTeks.toString());
        }

        btnProses.setOnClickListener(v -> {
            // URL NGROK (Pastikan ganti jika link di CMD berubah)
            String baseUrl = "https://surculose-peg-gorbelly.ngrok-free.dev/pixel_food/";

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            ApiService apiService = retrofit.create(ApiService.class);

            if (listPesanan != null) {
                for (Makanan m : listPesanan) {
                    // Kirim data ke database PIXEL
                    apiService.simpanPesanan(
                            idUser,         // ID Akun dari SharedPreferences
                            namaUserLogin,  // Nama Akun dari SharedPreferences
                            m.getNama(),
                            m.getJumlah(),
                            m.getHarga() * m.getJumlah(),
                            m.getKalori() * m.getJumlah()
                    ).enqueue(new Callback<ResponseModel>() {
                        @Override
                        public void onResponse(Call<ResponseModel> call, Response<ResponseModel> response) {
                            if (response.isSuccessful()) {
                                Log.d("SUCCESS", "Berhasil simpan: " + m.getNama());
                            } else {
                                Log.e("SERVER_ERROR", "Error Code: " + response.code());
                            }
                        }

                        @Override
                        public void onFailure(Call<ResponseModel> call, Throwable t) {
                            Log.e("ERROR", "Koneksi Gagal: " + t.getMessage());
                        }
                    });
                }
            }

            Toast.makeText(this, "Pesanan Sedang Diproses!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}