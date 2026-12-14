package fr.miage.kadi.comparaison.application.port.in;

import fr.miage.kadi.comparaison.domain.exception.DonneeInvalideException;
import fr.miage.kadi.comparaison.domain.model.Deplacement;
import fr.miage.kadi.comparaison.domain.model.Position;

/** Où acheter ce produit, autour de cette position, dans ce rayon ; le déplacement est facultatif (null). */
public record DemandeOuAcheter(long produitId, Position position, double rayonKm, Deplacement deplacement) {

    public static final double RAYON_MAXIMUM_KM = 20;

    public DemandeOuAcheter {
        if (position == null || !(rayonKm > 0 && rayonKm <= RAYON_MAXIMUM_KM)) {
            throw new DonneeInvalideException("Une recherche a une position et un rayon entre 0 et 20 km");
        }
    }
}
