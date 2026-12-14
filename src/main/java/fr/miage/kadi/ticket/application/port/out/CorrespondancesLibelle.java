package fr.miage.kadi.ticket.application.port.out;

import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import java.util.Optional;

/** Table des libellés déjà validés par un administrateur, par enseigne. */
public interface CorrespondancesLibelle {

    Optional<ProduitCandidat> produitPour(long enseigneId, String libelleNormalise);

    void memoriser(long enseigneId, String libelleNormalise, long produitId, long administrateurId);
}
