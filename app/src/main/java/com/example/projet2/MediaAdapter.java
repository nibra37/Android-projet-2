package com.example.projet2;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.Size;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Affiche une liste de médias (vidéos ou audios) dans un RecyclerView.
 */
public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.MediaViewHolder> {

    /** Permet à l'activité de savoir quel média a été cliqué. */
    public interface OnMediaClickListener {
        void onMediaClick(Media media);
    }

    /** Contexte utilisé pour lire les miniatures. */
    private final Context context;
    /** Médias actuellement affichés. */
    private List<Media> medias;
    /** Action à faire lors d'un clic sur un média. */
    private final OnMediaClickListener listener;
    /** Charge les miniatures hors du thread principal. */
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    /** Permet de remettre l'image dans l'interface. */
    private final Handler handler = new Handler(Looper.getMainLooper());

    public MediaAdapter(Context context, List<Media> medias, OnMediaClickListener listener) {
        this.context = context;
        this.medias = medias;
        this.listener = listener;
    }

    /**
     * Remplace la liste affichée.
     */
    public void setMedias(List<Media> nouveauxMedias) {
        this.medias = nouveauxMedias;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(context).inflate(R.layout.item_media, parent, false);
        return new MediaViewHolder(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        Media media = medias.get(position);
        holder.texte.setText(media.getTexteAffiche());
        holder.itemView.setOnClickListener(v -> listener.onMediaClick(media));

        if (media.isVideo()) {
            chargerMiniature(holder, media);
        } else {
            holder.apercu.setImageResource(android.R.drawable.ic_media_play);
        }
    }

    /**
     * Charge la miniature d'une vidéo en arrière-plan.
     */
    private void chargerMiniature(MediaViewHolder holder, Media media) {
        // Le tag permet de vérifier que la ligne n'a pas été réutilisée entre-temps
        holder.apercu.setTag(media.getId());
        holder.apercu.setImageResource(android.R.drawable.ic_menu_gallery);

        executor.execute(() -> {
            try {
                Bitmap image = context.getContentResolver()
                        .loadThumbnail(media.getUri(), new Size(160, 160), null);
                handler.post(() -> {
                    if (holder.apercu.getTag().equals(media.getId())) {
                        holder.apercu.setImageBitmap(image);
                    }
                });
            } catch (IOException e) {
                // Pas de miniature : on garde l'icône par défaut
            }
        });
    }

    @Override
    public int getItemCount() {
        return medias.size();
    }

    /** Garde les vues d'une ligne en mémoire. */
    static class MediaViewHolder extends RecyclerView.ViewHolder {
        ImageView apercu;
        TextView texte;

        MediaViewHolder(View vue) {
            super(vue);
            apercu = vue.findViewById(R.id.image_apercu);
            texte = vue.findViewById(R.id.texte_media);
        }
    }
}