package fr.miage.kadi.ticket.application.port.out;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

/**
 * Un ticket dans la liste « mes tickets ». Modèle de lecture : une valeur absente vaut {@code null}.
 *
 * @param magasinId   {@code null} si le ticket a été importé sans magasin
 * @param magasinNom  {@code null} si le ticket a été importé sans magasin
 * @param acheteLe    heure imprimée sur le ticket, heure locale du magasin
 * @param nombreLignes nombre de lignes d'articles
 * @param aValider    lignes en attente d'un administrateur (A_VALIDER) ou inconnues (INCONNUE)
 */
public record TicketResume(
        long id,
        Long magasinId,
        String magasinNom,
        LocalDateTime acheteLe,
        BigDecimal total,
        int nombreLignes,
        int aValider,
        boolean reutiliserPrix,
        boolean reutiliserCatalogue,
        Instant importeLe) {
}
