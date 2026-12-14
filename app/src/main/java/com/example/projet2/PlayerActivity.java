package com.example.projet2;

import android.database.Cursor;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Écran du lecteur : lit une vidéo ou un audio et offre les contrôles de base
 * (lecture, pause, arrêt, sauts de 10 secondes), l'option de répétition
 * (sauvegardée) et l'option d'écran qui reste allumé.
 * Le média à lire est reçu par l'Uri de l'intent, ce qui permet aussi
 * de l'ouvrir depuis une autre application.
 *
 * @author Brandon-Lee Ouellet Daraiche
 * @version 1.0
 */
public class PlayerActivity extends AppCompatActivity {

    /** Clé pour transmettre le titre du média à cette activité. */
    public static final String EXTRA_TITRE = "titre";
    /** Durée d'un saut avant ou arrière, en millisecondes. */
    private static final int SAUT_MS = 10000;
    /** Nom du fichier de réglages. */
    private static final String PREFS = "reglages";
    /** Clé de l'option de répétition dans les réglages. */
    private static final String CLE_REPETER = "repeter";

    /** Composant qui lit la vidéo ou l'audio. */
    private VideoView videoView;
    /** Adresse du média à lire. */
    private Uri uriMedia;
    /** Vrai si la lecture a été arrêtée complètement. */
    private boolean arrete = false;
    /** Vrai si le média doit recommencer quand il se termine. */
    private boolean repeter;
    /** Vrai si l'écran doit rester allumé pendant la lecture. */
    private boolean ecranAllume = false;
    /** Lecteur interne du VideoView (sert à activer la répétition). */
    private MediaPlayer lecteur;
    /** Bouton de l'option de répétition. */
    private Button btnRepeter;
    /** Bouton de l'option d'écran allumé. */
    private Button btnEcran;

    /**
     * Prépare l'écran, branche les boutons et démarre la lecture.
     *
     * @param savedInstanceState état sauvegardé de l'activité (non utilisé)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        videoView = findViewById(R.id.video_view);
        uriMedia = getIntent().getData();

        // Titre : transmis par la liste, ou cherché si le média vient d'une autre application
        String nomMedia = getIntent().getStringExtra(EXTRA_TITRE);
        if (nomMedia == null) {
            nomMedia = trouverNom(uriMedia);
        }
        TextView titre = findViewById(R.id.texte_titre);
        titre.setText(nomMedia);

        // Contrôles de lecture
        findViewById(R.id.btn_retour).setOnClickListener(v -> finish());
        findViewById(R.id.btn_play_pause).setOnClickListener(v -> basculerPause());
        findViewById(R.id.btn_stop).setOnClickListener(v -> arreter());
        findViewById(R.id.btn_reculer).setOnClickListener(v -> deplacer(-SAUT_MS));
        findViewById(R.id.btn_avancer).setOnClickListener(v -> deplacer(SAUT_MS));

        // Relire l'option de répétition sauvegardée
        repeter = getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(CLE_REPETER, false);

        // Appliquer la répétition à chaque nouveau média préparé
        videoView.setOnPreparedListener(mp -> {
            lecteur = mp;
            mp.setLooping(repeter);
        });

        // Options
        btnRepeter = findViewById(R.id.btn_repeter);
        btnEcran = findViewById(R.id.btn_ecran);
        btnRepeter.setOnClickListener(v -> basculerRepetition());
        btnEcran.setOnClickListener(v -> basculerEcranAllume());
        afficherEtatBoutons();

        lancerLecture();
    }

    /**
     * Cherche le nom d'un média venant d'une autre application.
     * Si le nom est introuvable, la fin de l'adresse est utilisée.
     *
     * @param uri adresse du média
     * @return le nom du média
     */
    private String trouverNom(Uri uri) {
        try (Cursor curseur = getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (curseur != null && curseur.moveToFirst()) {
                return curseur.getString(0);
            }
        } catch (Exception e) {
            // Pas de nom disponible : on utilise la solution de rechange
        }
        return uri.getLastPathSegment();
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
     * Met en pause si le média joue, reprend sinon.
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
        lecteur = null; // Le lecteur interne est libéré par l'arrêt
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
        int position = OutilsLecteur.calculerPosition(
                videoView.getCurrentPosition(), decalageMs, duree);
        videoView.seekTo(position);
    }

    /**
     * Active ou désactive la répétition et sauvegarde le choix.
     */
    private void basculerRepetition() {
        repeter = !repeter;
        getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean(CLE_REPETER, repeter)
                .apply();

        if (lecteur != null) {
            lecteur.setLooping(repeter);
        }
        afficherEtatBoutons();
    }

    /**
     * Empêche ou permet la mise en veille de l'écran
     * pendant que l'écran du lecteur est affiché.
     */
    private void basculerEcranAllume() {
        ecranAllume = !ecranAllume;
        if (ecranAllume) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        afficherEtatBoutons();
    }

    /**
     * Met à jour le texte des boutons d'options pour montrer leur état.
     */
    private void afficherEtatBoutons() {
        btnRepeter.setText(repeter ? "🔁 Répéter : oui" : "🔁 Répéter : non");
        btnEcran.setText(ecranAllume ? "🔒 Écran allumé : oui" : "🔒 Écran allumé : non");
    }

    /**
     * Met le média en pause quand l'utilisateur quitte l'écran.
     */
    @Override
    protected void onPause() {
        super.onPause();
        videoView.pause();
    }
}