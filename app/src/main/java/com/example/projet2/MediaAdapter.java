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
 * Les vidéos ont une miniature, les audios une icône.
 *
 * @author Brandon-Lee Ouellet Daraiche
 * @version 1.0
 */
public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.MediaViewHolder> {

    /**
     * Permet à l'activité de savoir quel média a été touché.
     */
    public interface OnMediaClickListener {
        /**
         * Appelée quand l'utilisateur touche un média de la liste.
         *
         * @param media le média touché
         */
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

    /**
     * Crée l'adaptateur.
     *
     * @param context  contexte de l'application
     * @param medias   médias à afficher au départ
     * @param listener action à faire quand un média est touché
     */
    public MediaAdapter(Context context, List<Media> medias, OnMediaClickListener listener) {
        this.context = context;
        this.medias = medias;
        this.listener = listener;
    }

    /**
     * Remplace la liste affichée.
     *
     * @param nouveauxMedias les nouveaux médias à afficher
     */
    public void setMedias(List<Media> nouveauxMedias) {
        this.medias = nouveauxMedias;
        notifyDataSetChanged();
    }

    /**
     * Crée la vue d'une ligne de la liste.
     *
     * @param parent   la liste qui contiendra la ligne
     * @param viewType type de la ligne (un seul type ici)
     * @return le conteneur de vues de la ligne
     */
    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(context).inflate(R.layout.item_media, parent, false);
        return new MediaViewHolder(vue);
    }

    /**
     * Remplit une ligne avec les informations d'un média.
     *
     * @param holder   la ligne à remplir
     * @param position position du média dans la liste
     */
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
     * Une icône par défaut est affichée en attendant.
     *
     * @param holder la ligne où afficher la miniature
     * @param media  la vidéo dont on veut la miniature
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

    /**
     * @return le nombre de médias affichés
     */
    @Override
    public int getItemCount() {
        return medias.size();
    }

    /**
     * Garde en mémoire les vues d'une ligne pour éviter de les chercher à chaque fois.
     */
    static class MediaViewHolder extends RecyclerView.ViewHolder {
        /** Image d'aperçu (miniature ou icône). */
        ImageView apercu;
        /** Texte du média (nom, ou auteur et titre). */
        TextView texte;

        /**
         * Retrouve les vues d'une ligne.
         *
         * @param vue la vue de la ligne
         */
        MediaViewHolder(View vue) {
            super(vue);
            apercu = vue.findViewById(R.id.image_apercu);
            texte = vue.findViewById(R.id.texte_media);
        }
    }
}