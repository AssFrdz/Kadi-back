package fr.miage.kadi.catalogue.application.port.out;

import fr.miage.kadi.catalogue.domain.model.IdentifiantCompte;
import fr.miage.kadi.catalogue.domain.model.ListeCourses;
import java.util.List;
import java.util.function.Function;

/**
 * Listes de courses d'un compte. Toutes les opérations sont limitées au propriétaire indiqué.
 * {@code listeId} nul désigne la liste principale du compte, « Ma liste » (F1), créée au premier accès ;
 * une liste qui n'existe pas ou appartient à un autre compte lève {@code ListeIntrouvableException}.
 */
public interface ListePersonnelleRepository {

    /** Lignes de la liste, dans l'ordre d'ajout ; vide si rien n'a encore été ajouté. */
    List<LigneListeVue> consulter(IdentifiantCompte proprietaire, Long listeId);

    default List<LigneListeVue> consulter(IdentifiantCompte proprietaire) {
        return consulter(proprietaire, null);
    }

    /**
     * Charge la liste en la verrouillant, applique l'opération puis enregistre la liste obtenue,
     * le tout dans une seule transaction : deux modifications simultanées de la même liste s'exécutent l'une après l'autre.
     */
    <T> T modifier(IdentifiantCompte proprietaire, Long listeId, Function<ListeCourses, Modification<T>> operation);

    default <T> T modifier(IdentifiantCompte proprietaire, Function<ListeCourses, Modification<T>> operation) {
        return modifier(proprietaire, null, operation);
    }

    record Modification<T>(ListeCourses liste, T resultat) {
    }
}
