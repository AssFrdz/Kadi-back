package fr.miage.kadi.ticket.domain.algo;

import fr.miage.kadi.ticket.domain.model.Format;
import fr.miage.kadi.ticket.domain.model.LibelleAnalyse;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import fr.miage.kadi.ticket.domain.model.UniteFormat;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ScoreDeRessemblanceTest {

    @Test
    void calculeScoreComplet() {

        SimilariteDice dice = mock(SimilariteDice.class);

        when(dice.score("zero", "zero"))
                .thenReturn(1.0);

        ScoreDeRessemblance score =
                new ScoreDeRessemblance(dice);

        LibelleAnalyse libelle =
                new LibelleAnalyse(
                        "coca zero 15l",
                        "zero",
                        Optional.of("coca"),
                        Optional.of(
                                new Format(
                                        new BigDecimal("1.5"),
                                        UniteFormat.LITRE
                                )
                        )
                );

        ProduitCandidat produit =
                new ProduitCandidat(
                        1L,
                        "Coca Cola Zero 1.5L",
                        "zero",
                        Optional.of("coca"),
                        Optional.of(
                                new Format(
                                        new BigDecimal("150"),
                                        UniteFormat.CENTILITRE
                                )
                        )
                );

        double resultat =
                score.score(libelle, produit);

        assertEquals(
                1.0,
                resultat,
                0.0001
        );
    }

    @Test
    void scoreNomSeulementQuandMarqueEtFormatAbsents() {

        SimilariteDice dice = mock(SimilariteDice.class);

        when(dice.score("zero", "zero"))
                .thenReturn(1.0);

        ScoreDeRessemblance score =
                new ScoreDeRessemblance(dice);

        LibelleAnalyse libelle =
                new LibelleAnalyse(
                        "zero",
                        "zero",
                        Optional.empty(),
                        Optional.empty()
                );

        ProduitCandidat produit =
                new ProduitCandidat(
                        1L,
                        "Zero",
                        "zero",
                        Optional.empty(),
                        Optional.empty()
                );

        double resultat =
                score.score(libelle, produit);

        assertEquals(
                1.0,  // ni marque ni format sur le ticket : seul le nom compte (0,6 / 0,6)
                resultat,
                0.0001
        );
    }

    @Test
    void marqueDifferenteDonneZeroPourLaMarque() {

        SimilariteDice dice = mock(SimilariteDice.class);

        when(dice.score("zero", "zero"))
                .thenReturn(1.0);

        ScoreDeRessemblance score =
                new ScoreDeRessemblance(dice);

        LibelleAnalyse libelle =
                new LibelleAnalyse(
                        "coca zero",
                        "zero",
                        Optional.of("coca"),
                        Optional.empty()
                );

        ProduitCandidat produit =
                new ProduitCandidat(
                        1L,
                        "Pepsi Zero",
                        "zero",
                        Optional.of("pepsi"),
                        Optional.empty()
                );

        double resultat =
                score.score(libelle, produit);

        assertEquals(
                0.6 / 0.9,  // pas de format sur le ticket : score ramené sur nom + marque
                resultat,
                0.0001
        );
    }

    @Test
    void formatEquivalentAjouteLeBonusFormat() {

        SimilariteDice dice = mock(SimilariteDice.class);

        when(dice.score("zero", "zero"))
                .thenReturn(0.0);

        ScoreDeRessemblance score =
                new ScoreDeRessemblance(dice);

        LibelleAnalyse libelle =
                new LibelleAnalyse(
                        "zero 15l",
                        "zero",
                        Optional.empty(),
                        Optional.of(
                                new Format(
                                        new BigDecimal("1.5"),
                                        UniteFormat.LITRE
                                )
                        )
                );

        ProduitCandidat produit =
                new ProduitCandidat(
                        1L,
                        "zero",
                        "zero",
                        Optional.empty(),
                        Optional.of(
                                new Format(
                                        new BigDecimal("150"),
                                        UniteFormat.CENTILITRE
                                )
                        )
                );

        double resultat =
                score.score(libelle, produit);

        assertEquals(
                0.1 / 0.7,  // pas de marque sur le ticket : score ramené sur nom + format
                resultat,
                0.0001
        );
    }

    @Test
    void formatAbsentDonneZeroPourLeCritereFormat() {

        SimilariteDice dice = mock(SimilariteDice.class);

        when(dice.score("zero", "zero"))
                .thenReturn(0.0);

        ScoreDeRessemblance score =
                new ScoreDeRessemblance(dice);

        LibelleAnalyse libelle =
                new LibelleAnalyse(
                        "zero",
                        "zero",
                        Optional.empty(),
                        Optional.empty()
                );

        ProduitCandidat produit =
                new ProduitCandidat(
                        1L,
                        "zero",
                        "zero",
                        Optional.empty(),
                        Optional.of(
                                new Format(
                                        BigDecimal.ONE,
                                        UniteFormat.LITRE
                                )
                        )
                );

        double resultat =
                score.score(libelle, produit);

        assertEquals(
                0.0,
                resultat,
                0.0001
        );
    }
}