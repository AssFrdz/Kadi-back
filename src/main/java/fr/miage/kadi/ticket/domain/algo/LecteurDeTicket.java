package fr.miage.kadi.ticket.domain.algo;

import fr.miage.kadi.ticket.domain.exception.TicketIllisibleException;
import fr.miage.kadi.ticket.domain.model.TicketLu;
import fr.miage.kadi.ticket.domain.model.Zone;
import java.util.List;

/**
 * Étape 1 de la fiche F4 : lecture des lignes par machine à états.
 *
 * <p>On part de {@link Zone#EN_TETE} ; chaque ligne est reconnue par un motif (expression régulière)
 * qui décide de l'action et de la zone suivante :
 * <pre>
 * EN_TETE  --(libellé … prix)--&gt; ARTICLES   nouvel article
 * ARTICLES --(libellé … prix)--&gt; ARTICLES   nouvel article
 * ARTICLES --(2 x 1,20)--------&gt; ARTICLES   quantité de l'article précédent
 * ARTICLES --(REMISE … -0,50)--&gt; ARTICLES   remise de l'article précédent
 * ARTICLES --(TOTAL … 23,45)---&gt; TOTAL      total imprimé
 * TOTAL    --(toute ligne)-----&gt; PIED       paiement, TVA… ignorés sauf le numéro de ticket
 * </pre>
 * Complexité visée : O(L) en temps et en mémoire pour L lignes.
 */
public final class LecteurDeTicket {

    /**
     * @param lignes texte du ticket, une entrée par ligne, tel que rendu par l'OCR
     * @throws TicketIllisibleException si aucun article ni total n'a été trouvé
     */
    public TicketLu lire(List<String> lignes) {
        // TODO(Assia) : boucle sur les lignes avec une variable Zone courante et un switch
        throw new UnsupportedOperationException("À implémenter");
    }
}
