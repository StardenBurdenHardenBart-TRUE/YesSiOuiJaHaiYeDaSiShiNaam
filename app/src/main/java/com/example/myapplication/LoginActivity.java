package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    EditText etEmail, etPass;
    Button btnLogin;
    TextView tvKlikDaftar;
    DatabaseHelper dbLokal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbLokal = new DatabaseHelper(this);
        etEmail = findViewById(R.id.etEmail);
        etPass = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvKlikDaftar = findViewById(R.id.tvKlikDaftar);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPass.getText().toString().trim();

            if (!email.isEmpty() && !password.isEmpty()) {
                // 1. Cek Login ke SQLite
                boolean isExist = dbLokal.checkUser(email, password);

                if (isExist) {
                    // 2. Ambil data User dari database lokal
                    String namaUser = dbLokal.getNamaByEmail(email);
                    int idUser = dbLokal.getIdByEmail(email); // Pastikan fungsi ini ada di DatabaseHelper

                    // 3. SIMPAN SESI LOGIN (SharedPreferences)
                    // Ini kunci agar Nama & ID bisa dipanggil di halaman mana saja
                    SharedPreferences sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPref.edit();
                    editor.putInt("id_user", idUser);
                    editor.putString("nama_user", namaUser);
                    editor.putString("email_user", email);
                    editor.putBoolean("is_logged_in", true);
                    editor.apply();

                    Toast.makeText(this, "Selamat Datang, " + namaUser, Toast.LENGTH_SHORT).show();

                    // 4. Pindah ke MainActivity
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Email atau Password Salah!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Isi semua bidang!", Toast.LENGTH_SHORT).show();
            }
        });

        tvKlikDaftar.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }
}