package fr.miage.kadi.ticket.application.port.out;

import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Accès au catalogue de F1, par un adaptateur : l'application de ticket ne dépend pas de catalogue. */
public interface CatalogueProduits {

    /** Au plus {@code maximum} candidats présélectionnés par trigrammes (pg_trgm) pour ce libellé normalisé. */
    List<ProduitCandidat> candidats(String libelleNormalise, int maximum);

    /**
     * Marques connues, normalisées : chaque abréviation de caisse de l'enseigne (« coca ») et chaque marque
     * du catalogue (« coca cola », associée à elle-même) → marque officielle du catalogue.
     * Sans enseigne (magasin non trouvé), seules les marques du catalogue sont connues.
     */
    Map<String, String> marquesConnues(Optional<Long> enseigneId);
}
