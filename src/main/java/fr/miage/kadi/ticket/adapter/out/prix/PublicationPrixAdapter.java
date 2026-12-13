package fr.miage.kadi.ticket.adapter.out.prix;

import fr.miage.kadi.prix.application.port.in.DemandeDeReleve;
import fr.miage.kadi.prix.application.port.in.EnregistrerReleve;
import fr.miage.kadi.prix.domain.exception.DonneeInvalideException;
import fr.miage.kadi.prix.domain.exception.MagasinInconnuException;
import fr.miage.kadi.prix.domain.exception.ProduitInconnuException;
import fr.miage.kadi.prix.domain.model.TypeDePreuve;
import fr.miage.kadi.prix.domain.model.UniteDePrix;
import fr.miage.kadi.ticket.application.port.out.PublicationPrix;
import fr.miage.kadi.ticket.domain.model.Montant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Envoie le prix d'une ligne de ticket au module prix (F2) par son cas d'utilisation de saisie.
 * La preuve est un ticket : le prix est enregistré même s'il est inhabituel, sans demander de confirmation.
 */
@Component
class PublicationPrixAdapter implements PublicationPrix {

    /** Préfixe du contributeur, le même que pour une saisie faite dans Kadi. */
    static final String PREFIXE_COMPTE = "compte:";

    /** L'heure imprimée sur le ticket est l'heure locale du magasin. */
    static final ZoneId FUSEAU_DES_MAGASINS = ZoneId.of("Europe/Paris");

    private static final Logger JOURNAL = LoggerFactory.getLogger(PublicationPrixAdapter.class);

    private final EnregistrerReleve enregistrer;

    PublicationPrixAdapter(EnregistrerReleve enregistrer) {
        this.enregistrer = enregistrer;
    }

    @Override
    public void publier(long ticketId, int rang, long produitId, long magasinId, Montant prixUnitaire,
            LocalDateTime releveLe, long compteId) {
        try {
            enregistrer.enregistrer(new DemandeDeReleve(
                    produitId,
                    magasinId,
                    new fr.miage.kadi.prix.domain.model.Montant(prixUnitaire.valeur()),
                    UniteDePrix.PIECE,
                    TypeDePreuve.TICKET,
                    PREFIXE_COMPTE + compteId,
                    false,
                    releveLe.atZone(FUSEAU_DES_MAGASINS).toInstant(),
                    true));
        } catch (DonneeInvalideException | ProduitInconnuException | MagasinInconnuException refus) {
            // une ligne refusée par F2 (date future…) ne doit pas faire échouer tout l'import
            JOURNAL.warn("Prix de la ligne {} du ticket {} non publié : {}", rang, ticketId, refus.getMessage());
        }
    }
}
