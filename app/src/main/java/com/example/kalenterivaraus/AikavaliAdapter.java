package com.example.kalenterivaraus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AikavaliAdapter extends RecyclerView.Adapter<AikavaliAdapter.ViewHolder> {

    private List<Aikavali> aikavalit;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(Aikavali aikavali);
        void onDeleteClick(Aikavali aikavali);
    }

    public AikavaliAdapter(List<Aikavali> aikavalit, OnItemClickListener listener) {
        this.aikavalit = aikavalit;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.aikavali_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Aikavali aikavali = aikavalit.get(position);
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        String aikavaliText = dateFormat.format(new Date(aikavali.alku)) + " - " +
                dateFormat.format(new Date(aikavali.loppu));
        holder.aikavaliTextView.setText(aikavaliText);
        holder.nameTextView.setText(aikavali.nimi); // Näytä nimi

        holder.editButton.setOnClickListener(v -> listener.onEditClick(aikavali));
        holder.deleteButton.setOnClickListener(v -> listener.onDeleteClick(aikavali));

        // Tarkistetaan, onko varauksen loppuaika menneisyydessä.
        if (aikavali.loppu < System.currentTimeMillis()) {
            // Mennyt varaus: Asetetaan koko rivin läpikuultavuudeksi 50%.
            holder.itemView.setAlpha(0.5f);
        } else {
            // Tuleva varaus: Varmistetaan, että rivi on täysin näkyvä (ei läpikuultava).
            // Tämä on tärkeää, koska RecyclerView uudelleenkäyttää näkymiä.
            holder.itemView.setAlpha(1.0f);
        }
    }

    @Override
    public int getItemCount() {
        return aikavalit.size();
    }

    public void setAikavalit(List<Aikavali> aikavalit) {
        this.aikavalit = aikavalit;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView aikavaliTextView;
        TextView nameTextView;
        Button editButton;
        Button deleteButton;

        ViewHolder(View view) {
            super(view);
            aikavaliTextView = view.findViewById(R.id.aikavaliTextView);
            nameTextView = view.findViewById(R.id.nameTextView);
            editButton = view.findViewById(R.id.editButton);
            deleteButton = view.findViewById(R.id.deleteButton);
        }
    }
}
