package fr.miage.kadi.comparaison.domain.model;

import fr.miage.kadi.comparaison.domain.exception.DonneeInvalideException;

/** Un point sur la Terre, en degrés : celui de l'utilisateur ou celui d'un magasin. */
public record Position(double latitude, double longitude) {

    public Position {
        if (!(latitude >= -90 && latitude <= 90) || !(longitude >= -180 && longitude <= 180)) {
            throw new DonneeInvalideException("Une latitude est entre -90 et 90, une longitude entre -180 et 180");
        }
    }
}
