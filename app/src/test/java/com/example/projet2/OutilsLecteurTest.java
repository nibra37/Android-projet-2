package com.example.projet2;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class OutilsLecteurTest {

    private static final int DUREE = 60000;

    @Test
    public void reculer_enleveDixSecondes() {
        assertEquals(20000, OutilsLecteur.calculerPosition(30000, -10000, DUREE));
    }

    @Test
    public void avancer_ajouteDixSecondes() {
        assertEquals(15000, OutilsLecteur.calculerPosition(5000, 10000, DUREE));
    }
}
