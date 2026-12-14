package com.example.projet2;

/**
 * Petits calculs du lecteur, sans dépendance à Android (faciles à tester).
 */
public class OutilsLecteur {

    /**
     * Calcule la nouvelle position après un saut, en restant entre 0 et la durée.
     *
     * @param position   position actuelle en millisecondes
     * @param decalageMs saut en millisecondes (négatif pour reculer)
     * @param duree      durée totale du média en millisecondes
     * @return la nouvelle position
     */
    public static int calculerPosition(int position, int decalageMs, int duree) {
        int nouvellePosition = position + decalageMs;
        return Math.max(0, Math.min(nouvellePosition, duree));
    }
}