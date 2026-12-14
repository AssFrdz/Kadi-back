package fr.miage.kadi.ticket.domain.algo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.miage.kadi.ticket.domain.model.Format;
import fr.miage.kadi.ticket.domain.model.LibelleAnalyse;
import fr.miage.kadi.ticket.domain.model.UniteFormat;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Normalisation des libellés de caisse et extraction de la marque et du format (fiche F4, étape 3). */
class NormaliseurTest {

    private final Normaliseur normaliseur = new Normaliseur();

    /** Vérifie la valeur avec compareTo : 1.5 et 1.50 sont le même format. */
    private static void assertFormat(String valeurAttendue, UniteFormat uniteAttendue, LibelleAnalyse analyse) {
        Format format = analyse.format().orElseThrow();
        assertEquals(0, new BigDecimal(valeurAttendue).compareTo(format.valeur()),
                "valeur attendue " + valeurAttendue + ", obtenue " + format.valeur());
        assertEquals(uniteAttendue, format.unite());
    }

    @Test
    void extraitFormatLiquideSansVirgule() {
        var analyse = normaliseur.analyser("COCA ZERO 15L", Map.of("coca", "coca cola"));

        assertFormat("1.5", UniteFormat.LITRE, analyse);
        assertEquals(Optional.of("coca cola"), analyse.marque());
        assertEquals("zero", analyse.nom());
    }

    @Test
    void neConfondPasLightEtLitre() {
        var analyse = normaliseur.analyser("COCA 2 LIGHT", Map.of("coca", "coca cola"));

        assertTrue(analyse.format().isEmpty());
    }

    @Test
    void extraitFormatAvecVirgule() {
        var analyse = normaliseur.analyser("EAU 1,5L", Map.of());

        assertFormat("1.5", UniteFormat.LITRE, analyse);
        assertEquals("eau", analyse.nom());
    }

    @Test
    void quinzeLSignifieUnVirguleCinqLitre() {
        var analyse = normaliseur.analyser("COCA ZERO 15L", Map.of("coca", "coca cola"));

        assertFormat("1.5", UniteFormat.LITRE, analyse);
    }

    @Test
    void unLitreResteUnLitre() {
        var analyse = normaliseur.analyser("LAIT 1L", Map.of());

        assertFormat("1", UniteFormat.LITRE, analyse);
    }

    @Test
    void extraitFormatPack() {
        var analyse = normaliseur.analyser("EAU MINERALE 6X1,5L", Map.of());

        assertFormat("1.5", UniteFormat.LITRE, analyse);
        assertEquals("eau minerale", analyse.nom());
    }
}
