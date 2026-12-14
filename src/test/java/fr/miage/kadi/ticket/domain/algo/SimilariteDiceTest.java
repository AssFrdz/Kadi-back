package fr.miage.kadi.ticket.domain.algo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Coefficient de Dice sur les bigrammes (fiche F4, étape 3). */
class SimilariteDiceTest {

    private final SimilariteDice dice = new SimilariteDice();

    @Test
    void nomVideDonneUnScoreNomNul() {
        assertEquals(0.0, dice.score("", ""));
        assertEquals(0.0, dice.score("", "zero"));
        assertEquals(0.0, dice.score("zero", ""));
    }
}
