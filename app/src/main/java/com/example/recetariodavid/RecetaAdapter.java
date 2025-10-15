package com.example.recetariodavid;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RecetaAdapter extends RecyclerView.Adapter<RecetaAdapter.RecetaViewHolder> {

    private List<Receta> lista;

    public RecetaAdapter(List<Receta> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public RecetaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_receta, parent, false);
        return new RecetaViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RecetaViewHolder holder, int position) {
        Receta r = lista.get(position);
        holder.tvNombre.setText(r.getNombre());
        holder.tvCategoria.setText("Categoría: " + r.getCategoria());
        holder.tvDificultad.setText(r.getDificultad());
        holder.tvTiempo.setText("Tiempo: " + r.getTiempo() + " min");
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }

    public void updateList(List<Receta> nueva) {
        this.lista = nueva;
        notifyDataSetChanged();
    }

    static class RecetaViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvCategoria, tvDificultad, tvTiempo;

        public RecetaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvCategoria = itemView.findViewById(R.id.tvCategoria);
            tvDificultad = itemView.findViewById(R.id.tvDificultad);
            tvTiempo = itemView.findViewById(R.id.tvTiempo);
        }
    }
}