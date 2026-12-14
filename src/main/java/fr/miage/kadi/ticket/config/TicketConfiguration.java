package fr.miage.kadi.ticket.config;

import fr.miage.kadi.ticket.application.port.in.ConserverArticlesInconnus;
import fr.miage.kadi.ticket.application.port.in.ConsulterTickets;
import fr.miage.kadi.ticket.application.port.in.ImporterTicket;
import fr.miage.kadi.ticket.application.port.out.BesoinsPersonnels;
import fr.miage.kadi.ticket.application.port.out.CatalogueProduits;
import fr.miage.kadi.ticket.application.port.out.CorrespondancesLibelle;
import fr.miage.kadi.ticket.application.port.out.LecteurOcr;
import fr.miage.kadi.ticket.application.port.out.Magasins;
import fr.miage.kadi.ticket.application.port.out.PropositionsProduit;
import fr.miage.kadi.ticket.application.port.out.PublicationPrix;
import fr.miage.kadi.ticket.application.port.out.Tickets;
import fr.miage.kadi.ticket.application.service.ConserverArticlesInconnusService;
import fr.miage.kadi.ticket.application.service.ConsulterTicketsService;
import fr.miage.kadi.ticket.application.service.ImportTicketService;
import fr.miage.kadi.ticket.domain.algo.CorrecteurParTotal;
import fr.miage.kadi.ticket.domain.algo.LecteurDeTicket;
import fr.miage.kadi.ticket.domain.algo.Normaliseur;
import fr.miage.kadi.ticket.domain.algo.RapprochementGlouton;
import fr.miage.kadi.ticket.domain.algo.ScoreDeRessemblance;
import fr.miage.kadi.ticket.domain.algo.SimilariteDice;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Branche le module ticket : les algorithmes du domaine et le service, écrits sans Spring, reçoivent ici
 * leurs ports de sortie. L'import est fait dans une seule transaction : ticket, lignes, relevés de prix
 * et propositions sont tous enregistrés, ou aucun.
 */
@Configuration
class TicketConfiguration {

    @Bean
    Normaliseur normaliseur() {
        return new Normaliseur();
    }

    @Bean
    ConsulterTickets consulterTickets(Tickets tickets) {
        return new ConsulterTicketsService(tickets);
    }

    /** Tous les articles choisis sont conservés, ou aucun. */
    @Bean
    ConserverArticlesInconnus conserverArticlesInconnus(
            Tickets tickets, BesoinsPersonnels besoins, PlatformTransactionManager transactions) {
        ConserverArticlesInconnusService service = new ConserverArticlesInconnusService(tickets, besoins);
        TransactionTemplate transaction = new TransactionTemplate(transactions);
        return (compteId, ticketId, rangs) -> transaction.execute(statut -> service.conserver(compteId, ticketId, rangs));
    }

    @Bean
    ImporterTicket importerTicket(
            LecteurOcr ocr,
            Magasins magasins,
            CatalogueProduits catalogue,
            CorrespondancesLibelle correspondances,
            Tickets tickets,
            PublicationPrix publicationPrix,
            PropositionsProduit propositions,
            Normaliseur normaliseur,
            Clock horloge,
            PlatformTransactionManager transactions) {
        ImportTicketService service = new ImportTicketService(
                ocr, magasins, catalogue, correspondances, tickets, publicationPrix, propositions,
                new LecteurDeTicket(),
                new CorrecteurParTotal(),
                normaliseur,
                new RapprochementGlouton(new ScoreDeRessemblance(new SimilariteDice())),
                horloge);
        TransactionTemplate transaction = new TransactionTemplate(transactions);
        return demande -> transaction.execute(statut -> service.importer(demande));
    }
}
