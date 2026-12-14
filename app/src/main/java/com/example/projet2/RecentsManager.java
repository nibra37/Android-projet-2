package com.example.projet2;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Garde en mémoire (même après fermeture de l'app) les 10 derniers médias ouverts.
 */
public class RecentsManager {

    /** Nom du fichier de sauvegarde et clé de la liste. */
    private static final String PREFS = "recents";
    private static final String CLE_LISTE = "liste";
    /** Nombre maximum de médias gardés. */
    private static final int MAX = 10;

    /**
     * Ajoute un média en tête de liste (sans doublon, 10 maximum).
     */
    public static void ajouter(Context context, Media media) {
        List<Media> liste = charger(context);

        // Si le média est déjà dans la liste, on le retire pour le remonter en premier
        for (int i = liste.size() - 1; i >= 0; i--) {
            if (liste.get(i).getUri().equals(media.getUri())) {
                liste.remove(i);
            }
        }

        liste.add(0, media);

        while (liste.size() > MAX) {
            liste.remove(liste.size() - 1);
        }
        sauvegarder(context, liste);
    }

    /**
     * Retourne les médias récents, du plus récent au plus ancien.
     */
    public static List<Media> charger(Context context) {
        List<Media> liste = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String texte = prefs.getString(CLE_LISTE, "[]");

        try {
            JSONArray tableau = new JSONArray(texte);
            for (int i = 0; i < tableau.length(); i++) {
                JSONObject objet = tableau.getJSONObject(i);
                liste.add(new Media(
                        objet.getLong("id"),
                        Uri.parse(objet.getString("uri")),
                        objet.getString("nom"),
                        objet.optString("auteur", null),
                        objet.optString("titre", null),
                        objet.getBoolean("video")));
            }
        } catch (JSONException e) {
            // Données illisibles : on retourne une liste vide
        }
        return liste;
    }

    /**
     * Écrit la liste dans les SharedPreferences, en format JSON.
     */
    private static void sauvegarder(Context context, List<Media> liste) {
        JSONArray tableau = new JSONArray();

        try {
            for (Media media : liste) {
                JSONObject objet = new JSONObject();
                objet.put("id", media.getId());
                objet.put("uri", media.getUri().toString());
                objet.put("nom", media.getNom());
                objet.put("auteur", media.getAuteur());
                objet.put("titre", media.getTitre());
                objet.put("video", media.isVideo());
                tableau.put(objet);
            }
        } catch (JSONException e) {
            return; // Rien à sauvegarder si la conversion échoue
        }

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(CLE_LISTE, tableau.toString())
                .apply();
    }
}
