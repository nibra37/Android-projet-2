package com.example.projet2;

import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Écran du lecteur : lit une vidéo ou un audio et offre les contrôles de base.
 */
public class PlayerActivity extends AppCompatActivity {

    /** Clé pour transmettre le titre du média à cette activité. */
    public static final String EXTRA_TITRE = "titre";
    /** Durée d'un saut avant ou arrière, en millisecondes. */
    private static final int SAUT_MS = 10000;

    /** Composant qui lit la vidéo ou l'audio. */
    private VideoView videoView;
    /** Adresse du média à lire. */
    private Uri uriMedia;
    /** Vrai si la lecture a été arrêtée complètement. */
    private boolean arrete = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        videoView = findViewById(R.id.video_view);
        uriMedia = getIntent().getData();

        TextView titre = findViewById(R.id.texte_titre);
        titre.setText(getIntent().getStringExtra(EXTRA_TITRE));

        findViewById(R.id.btn_retour).setOnClickListener(v -> finish());
        findViewById(R.id.btn_play_pause).setOnClickListener(v -> basculerPause());
        findViewById(R.id.btn_stop).setOnClickListener(v -> arreter());
        findViewById(R.id.btn_reculer).setOnClickListener(v -> deplacer(-SAUT_MS));
        findViewById(R.id.btn_avancer).setOnClickListener(v -> deplacer(SAUT_MS));

        lancerLecture();
    }

    /**
     * Démarre la lecture depuis le début.
     */
    private void lancerLecture() {
        videoView.setVideoURI(uriMedia);
        videoView.start();
        arrete = false;
    }

    /**
     * Pause si le média joue, reprend sinon.
     * Si la lecture était arrêtée, elle recommence au début.
     */
    private void basculerPause() {
        if (arrete) {
            lancerLecture();
        } else if (videoView.isPlaying()) {
            videoView.pause();
        } else {
            videoView.start();
        }
    }

    /**
     * Arrête complètement la lecture.
     */
    private void arreter() {
        videoView.stopPlayback();
        arrete = true;
    }

    /**
     * Avance ou recule dans le média.
     *
     * @param decalageMs nombre de millisecondes à ajouter (négatif pour reculer)
     */
    private void deplacer(int decalageMs) {
        int duree = videoView.getDuration();
        if (arrete || duree < 0) {
            return; // Rien à déplacer
        }
        int position = videoView.getCurrentPosition() + decalageMs;
        position = Math.max(0, Math.min(position, duree));
        videoView.seekTo(position);
    }

    @Override
    protected void onPause() {
        super.onPause();
        videoView.pause(); // Évite que le média joue quand on quitte l'écran
    }
}