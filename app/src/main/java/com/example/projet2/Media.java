package com.example.projet2;

import android.net.Uri;

/**
 * Représente un média (vidéo ou audio) trouvé dans le MediaStore.
 */
public class Media {



    /** Identifiant du média dans le MediaStore. */
    private final long id;
    /** Adresse (Uri) permettant d'ouvrir le média. */
    private final Uri uri;
    /** Nom du fichier (DISPLAY_NAME). */
    private final String nom;
    /** Auteur du média audio (peut être null). */
    private final String auteur;
    /** Titre du média audio (peut être null). */
    private final String titre;
    /** Vrai si c'est une vidéo, faux si c'est un audio. */
    private final boolean video;

    public Media(long id, Uri uri, String nom, String auteur, String titre, boolean video) {
        this.id = id;
        this.uri = uri;
        this.nom = nom;
        this.auteur = auteur;
        this.titre = titre;
        this.video = video;
    }

    public long getId() { return id; }

    public Uri getUri() { return uri; }

    public boolean isVideo() { return video; }

    /**
     * Texte à afficher dans la liste.
     * Audio : "auteur - titre" si disponibles, sinon le nom du fichier.
     * Vidéo : le nom du fichier.
     */
    public String getTexteAffiche() {
        if (!video && auteur != null && titre != null) {
            return auteur + " - " + titre;
        }
        return nom;
    }

    public String getNom() { return nom; }

    public String getAuteur() { return auteur; }

    public String getTitre() { return titre; }
}
