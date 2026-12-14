package fr.miage.kadi.ticket.domain.algo;

import fr.miage.kadi.ticket.domain.model.ArticleTicket;
import fr.miage.kadi.ticket.domain.model.EtatRapprochement;
import fr.miage.kadi.ticket.domain.model.LibelleAnalyse;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import fr.miage.kadi.ticket.domain.model.Rapprochement;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RapprochementGloutonTest {

    @Test
    void rapprocheAutomatiquementQuandScoreSuperieurAuSeuil() {

        ScoreDeRessemblance score = mock(ScoreDeRessemblance.class);

        ArticleTicket article = mock(ArticleTicket.class);
        LibelleAnalyse libelle = mock(LibelleAnalyse.class);

        ProduitCandidat produit = mock(ProduitCandidat.class);

        when(produit.id()).thenReturn(1L);

        when(score.score(libelle, produit))
                .thenReturn(0.95);

        RapprochementGlouton glouton =
                new RapprochementGlouton(score);

        Rapprochement resultat =
                glouton.rapprocher(
                        article,
                        libelle,
                        List.of(produit)
                );

        assertEquals(
                EtatRapprochement.RAPPROCHEE_AUTO,
                resultat.etat()
        );

        assertTrue(resultat.produit().isPresent());
        assertEquals(produit, resultat.produit().get());
    }

    @Test
    void envoieEnValidationQuandScoreIntermediaire() {

        ScoreDeRessemblance score = mock(ScoreDeRessemblance.class);

        ArticleTicket article = mock(ArticleTicket.class);
        LibelleAnalyse libelle = mock(LibelleAnalyse.class);

        ProduitCandidat produit = mock(ProduitCandidat.class);

        when(produit.id()).thenReturn(1L);

        when(score.score(libelle, produit))
                .thenReturn(0.75);

        RapprochementGlouton glouton =
                new RapprochementGlouton(score);

        Rapprochement resultat =
                glouton.rapprocher(
                        article,
                        libelle,
                        List.of(produit)
                );

        assertEquals(
                EtatRapprochement.A_VALIDER,
                resultat.etat()
        );

        assertTrue(resultat.produit().isPresent());
    }

    @Test
    void marqueInconnuQuandScoreTropFaible() {

        ScoreDeRessemblance score = mock(ScoreDeRessemblance.class);

        ArticleTicket article = mock(ArticleTicket.class);
        LibelleAnalyse libelle = mock(LibelleAnalyse.class);

        ProduitCandidat produit = mock(ProduitCandidat.class);

        when(produit.id()).thenReturn(1L);

        when(score.score(libelle, produit))
                .thenReturn(0.50);

        RapprochementGlouton glouton =
                new RapprochementGlouton(score);

        Rapprochement resultat =
                glouton.rapprocher(
                        article,
                        libelle,
                        List.of(produit)
                );

        assertEquals(
                EtatRapprochement.INCONNUE,
                resultat.etat()
        );

        assertTrue(resultat.produit().isEmpty());
    }

    @Test
    void conserveLeMeilleurScore() {

        ScoreDeRessemblance score = mock(ScoreDeRessemblance.class);

        ArticleTicket article = mock(ArticleTicket.class);
        LibelleAnalyse libelle = mock(LibelleAnalyse.class);

        ProduitCandidat produit1 = mock(ProduitCandidat.class);
        ProduitCandidat produit2 = mock(ProduitCandidat.class);

        when(produit1.id()).thenReturn(1L);
        when(produit2.id()).thenReturn(2L);

        when(score.score(libelle, produit1))
                .thenReturn(0.72);

        when(score.score(libelle, produit2))
                .thenReturn(0.91);

        RapprochementGlouton glouton =
                new RapprochementGlouton(score);

        Rapprochement resultat =
                glouton.rapprocher(
                        article,
                        libelle,
                        List.of(produit1, produit2)
                );

        assertEquals(
                produit2,
                resultat.produit().orElseThrow()
        );

        assertEquals(
                EtatRapprochement.RAPPROCHEE_AUTO,
                resultat.etat()
        );
    }

    @Test
    void departageParLePlusPetitIdentifiantEnCasEgalite() {

        ScoreDeRessemblance score = mock(ScoreDeRessemblance.class);

        ArticleTicket article = mock(ArticleTicket.class);
        LibelleAnalyse libelle = mock(LibelleAnalyse.class);

        ProduitCandidat produit10 = mock(ProduitCandidat.class);
        ProduitCandidat produit5 = mock(ProduitCandidat.class);

        when(produit10.id()).thenReturn(10L);
        when(produit5.id()).thenReturn(5L);

        when(score.score(libelle, produit10))
                .thenReturn(0.75);

        when(score.score(libelle, produit5))
                .thenReturn(0.75);

        RapprochementGlouton glouton =
                new RapprochementGlouton(score);

        Rapprochement resultat =
                glouton.rapprocher(
                        article,
                        libelle,
                        List.of(produit10, produit5)
                );

        assertEquals(
                produit5,
                resultat.produit().orElseThrow()
        );
    }

    @Test
    void aucunCandidatDonneInconnu() {

        ScoreDeRessemblance score = mock(ScoreDeRessemblance.class);

        ArticleTicket article = mock(ArticleTicket.class);
        LibelleAnalyse libelle = mock(LibelleAnalyse.class);

        RapprochementGlouton glouton =
                new RapprochementGlouton(score);

        Rapprochement resultat =
                glouton.rapprocher(
                        article,
                        libelle,
                        List.of()
                );

        assertEquals(
                EtatRapprochement.INCONNUE,
                resultat.etat()
        );

        assertTrue(resultat.produit().isEmpty());
    }
}