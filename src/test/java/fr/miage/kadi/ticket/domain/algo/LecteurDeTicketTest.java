package fr.miage.kadi.ticket.domain.algo;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.miage.kadi.ticket.domain.model.ArticleTicket;
import fr.miage.kadi.ticket.domain.model.Montant;
import fr.miage.kadi.ticket.domain.model.TicketLu;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


class LecteurDeTicketTest {

    private final LecteurDeTicket lecteur = new LecteurDeTicket();

    @Test
    void rattacheLaLigneDeQuantiteALArticlePrecedent() {
        // un text block : chaque ligne devient une entrée de la liste, comme ce que rendrait l'OCR
        List<String> lignes = """
                BN CHOC X2       2,10
                2 x 1,05
                COCA ZERO 15L   1,80
                TOTAL            3,90
                """.lines().toList();

        TicketLu ticket = lecteur.lire(lignes);

        // deux articles : la ligne « 2 x 1,05 » n'est pas un article, elle complète BN CHOC X2
        assertEquals(2, ticket.articles().size());
        assertTrue(ticket.lignesNonReconnues().isEmpty());

        ArticleTicket bn = ticket.articles().get(0);
        assertEquals(1, bn.rang());
        assertEquals("BN CHOC X2", bn.libelleBrut());
        assertEquals(0, new BigDecimal("2").compareTo(bn.quantite()));
        assertEquals(Optional.of(Montant.de("1.05")), bn.prixUnitaire());
        assertEquals("2,10", bn.montant().brut());
        assertEquals(Optional.of(Montant.de("2.10")), bn.montant().montant());

        ArticleTicket coca = ticket.articles().get(1);
        assertEquals(2, coca.rang());
        assertEquals("COCA ZERO 15L", coca.libelleBrut());
        assertEquals(0, BigDecimal.ONE.compareTo(coca.quantite()));
        assertEquals(Optional.empty(), coca.prixUnitaire());   // pas de ligne « x » : prix unitaire non imprimé

        assertEquals(Optional.of(Montant.de("3.90")), ticket.totalImprime());
    }

    @Test
    void litMontantIllisible() throws IOException{
        TicketLu ticket = lecteur.lire(
                Files.readAllLines(Path.of("src/test/resources/tickets/ticket-prix-mal-lu.txt"))
        );

        assertEquals(3, ticket.articles().size());

        ArticleTicket premier =
                ticket.articles().getFirst();

        assertFalse(
                premier.montant().estLisible()
        );

        assertEquals(
                "185",
                premier.montant().brut()
        );

        assertEquals(
                0,
                new BigDecimal("5.25")
                        .compareTo(
                                ticket.totalImprime()
                                        .orElseThrow()
                                        .valeur()
                        )
        );
}
}
