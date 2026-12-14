package fr.miage.kadi.comparaison.domain.model;

import fr.miage.kadi.comparaison.domain.exception.DonneeInvalideException;

/**
 * Ce que rapporte une offre retenue par rapport à la plus proche : l'économie, le détour en aller-retour,
 * et le gain net une fois le trajet payé, si l'utilisateur a donné son coût par kilomètre (sinon null).
 */
public record Compromis(Offre offre, long economieCentimes, int detourHectometres, Long gainNetCentimes) {

    public Compromis {
        if (offre == null || detourHectometres < 0) {
            throw new DonneeInvalideException("Un compromis désigne son offre et un détour positif");
        }
    }

    /** L'économie par kilomètre de détour, en centimes ; null pour le magasin le plus proche (aucun détour). */
    public Long centimesParKm() {
        return detourHectometres == 0 ? null : Math.round(economieCentimes * 10.0 / detourHectometres);
    }
}
