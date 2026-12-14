package com.example.projet2;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.net.Uri;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Teste la liste des médias récents sur un vrai appareil.
 */
@RunWith(AndroidJUnit4.class)
public class RecentsManagerTest {

    private Context context;

    @Before
    public void preparer() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        // On repart d'une liste vide avant chaque test
        context.getSharedPreferences("recents", Context.MODE_PRIVATE).edit().clear().commit();
    }

    private Media creerMedia(long id) {
        return new Media(id, Uri.parse("content://test/" + id), "media" + id, null, null, true);
    }

    @Test
    public void ajouter_garde_le_media() {
        RecentsManager.ajouter(context, creerMedia(1));
        List<Media> liste = RecentsManager.charger(context);

        assertEquals(1, liste.size());
        assertEquals("media1", liste.get(0).getTexteAffiche());
    }

    @Test
    public void ajouterDeuxFois_pasDeDoublon_etRemonteEnPremier() {
        RecentsManager.ajouter(context, creerMedia(1));
        RecentsManager.ajouter(context, creerMedia(2));
        RecentsManager.ajouter(context, creerMedia(1));
        List<Media> liste = RecentsManager.charger(context);

        assertEquals(2, liste.size());
        assertEquals(1, liste.get(0).getId());
    }

    @Test
    public void maximumDixMedias() {
        for (int i = 1; i <= 12; i++) {
            RecentsManager.ajouter(context, creerMedia(i));
        }
        List<Media> liste = RecentsManager.charger(context);

        assertEquals(10, liste.size());
        assertEquals(12, liste.get(0).getId());   // le plus récent
        assertEquals(3, liste.get(9).getId());    // les médias 1 et 2 ont été retirés
    }


}
