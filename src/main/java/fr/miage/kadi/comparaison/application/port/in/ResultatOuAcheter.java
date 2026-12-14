package fr.miage.kadi.comparaison.application.port.in;

import fr.miage.kadi.comparaison.domain.model.Compromis;
import fr.miage.kadi.comparaison.domain.model.OffreEcartee;
import java.util.List;

/** Les magasins gardés, du plus proche au plus loin, avec ce qu'ils rapportent, et les magasins écartés avec leur témoin. */
public record ResultatOuAcheter(List<Compromis> retenues, List<OffreEcartee> ecartees) {

    public ResultatOuAcheter {
        retenues = List.copyOf(retenues);
        ecartees = List.copyOf(ecartees);
    }
}
