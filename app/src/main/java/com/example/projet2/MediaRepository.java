package com.example.projet2;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import java.util.ArrayList;
import java.util.List;

/**
 * Lit les vidéos et les audios du MediaStore.
 */
public class MediaRepository {

    /**
     * Retourne la liste des vidéos de l'appareil.
     */
    public static List<Media> chargerVideos(Context context) {
        List<Media> liste = new ArrayList<>();
        Uri collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        String[] colonnes = {
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME
        };

        try (Cursor curseur = context.getContentResolver().query(
                collection, colonnes, null, null,
                MediaStore.Video.Media.DISPLAY_NAME + " ASC")) {

            while (curseur != null && curseur.moveToNext()) {
                long id = curseur.getLong(0);
                String nom = curseur.getString(1);
                Uri uri = ContentUris.withAppendedId(collection, id);
                liste.add(new Media(id, uri, nom, null, null, true));
            }
        }
        return liste;
    }

    /**
     * Retourne la liste des audios de l'appareil.
     */
    public static List<Media> chargerAudios(Context context) {
        List<Media> liste = new ArrayList<>();
        Uri collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] colonnes = {
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.TITLE
        };

        try (Cursor curseur = context.getContentResolver().query(
                collection, colonnes, null, null,
                MediaStore.Audio.Media.DISPLAY_NAME + " ASC")) {

            while (curseur != null && curseur.moveToNext()) {
                long id = curseur.getLong(0);
                String nom = curseur.getString(1);
                String auteur = nettoyer(curseur.getString(2));
                String titre = nettoyer(curseur.getString(3));
                Uri uri = ContentUris.withAppendedId(collection, id);
                liste.add(new Media(id, uri, nom, auteur, titre, false));
            }
        }
        return liste;
    }

    /**
     * Android met "<unknown>" quand l'info est absente : on le remplace par null.
     */
    private static String nettoyer(String valeur) {
        if (valeur == null || valeur.equals(MediaStore.UNKNOWN_STRING)) {
            return null;
        }
        return valeur;
    }
}