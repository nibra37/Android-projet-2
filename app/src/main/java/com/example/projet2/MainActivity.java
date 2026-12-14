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

public class MainActivity extends AppCompatActivity {
    /** Liste à l'écran. */

    /** Numéros des onglets. */
    private static final int ONGLET_RECENTS = 0;
    private static final int ONGLET_VIDEOS = 1;
    private static final int ONGLET_AUDIOS = 2;

    /** Onglet actuellement affiché (Récents par défaut). */
    private int ongletCourant = ONGLET_RECENTS;
    private RecyclerView recyclerView;
    /** Adaptateur de la liste. */
    private MediaAdapter adapter;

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
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MediaAdapter(this, new ArrayList<>(), media -> {
            RecentsManager.ajouter(this, media);   // <-- nouvelle ligne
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
    private final ActivityResultLauncher<String[]> demandeur =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    resultat -> rafraichir());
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

    private void afficherRecents() {
        ongletCourant = ONGLET_RECENTS;
        adapter.setMedias(RecentsManager.charger(this));
    }

    private void afficherVideos() {
        ongletCourant = ONGLET_VIDEOS;
        adapter.setMedias(MediaRepository.chargerVideos(this));
    }

    private void afficherAudios() {
        ongletCourant = ONGLET_AUDIOS;
        adapter.setMedias(MediaRepository.chargerAudios(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        rafraichir();
    }
}