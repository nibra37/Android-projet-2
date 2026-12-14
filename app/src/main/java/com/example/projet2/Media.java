package com.example.projet2;

import android.net.Uri;

/**
 * Représente un média (vidéo ou audio) trouvé dans le MediaStore.
 * Un objet Media garde les informations nécessaires pour l'afficher
 * dans une liste et pour l'ouvrir dans le lecteur.
 *
 * @author Brandon-Lee Ouellet Daraiche
 * @version 1.0
 */
public class Media {

    /** Identifiant du média dans le MediaStore. */
    private final long id;
    /** Adresse (Uri) permettant d'ouvrir le média. */
    private final Uri uri;
    /** Nom du fichier (colonne DISPLAY_NAME). */
    private final String nom;
    /** Auteur du média audio (null si inconnu). */
    private final String auteur;
    /** Titre du média audio (null si inconnu). */
    private final String titre;
    /** Vrai si c'est une vidéo, faux si c'est un audio. */
    private final boolean video;

    /**
     * Crée un média.
     *
     * @param id     identifiant du média dans le MediaStore
     * @param uri    adresse permettant d'ouvrir le média
     * @param nom    nom du fichier
     * @param auteur auteur du média audio (null si inconnu)
     * @param titre  titre du média audio (null si inconnu)
     * @param video  vrai si c'est une vidéo, faux si c'est un audio
     */
    public Media(long id, Uri uri, String nom, String auteur, String titre, boolean video) {
        this.id = id;
        this.uri = uri;
        this.nom = nom;
        this.auteur = auteur;
        this.titre = titre;
        this.video = video;
    }

    /**
     * @return l'identifiant du média dans le MediaStore
     */
    public long getId() { return id; }

    /**
     * @return l'adresse permettant d'ouvrir le média
     */
    public Uri getUri() { return uri; }

    /**
     * @return le nom du fichier
     */
    public String getNom() { return nom; }

    /**
     * @return l'auteur du média audio, ou null s'il est inconnu
     */
    public String getAuteur() { return auteur; }

    /**
     * @return le titre du média audio, ou null s'il est inconnu
     */
    public String getTitre() { return titre; }

    /**
     * @return vrai si le média est une vidéo, faux si c'est un audio
     */
    public boolean isVideo() { return video; }

    /**
     * Donne le texte à afficher dans les listes.
     * Pour un audio : « auteur - titre » si les deux sont disponibles.
     * Sinon (audio incomplet ou vidéo) : le nom du fichier.
     *
     * @return le texte à afficher
     */
    public String getTexteAffiche() {
        if (!video && auteur != null && titre != null) {
            return auteur + " - " + titre;
        }
        return nom;
    }
}