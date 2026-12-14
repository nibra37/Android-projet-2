package com.example.projet2;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

/**
 * Écran principal : trois onglets (Récents, Vidéo, Audio) qui affichent
 * une liste de médias. Toucher un média l'ouvre dans le lecteur.
 *
 * @author Brandon-Lee Ouellet Daraiche
 * @version 1.0
 */
public class MainActivity extends AppCompatActivity {

    /** Numéro de l'onglet des médias récents. */
    private static final int ONGLET_RECENTS = 0;
    /** Numéro de l'onglet des vidéos. */
    private static final int ONGLET_VIDEOS = 1;
    /** Numéro de l'onglet des audios. */
    private static final int ONGLET_AUDIOS = 2;

    /** Onglet actuellement affiché (Récents par défaut). */
    private int ongletCourant = ONGLET_RECENTS;
    /** Adaptateur de la liste de médias. */
    private MediaAdapter adapter;

    /** Demande les permissions de lecture des médias, puis rafraîchit la liste. */
    private final ActivityResultLauncher<String[]> demandeur =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    resultat -> rafraichir());

    /**
     * Prépare l'écran, la liste et les boutons d'onglets, puis demande les permissions.
     *
     * @param savedInstanceState état sauvegardé de l'activité (non utilisé)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.page_recent);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MediaAdapter(this, new ArrayList<>(), media -> {
            RecentsManager.ajouter(this, media);
            Intent intent = new Intent(this, PlayerActivity.class);
            intent.setData(media.getUri());
            intent.putExtra(PlayerActivity.EXTRA_TITRE, media.getTexteAffiche());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        findViewById(R.id.btn_recent).setOnClickListener(v -> afficherRecents());
        findViewById(R.id.btn_video).setOnClickListener(v -> afficherVideos());
        findViewById(R.id.btn_audio).setOnClickListener(v -> afficherAudios());

        demanderPermissions();
    }

    /**
     * Demande la permission de lire les vidéos et les audios.
     * Android 13 et plus utilise des permissions séparées.
     */
    private void demanderPermissions() {
        if (Build.VERSION.SDK_INT >= 33) {
            demandeur.launch(new String[]{
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_AUDIO});
        } else {
            demandeur.launch(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE});
        }
    }

    /**
     * Réaffiche l'onglet courant (utile au retour du lecteur et après la permission).
     */
    private void rafraichir() {
        if (ongletCourant == ONGLET_VIDEOS) {
            afficherVideos();
        } else if (ongletCourant == ONGLET_AUDIOS) {
            afficherAudios();
        } else {
            afficherRecents();
        }
    }

    /**
     * Affiche les 10 derniers médias ouverts.
     */
    private void afficherRecents() {
        ongletCourant = ONGLET_RECENTS;
        adapter.setMedias(RecentsManager.charger(this));
    }

    /**
     * Affiche les vidéos de l'appareil.
     */
    private void afficherVideos() {
        ongletCourant = ONGLET_VIDEOS;
        adapter.setMedias(MediaRepository.chargerVideos(this));
    }

    /**
     * Affiche les audios de l'appareil.
     */
    private void afficherAudios() {
        ongletCourant = ONGLET_AUDIOS;
        adapter.setMedias(MediaRepository.chargerAudios(this));
    }

    /**
     * Rafraîchit la liste quand l'utilisateur revient sur cet écran.
     */
    @Override
    protected void onResume() {
        super.onResume();
        rafraichir();
    }
}