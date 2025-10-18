package com.example.meuleitorreal;

import com.example.meuleitorreal.Musica;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MusicaAdapter extends RecyclerView.Adapter<MusicaAdapter.MusicaViewHolder> {

    private List<Musica> listaMusicas;
    private OnItemClickListener listener;
    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public MusicaAdapter(List<Musica> listaMusicas, OnItemClickListener listener) {
        this.listaMusicas = listaMusicas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MusicaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_musica, parent, false);
        return new MusicaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MusicaViewHolder holder, int position) {
        Musica musica = listaMusicas.get(position);
        holder.bind(musica, position, listener);
    }

    @Override
    public int getItemCount() {
        return listaMusicas.size();
    }

    static class MusicaViewHolder extends RecyclerView.ViewHolder {
        private TextView textTitulo, textArtista, textDuracao;

        public MusicaViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitulo = itemView.findViewById(R.id.text_titulo);
            textArtista = itemView.findViewById(R.id.text_artista);
            textDuracao = itemView.findViewById(R.id.text_duracao);
        }

        public void bind(Musica musica, int position, OnItemClickListener listener) {
            textTitulo.setText(musica.getTitulo());
            textArtista.setText(musica.getArtista());
            textDuracao.setText(formatarTempo(musica.getDuracao()));

            itemView.setOnClickListener(v -> listener.onItemClick(position));
        }

        private String formatarTempo(long milissegundos) {
            long minutos = (milissegundos / 1000) / 60;
            long segundos = (milissegundos / 1000) % 60;
            return String.format("%d:%02d", minutos, segundos);
        }
    }
}