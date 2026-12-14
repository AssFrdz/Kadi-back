package fr.miage.kadi.comparaison.domain.model;

import fr.miage.kadi.comparaison.domain.exception.DonneeInvalideException;

/** Une offre écartée, avec son témoin : une offre retenue qui la domine, montrée à l'utilisateur comme preuve. */
public record OffreEcartee(Offre offre, Offre temoin) {

    public OffreEcartee {
        if (offre == null || temoin == null || offre.equals(temoin)) {
            throw new DonneeInvalideException("Une offre écartée a un témoin, différent d'elle");
        }
    }
}
