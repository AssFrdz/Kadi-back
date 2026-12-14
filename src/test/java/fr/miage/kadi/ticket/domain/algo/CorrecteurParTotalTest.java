package fr.miage.kadi.ticket.domain.algo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import fr.miage.kadi.ticket.domain.model.Correction;
import fr.miage.kadi.ticket.domain.model.ResultatCorrection;
import fr.miage.kadi.ticket.domain.model.TicketLu;


import java.nio.file.Files;
import java.nio.file.Path;


public class CorrecteurParTotalTest {

    private final LecteurDeTicket lecteur = new LecteurDeTicket();
    private final CorrecteurParTotal correcteur = new CorrecteurParTotal();

    @Test
    void corrigePrixMalLuParLeTotal() throws Exception {

        TicketLu ticket =
                lecteur.lire(
                        Files.readAllLines(
                                Path.of("src/test/resources/tickets/ticket-prix-mal-lu.txt"))
                );

        ResultatCorrection resultat =
                correcteur.corriger(ticket);

        assertTrue(resultat.coherent());

        assertTrue(resultat.correction().isPresent());

        Correction correction =
                resultat.correction().orElseThrow();

        assertEquals(
                "185",
                correction.avant().brut()
        );

        assertEquals(
                0,
                new BigDecimal("1.85")
                        .compareTo(
                                correction.apres().valeur()
                        )
        );
    }
}
