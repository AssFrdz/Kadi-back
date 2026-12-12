package fr.miage.kadi.ticket.application.service;

import fr.miage.kadi.ticket.application.port.in.DemandeImport;
import fr.miage.kadi.ticket.application.port.in.ImporterTicket;
import fr.miage.kadi.ticket.application.port.in.ResultatImport;
import fr.miage.kadi.ticket.application.port.out.CatalogueProduits;
import fr.miage.kadi.ticket.application.port.out.CorrespondancesLibelle;
import fr.miage.kadi.ticket.application.port.out.LecteurOcr;
import fr.miage.kadi.ticket.application.port.out.Magasins;
import fr.miage.kadi.ticket.application.port.out.PropositionsProduit;
import fr.miage.kadi.ticket.application.port.out.PublicationPrix;
import fr.miage.kadi.ticket.application.port.out.Tickets;
import fr.miage.kadi.ticket.domain.algo.CorrecteurParTotal;
import fr.miage.kadi.ticket.domain.algo.LecteurDeTicket;
import fr.miage.kadi.ticket.domain.algo.Normaliseur;
import fr.miage.kadi.ticket.domain.algo.RapprochementGlouton;

/** Enchaîne les étapes de la fiche F4. Sans Spring : il sera branché plus tard dans {@code ticket.config}. */
public class ImportTicketService implements ImporterTicket {

    /** Nombre de candidats présélectionnés par article (fiche F4, section 4). */
    static final int CANDIDATS_PAR_ARTICLE = 10;

    private final LecteurOcr ocr;
    private final Magasins magasins;
    private final CatalogueProduits catalogue;
    private final CorrespondancesLibelle correspondances;
    private final Tickets tickets;
    private final PublicationPrix publicationPrix;
    private final PropositionsProduit propositions;
    private final LecteurDeTicket lecteur;
    private final CorrecteurParTotal correcteur;
    private final Normaliseur normaliseur;
    private final RapprochementGlouton rapprochement;

    public ImportTicketService(
            LecteurOcr ocr,
            Magasins magasins,
            CatalogueProduits catalogue,
            CorrespondancesLibelle correspondances,
            Tickets tickets,
            PublicationPrix publicationPrix,
            PropositionsProduit propositions,
            LecteurDeTicket lecteur,
            CorrecteurParTotal correcteur,
            Normaliseur normaliseur,
            RapprochementGlouton rapprochement) {
        this.ocr = ocr;
        this.magasins = magasins;
        this.catalogue = catalogue;
        this.correspondances = correspondances;
        this.tickets = tickets;
        this.publicationPrix = publicationPrix;
        this.propositions = propositions;
        this.lecteur = lecteur;
        this.correcteur = correcteur;
        this.normaliseur = normaliseur;
        this.rapprochement = rapprochement;
    }

    @Override
    public ResultatImport importer(DemandeImport demande) {
        // TODO 1. lignes = ocr.lire(image, typeMime)
        // TODO 2. ticketLu = lecteur.lire(lignes)                       (TicketIllisibleException → 422)
        // TODO 3. correction = correcteur.corriger(ticketLu)
        // TODO 4. magasin = magasins.trouver(nom lu)                    (absent : l'utilisateur le choisira, aucun prix publié)
        // TODO 5. empreinte ; si tickets.existe(compte, empreinte)      → TicketDejaImporteException (409)
        // TODO 6. pour chaque article (lignes identiques regroupées) :
        //           analyse = normaliseur.analyser(libellé, catalogue.marquesConnues(enseigne))
        //           correspondance validée ? → RAPPROCHEE_AUTO, score 1
        //           sinon rapprochement.rapprocher(article, analyse, catalogue.candidats(analyse.normalise(), CANDIDATS_PAR_ARTICLE))
        // TODO 7. ticketId = tickets.enregistrer(...)
        // TODO 8. si reutiliserPrix : publicationPrix.publier(...) pour les lignes rapprochées
        //         si reutiliserCatalogue : propositions.proposer(...) pour les lignes INCONNUE
        throw new UnsupportedOperationException("À implémenter");
    }
}
