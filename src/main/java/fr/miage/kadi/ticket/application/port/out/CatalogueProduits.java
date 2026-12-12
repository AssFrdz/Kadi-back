package fr.miage.kadi.ticket.application.port.out;

import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import java.util.List;
import java.util.Set;

/** Accès au catalogue de F1, par un adaptateur : l'application de ticket ne dépend pas de catalogue. */
public interface CatalogueProduits {

    /** Au plus {@code maximum} candidats présélectionnés par trigrammes (pg_trgm) pour ce libellé normalisé. */
    List<ProduitCandidat> candidats(String libelleNormalise, int maximum);

    /** Marques connues du catalogue et abréviations de caisse de l'enseigne, normalisées. */
    Set<String> marquesConnues(long enseigneId);
}
