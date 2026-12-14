package com.example.projet2;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Teste le texte affiché pour chaque média.
 */
public class MediaTest {


    @Test
    public void audioSansTitre_afficheLeNomDuFichier() {
        Media media = new Media(1, null, "chanson.mp3", "Artiste", null, false);
        assertEquals("chanson.mp3", media.getTexteAffiche());
    }

    @Test
    public void video_afficheLeNomDuFichier() {
        Media media = new Media(1, null, "film.mp4", null, null, true);
        assertEquals("film.mp4", media.getTexteAffiche());
    }
}