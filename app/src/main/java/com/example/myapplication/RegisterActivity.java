package com.example.myapplication;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RegisterActivity extends AppCompatActivity {
    EditText etNama, etEmail, etPass;
    Button btnDaftar;
    DatabaseHelper dbLokal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbLokal = new DatabaseHelper(this);
        etNama = findViewById(R.id.etRegNama);
        etEmail = findViewById(R.id.etRegEmail);
        etPass = findViewById(R.id.etRegPassword);
        btnDaftar = findViewById(R.id.btnDaftar);

        btnDaftar.setOnClickListener(v -> {
            String nama = etNama.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();

            if (!nama.isEmpty() && !email.isEmpty() && !pass.isEmpty()) {
                // 1. Simpan ke Server dulu (Karena MySQL adalah database utama/pusat)
                simpanKeServer(nama, email, pass);
            } else {
                Toast.makeText(this, "Semua bidang harus diisi!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void simpanKeServer(String nama, String email, String password) {
        // GANTI KE URL NGROK (Pastikan Link ini sama dengan yang di CMD Ngrok kamu)
        String baseUrl = "https://surculose-peg-gorbelly.ngrok-free.dev/pixel_food/";

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService apiService = retrofit.create(ApiService.class);

        apiService.registerUser(nama, email, password).enqueue(new Callback<ResponseModel>() {
            @Override
            public void onResponse(Call<ResponseModel> call, Response<ResponseModel> response) {
                if (response.isSuccessful() && response.body() != null) {

                    if (response.body().getStatus().equals("success")) {
                        // 2. Jika Server Berhasil, baru simpan ke SQLite (Lokal) agar sinkron
                        dbLokal.registerUser(nama, email, password);

                        Toast.makeText(RegisterActivity.this, "Akun Berhasil Dibuat di Database!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }

                } else {
                    Log.e("SERVER_ERROR", "Respon Gagal: " + response.code());
                    Toast.makeText(RegisterActivity.this, "Server bermasalah, coba lagi nanti.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseModel> call, Throwable t) {
                Log.e("SERVER_ERROR", "Koneksi Gagal: " + t.getMessage());
                Toast.makeText(RegisterActivity.this, "Koneksi Gagal! Pastikan Ngrok Online.", Toast.LENGTH_LONG).show();
            }
        });
    }
}