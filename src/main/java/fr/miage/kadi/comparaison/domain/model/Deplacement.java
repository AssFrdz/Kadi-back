package fr.miage.kadi.comparaison.domain.model;

import fr.miage.kadi.comparaison.domain.exception.DonneeInvalideException;

/**
 * Comment l'utilisateur se déplace, ramené à un coût en carburant par kilomètre.
 * À pied : 0 €. En voiture : la consommation qu'il lit sur son tableau de bord, multipliée par le prix du litre
 * (2 € par défaut, modifiable). Kadi ne devine jamais la consommation.
 */
public record Deplacement(double coutParKmEuros) {

    public static final double PRIX_DU_LITRE_PAR_DEFAUT = 2.0;

    public Deplacement {
        if (!(coutParKmEuros >= 0) || Double.isInfinite(coutParKmEuros)) {
            throw new DonneeInvalideException("Un coût par kilomètre est positif ou nul");
        }
    }

    public static Deplacement aPied() {
        return new Deplacement(0);
    }

    /** Par exemple 6 L aux 100 km à 2 € le litre : 0,12 € par km. */
    public static Deplacement enVoiture(double litresAux100Km, Double prixDuLitre) {
        double prix = prixDuLitre == null ? PRIX_DU_LITRE_PAR_DEFAUT : prixDuLitre;
        if (!(litresAux100Km > 0 && litresAux100Km <= 30) || !(prix > 0 && prix <= 10)) {
            throw new DonneeInvalideException("Une consommation est entre 0 et 30 L aux 100 km, un prix du litre entre 0 et 10 €");
        }
        return new Deplacement(litresAux100Km / 100 * prix);
    }
}
