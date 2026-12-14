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
                    resultat -> chargerLesMedias());

    private void demanderPermissions() {
        if (Build.VERSION.SDK_INT >= 33) {
            demandeur.launch(new String[]{
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_AUDIO});
        } else {
            demandeur.launch(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE});
        }
    }

    private void chargerLesMedias() {
        // Temporaire : on affiche les vidéos tant que l'onglet Récents n'est pas fait (étape 5)
        afficherVideos();
    }

    private void afficherRecents() {
        // Étape 5
        adapter.setMedias(new ArrayList<>());
    }

    private void afficherVideos() {
        adapter.setMedias(MediaRepository.chargerVideos(this));
    }

    private void afficherAudios() {
        adapter.setMedias(MediaRepository.chargerAudios(this));
    }
}