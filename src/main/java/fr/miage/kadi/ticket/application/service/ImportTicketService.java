package fr.miage.kadi.ticket.application.service;

import fr.miage.kadi.ticket.application.exception.MagasinIntrouvableException;
import fr.miage.kadi.ticket.application.port.in.DemandeImport;
import fr.miage.kadi.ticket.application.port.in.ImporterTicket;
import fr.miage.kadi.ticket.application.port.in.ResultatImport;
import fr.miage.kadi.ticket.application.port.out.CatalogueProduits;
import fr.miage.kadi.ticket.application.port.out.CorrespondancesLibelle;
import fr.miage.kadi.ticket.application.port.out.LecteurOcr;
import fr.miage.kadi.ticket.application.port.out.MagasinTicket;
import fr.miage.kadi.ticket.application.port.out.Magasins;
import fr.miage.kadi.ticket.application.port.out.PropositionsProduit;
import fr.miage.kadi.ticket.application.port.out.PublicationPrix;
import fr.miage.kadi.ticket.application.port.out.TicketAEnregistrer;
import fr.miage.kadi.ticket.application.port.out.Tickets;
import fr.miage.kadi.ticket.domain.algo.CorrecteurParTotal;
import fr.miage.kadi.ticket.domain.algo.LecteurDeTicket;
import fr.miage.kadi.ticket.domain.algo.Normaliseur;
import fr.miage.kadi.ticket.domain.algo.RapprochementGlouton;
import fr.miage.kadi.ticket.domain.exception.TicketDejaImporteException;
import fr.miage.kadi.ticket.domain.model.ArticleTicket;
import fr.miage.kadi.ticket.domain.model.EmpreinteTicket;
import fr.miage.kadi.ticket.domain.model.EtatRapprochement;
import fr.miage.kadi.ticket.domain.model.LibelleAnalyse;
import fr.miage.kadi.ticket.domain.model.Montant;
import fr.miage.kadi.ticket.domain.model.Rapprochement;
import fr.miage.kadi.ticket.domain.model.ResultatCorrection;
import fr.miage.kadi.ticket.domain.model.TicketLu;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Enchaîne les étapes de la fiche F4. Sans Spring : il est branché dans {@code ticket.config}. */
public class ImportTicketService implements ImporterTicket {

    /** Nombre de candidats présélectionnés par article (fiche F4, section 4). */
    static final int CANDIDATS_PAR_ARTICLE = 10;

    /** Magasin pris dans l'empreinte d'un ticket dont le magasin n'est pas dans la base (les identifiants commencent à 1). */
    static final long MAGASIN_INCONNU = 0;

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
    private final Clock horloge;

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
            RapprochementGlouton rapprochement,
            Clock horloge) {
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
        this.horloge = horloge;
    }

    @Override
    public ResultatImport importer(DemandeImport demande) {
        // 1-2. Texte du ticket, puis machine à états (TicketIllisibleException si rien n'est lu)
        List<String> lignes = ocr.lire(demande.fichier(), demande.typeMime());
        TicketLu lu = lecteur.lire(lignes);

        // 3. Correction par le total : la suite travaille sur le ticket corrigé
        ResultatCorrection correction = correcteur.corriger(lu);
        TicketLu ticket = correction.ticket();

        // 4. Magasin : celui choisi par l'utilisateur, sinon celui reconnu dans l'en-tête, sinon aucun
        Optional<MagasinTicket> magasin = magasinDu(demande, ticket);
        Optional<Long> enseigne = magasin.map(MagasinTicket::enseigneId);

        // 5. Doublon : même empreinte pour le même utilisateur
        LocalDateTime acheteLe = ticket.acheteLe()
                .orElseGet(() -> LocalDateTime.now(horloge).truncatedTo(ChronoUnit.MINUTES));
        Montant total = ticket.totalImprime().orElseGet(() -> sommeDesMontantsLus(ticket));
        EmpreinteTicket empreinte = EmpreinteTicket.de(
                magasin.map(MagasinTicket::magasinId).orElse(MAGASIN_INCONNU), acheteLe, total, ticket.numeroTicket().orElse(""));
        if (tickets.existe(demande.compteId(), empreinte)) {
            throw new TicketDejaImporteException("Ce ticket a déjà été importé");
        }

        // 6. Rapprochement de chaque article
        List<Rapprochement> rapprochements = rapprocher(ticket.articles(), enseigne);

        // 7. Enregistrement du ticket et de ses lignes
        long ticketId = tickets.enregistrer(new TicketAEnregistrer(
                demande.compteId(), magasin, acheteLe, total, empreinte,
                demande.reutiliserPrix(), demande.reutiliserCatalogue(), rapprochements));

        // 8. Réutilisations acceptées par l'utilisateur, et seulement celles-là ; sans magasin, un prix ne sert à rien
        boolean prixPartages = demande.reutiliserPrix() && magasin.isPresent();
        if (prixPartages) {
            publierLesPrix(ticketId, rapprochements, magasin.get(), acheteLe, demande.compteId());
        }
        if (demande.reutiliserCatalogue()) {
            proposerLesInconnus(ticketId, rapprochements, enseigne);
        }

        return new ResultatImport(ticketId, magasin, prixPartages, ticket, correction, rapprochements);
    }

    /** Un magasin choisi mais inexistant est une erreur ; un magasin non reconnu dans l'en-tête ne l'est pas. */
    private Optional<MagasinTicket> magasinDu(DemandeImport demande, TicketLu ticket) {
        if (demande.magasinId().isPresent()) {
            long id = demande.magasinId().get();
            return Optional.of(magasins.parId(id)
                    .orElseThrow(() -> new MagasinIntrouvableException("Le magasin " + id + " n'existe pas")));
        }
        return ticket.nomMagasin().flatMap(magasins::trouver);
    }

    private static Montant sommeDesMontantsLus(TicketLu ticket) {
        return ticket.articles().stream()
                .flatMap(article -> article.montant().montant().stream())
                .reduce(Montant.ZERO, Montant::plus);
    }

    /**
     * Un même libellé (article scanné deux fois) n'est rapproché qu'une fois : les lignes identiques
     * reçoivent la même décision, chacune garde sa ligne dans le ticket.
     */
    private List<Rapprochement> rapprocher(List<ArticleTicket> articles, Optional<Long> enseigne) {
        Map<String, String> marques = catalogue.marquesConnues(enseigne);
        Map<String, Rapprochement> dejaRapproches = new HashMap<>();
        List<Rapprochement> resultat = new ArrayList<>();
        for (ArticleTicket article : articles) {
            Rapprochement decision = dejaRapproches.computeIfAbsent(article.libelleBrut(),
                    libelle -> rapprocherUnArticle(article, enseigne, marques));
            resultat.add(new Rapprochement(article, decision.produit(), decision.score(), decision.etat()));
        }
        return resultat;
    }

    /** Les libellés validés sont propres à une enseigne : sans magasin, seul le score décide. */
    private Rapprochement rapprocherUnArticle(ArticleTicket article, Optional<Long> enseigne, Map<String, String> marques) {
        LibelleAnalyse analyse = normaliseur.analyser(article.libelleBrut(), marques);
        return enseigne.flatMap(id -> correspondances.produitPour(id, analyse.normalise()))
                .map(produit -> new Rapprochement(article, Optional.of(produit), 1.0, EtatRapprochement.RAPPROCHEE_AUTO))
                .orElseGet(() -> rapprochement.rapprocher(
                        article, analyse, catalogue.candidats(analyse.normalise(), CANDIDATS_PAR_ARTICLE)));
    }

    /**
     * Seules les lignes rapprochées sans doute (automatiquement ou validées) donnent un relevé de prix.
     * Une ligne remisée n'en donne pas : son montant n'est pas le prix normal du produit.
     */
    private void publierLesPrix(
            long ticketId, List<Rapprochement> rapprochements, MagasinTicket magasin,
            LocalDateTime acheteLe, long compteId) {
        for (Rapprochement ligne : rapprochements) {
            boolean sur = ligne.etat() == EtatRapprochement.RAPPROCHEE_AUTO || ligne.etat() == EtatRapprochement.VALIDEE;
            if (!sur || ligne.article().remise().compareTo(Montant.ZERO) > 0) {
                continue;
            }
            prixUnitaire(ligne.article())
                    .filter(prix -> prix.compareTo(Montant.ZERO) > 0)
                    .ifPresent(prix -> publicationPrix.publier(ticketId, ligne.article().rang(),
                            ligne.produit().orElseThrow().id(), magasin.magasinId(), prix, acheteLe, compteId));
        }
    }

    /** Prix imprimé sur la ligne de quantité, sinon le montant de la ligne quand l'article est acheté une fois. */
    private static Optional<Montant> prixUnitaire(ArticleTicket article) {
        if (article.prixUnitaire().isPresent()) {
            return article.prixUnitaire();
        }
        if (article.quantite().compareTo(BigDecimal.ONE) == 0) {
            return article.montant().montant();
        }
        return Optional.empty();
    }

    private void proposerLesInconnus(long ticketId, List<Rapprochement> rapprochements, Optional<Long> enseigne) {
        List<String> dejaProposes = new ArrayList<>();
        for (Rapprochement ligne : rapprochements) {
            String libelle = ligne.article().libelleBrut();
            if (ligne.etat() == EtatRapprochement.INCONNUE && !dejaProposes.contains(libelle)) {
                propositions.proposer(ticketId, ligne.article().rang(), libelle, enseigne);
                dejaProposes.add(libelle);
            }
        }
    }
}
