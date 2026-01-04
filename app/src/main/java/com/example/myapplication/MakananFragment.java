package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MakananFragment extends Fragment {

    RecyclerView recyclerView;
    ArrayList<Makanan> listMakanan;
    LinearLayout keranjangLayout;
    TextView tvTotalOrder;
    Button btnCheckout;
    int totalOrder = 0;

    // Database Lokal
    DatabaseHelper dbLokal;

    public MakananFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_makanan, container, false);

        // Inisialisasi Database Lokal
        dbLokal = new DatabaseHelper(getContext());

        recyclerView = view.findViewById(R.id.rvMakanan);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        keranjangLayout = view.findViewById(R.id.keranjangLayout);
        tvTotalOrder = view.findViewById(R.id.tvTotalOrder);
        btnCheckout = view.findViewById(R.id.btnCheckout);

        // Inisialisasi Data Makanan
        listMakanan = new ArrayList<>();
        listMakanan.add(new Makanan("Burger", 500, 15000, R.drawable.burgar));
        listMakanan.add(new Makanan("Cake", 450, 12000, R.drawable.cake));
        listMakanan.add(new Makanan("Ayam Bakar", 200, 13000, R.drawable.ayam_bakar));
        listMakanan.add(new Makanan("Pizza", 300, 45000, R.drawable.pizza));
        listMakanan.add(new Makanan("Ramen", 250, 50000, R.drawable.ramen));
        listMakanan.add(new Makanan("Spicy Ramen", 300, 52000, R.drawable.spicyramen));
        listMakanan.add(new Makanan("Rice Bowl", 195, 15000, R.drawable.ricebowl));
        listMakanan.add(new Makanan("Sandwich", 110, 10000, R.drawable.sandwich));

        MakananAdapter adapter = new MakananAdapter(listMakanan, delta -> {
            totalOrder += delta;
            if (totalOrder < 0) totalOrder = 0;
            tvTotalOrder.setText(totalOrder + " Pesanan");
            keranjangLayout.setVisibility(totalOrder > 0 ? View.VISIBLE : View.GONE);
        });
        recyclerView.setAdapter(adapter);

        // LOGIKA CHECKOUT
        btnCheckout.setOnClickListener(v -> {
            ArrayList<Makanan> daftarPesanan = new ArrayList<>();
            int totalHarga = 0;
            StringBuilder detailItemTeks = new StringBuilder();

            for (Makanan m : listMakanan) {
                if (m.getJumlah() > 0) {
                    daftarPesanan.add(m);
                    totalHarga += (m.getHarga() * m.getJumlah());
                    detailItemTeks.append(m.getNama()).append("(").append(m.getJumlah()).append("), ");
                }
            }

            if (!daftarPesanan.isEmpty()) {
                // 👉 AMBIL DATA USER DARI SESSION (SharedPreferences)
                SharedPreferences sharedPref = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
                String namaUser = sharedPref.getString("nama_user", "Pelanggan Pixel");
                int idUser = sharedPref.getInt("id_user", 0);

                // 1. Simpan ke Database Lokal (SQLite)
                boolean berhasil = dbLokal.simpanPesanan(namaUser, totalHarga, detailItemTeks.toString());

                if (berhasil) {
                    Toast.makeText(getContext(), "Pesanan Berhasil Disimpan Lokal!", Toast.LENGTH_SHORT).show();

                    // 2. Kirim ke KonfirmasiPesananActivity untuk dikirim ke MySQL
                    Intent intent = new Intent(getContext(), KonfirmasiPesananActivity.class);
                    intent.putExtra("LIST_PESANAN", daftarPesanan);
                    intent.putExtra("NAMA_USER", namaUser);
                    intent.putExtra("ID_USER", idUser);
                    intent.putExtra("TOTAL_HARGA", totalHarga);
                    startActivity(intent);
                } else {
                    Toast.makeText(getContext(), "Gagal simpan ke DB Lokal!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return view;
    }
}