package fr.miage.kadi.ticket.application.service;

import fr.miage.kadi.ticket.application.exception.LigneNonConservableException;
import fr.miage.kadi.ticket.application.exception.TicketIntrouvableException;
import fr.miage.kadi.ticket.application.port.in.ConserverArticlesInconnus;
import fr.miage.kadi.ticket.application.port.out.BesoinsPersonnels;
import fr.miage.kadi.ticket.application.port.out.LigneTicketVue;
import fr.miage.kadi.ticket.application.port.out.TicketDetail;
import fr.miage.kadi.ticket.application.port.out.Tickets;
import fr.miage.kadi.ticket.domain.model.EtatRapprochement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Conserve des articles inconnus d'un ticket comme besoins personnalisés. Le libellé gardé est celui lu sur le
 * ticket (« BN CHOC X2 ») : l'administrateur pourra le corriger en modération, comme pour une saisie de « Ma liste ».
 * Sans Spring : branché dans {@code ticket.config}.
 */
public class ConserverArticlesInconnusService implements ConserverArticlesInconnus {

    private final Tickets tickets;
    private final BesoinsPersonnels besoins;

    public ConserverArticlesInconnusService(Tickets tickets, BesoinsPersonnels besoins) {
        this.tickets = tickets;
        this.besoins = besoins;
    }

    @Override
    public List<BesoinConserve> conserver(long compteId, long ticketId, List<Integer> rangs) {
        if (rangs == null || rangs.isEmpty()) {
            throw new LigneNonConservableException("Choisissez au moins un article à conserver");
        }
        TicketDetail ticket = tickets.trouver(compteId, ticketId)
                .orElseThrow(() -> new TicketIntrouvableException(ticketId));
        Map<Integer, LigneTicketVue> lignes = ticket.lignes().stream()
                .collect(Collectors.toMap(LigneTicketVue::rang, Function.identity()));

        // Toutes les lignes sont vérifiées avant d'écrire quoi que ce soit.
        List<LigneTicketVue> aConserver = new ArrayList<>();
        for (int rang : new LinkedHashSet<>(rangs)) {
            LigneTicketVue ligne = lignes.get(rang);
            if (ligne == null) {
                throw new LigneNonConservableException("Le ticket " + ticketId + " n'a pas de ligne " + rang);
            }
            if (!EtatRapprochement.INCONNUE.name().equals(ligne.etat())) {
                throw new LigneNonConservableException(
                        "La ligne " + rang + " (« " + ligne.libelle() + " ») est déjà rattachée à un produit du catalogue");
            }
            aConserver.add(ligne);
        }
        return aConserver.stream()
                .map(ligne -> new BesoinConserve(ligne.rang(), besoins.enregistrer(compteId, ligne.libelle().strip()),
                        ligne.libelle().strip()))
                .toList();
    }
}
