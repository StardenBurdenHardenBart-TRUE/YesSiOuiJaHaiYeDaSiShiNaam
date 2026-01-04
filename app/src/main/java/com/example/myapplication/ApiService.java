package com.example.myapplication;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Headers; // Tambahkan ini
import retrofit2.http.POST;

public interface ApiService {
    @FormUrlEncoded
    @Headers("ngrok-skip-browser-warning: true") // Tambahkan ini agar Ngrok tidak blokir Android
    @POST("simpan_pesanan.php")
    Call<ResponseModel> simpanPesanan(
            @Field("id_user") int idUser,          // TAMBAHKAN INI (Parameter ke-1)
            @Field("nama_pembeli") String namaPembeli,
            @Field("nama_makanan") String nama,
            @Field("jumlah") int jumlah,
            @Field("total_harga") int harga,
            @Field("total_kalori") int kalori
    );

    @FormUrlEncoded
    @Headers("ngrok-skip-browser-warning: true") // Tambahkan juga di sini
    @POST("registrasi.php") // Pastikan nama file sesuai di Laragon (tadi kita buat registrasi.php)
    Call<ResponseModel> registerUser(
            @Field("nama") String nama,
            @Field("email") String email,
            @Field("password") String password
    );
}