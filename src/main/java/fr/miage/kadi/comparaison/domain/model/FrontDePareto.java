package fr.miage.kadi.comparaison.domain.model;

import fr.miage.kadi.comparaison.domain.exception.DonneeInvalideException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Le résultat de F3 : les offres retenues (qu'aucune autre ne domine) et les offres écartées avec leur témoin.
 * Un témoin est toujours une offre retenue : l'utilisateur peut aller y voir.
 */
public record FrontDePareto(List<Offre> retenues, List<OffreEcartee> ecartees) {

    public FrontDePareto {
        retenues = List.copyOf(retenues);
        ecartees = List.copyOf(ecartees);
        // un ensemble plutôt qu'une liste : la vérification reste en O(n) et ne coûte pas plus cher que l'algorithme
        Set<Offre> retenuesConnues = new HashSet<>(retenues);
        for (OffreEcartee ecartee : ecartees) {
            if (!retenuesConnues.contains(ecartee.temoin())) {
                throw new DonneeInvalideException("Le témoin d'une offre écartée est une offre retenue");
            }
        }
    }
}
