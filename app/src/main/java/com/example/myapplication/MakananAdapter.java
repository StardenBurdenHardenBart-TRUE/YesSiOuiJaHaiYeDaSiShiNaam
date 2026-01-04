package com.example.myapplication;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class MakananAdapter extends RecyclerView.Adapter<MakananAdapter.MakananViewHolder> {

    private final ArrayList<Makanan> listMakanan;
    private final TotalOrderListener totalOrderListener;

    public interface TotalOrderListener {
        void updateTotalOrder(int delta);
    }

    public MakananAdapter(ArrayList<Makanan> listMakanan, TotalOrderListener listener) {
        this.listMakanan = listMakanan;
        this.totalOrderListener = listener;
    }

    @NonNull
    @Override
    public MakananViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_makanan, parent, false);
        return new MakananViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MakananViewHolder holder, int position) {
        Makanan makanan = listMakanan.get(position);

        holder.tvNomor.setText(String.valueOf(position + 1));
        holder.tvNama.setText(makanan.getNama());
        holder.tvKalori.setText(makanan.getKalori() + " kkal");
        holder.tvHarga.setText("Rp " + makanan.getHarga());
        holder.imgMakanan.setImageResource(makanan.getGambar());
        holder.tvJumlah.setText(String.valueOf(makanan.getJumlah()));

        // --- TAMBAHKAN LOGIKA KLIK KE DETAIL DI SINI ---
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), DetailActivity.class);
            // Mengirim data ke DetailActivity
            intent.putExtra("NAMA", makanan.getNama());
            intent.putExtra("HARGA", makanan.getHarga());
            intent.putExtra("KALORI", makanan.getKalori());
            intent.putExtra("GAMBAR", makanan.getGambar());
            v.getContext().startActivity(intent);
        });
        // ----------------------------------------------

        // Logika tampilan tombol (Tambah vs +/-)
        if (makanan.getJumlah() > 0) {
            holder.btnTambah.setVisibility(View.GONE);
            holder.layoutJumlah.setVisibility(View.VISIBLE);
        } else {
            holder.btnTambah.setVisibility(View.VISIBLE);
            holder.layoutJumlah.setVisibility(View.GONE);
        }

        holder.btnTambah.setOnClickListener(v -> {
            makanan.setJumlah(1);
            notifyItemChanged(position);
            totalOrderListener.updateTotalOrder(1);
        });

        holder.btnPlus.setOnClickListener(v -> {
            makanan.setJumlah(makanan.getJumlah() + 1);
            holder.tvJumlah.setText(String.valueOf(makanan.getJumlah()));
            totalOrderListener.updateTotalOrder(1);
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (makanan.getJumlah() > 1) {
                makanan.setJumlah(makanan.getJumlah() - 1);
                holder.tvJumlah.setText(String.valueOf(makanan.getJumlah()));
                totalOrderListener.updateTotalOrder(-1);
            } else {
                makanan.setJumlah(0);
                notifyItemChanged(position);
                totalOrderListener.updateTotalOrder(-1);
            }
        });
    }

    @Override
    public int getItemCount() { return listMakanan.size(); }

    static class MakananViewHolder extends RecyclerView.ViewHolder {
        TextView tvNomor, tvNama, tvKalori, tvHarga, tvJumlah;
        ImageView imgMakanan;
        Button btnPlus, btnMinus, btnTambah;
        LinearLayout layoutJumlah;

        public MakananViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNomor = itemView.findViewById(R.id.tvNomor);
            tvNama = itemView.findViewById(R.id.tvNama);
            tvKalori = itemView.findViewById(R.id.tvKalori);
            tvHarga = itemView.findViewById(R.id.tvHarga);
            tvJumlah = itemView.findViewById(R.id.tvJumlah);
            imgMakanan = itemView.findViewById(R.id.imgMakanan);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnTambah = itemView.findViewById(R.id.btnTambah);
            layoutJumlah = itemView.findViewById(R.id.layoutJumlah);
        }
    }
}