package fr.miage.kadi.comparaison.application.port.in;

import fr.miage.kadi.comparaison.domain.model.Compromis;
import fr.miage.kadi.comparaison.domain.model.OffreEcartee;
import java.util.List;

/**
 * Les magasins gardés, du plus proche au plus loin, avec ce qu'ils rapportent ; les magasins écartés avec leur témoin ;
 * et ceux qui n'ont pu être comparés parce que leur prix est dans une autre unité.
 */
public record ResultatOuAcheter(List<Compromis> retenues, List<OffreEcartee> ecartees, List<OffreDAutreUnite> autreUnite) {

    public ResultatOuAcheter {
        retenues = List.copyOf(retenues);
        ecartees = List.copyOf(ecartees);
        autreUnite = List.copyOf(autreUnite);
    }
}
