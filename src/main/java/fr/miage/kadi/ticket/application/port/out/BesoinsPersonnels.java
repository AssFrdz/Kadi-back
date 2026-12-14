package fr.miage.kadi.ticket.application.port.out;

/** Besoins personnalisés de F1 (table besoin_personnalise), créés à partir d'articles de ticket. */
public interface BesoinsPersonnels {

    /**
     * Crée le besoin en attente de validation, ou retrouve celui que le compte a déjà avec ce libellé
     * (unicité sans tenir compte de la casse, comme dans « Ma liste »).
     *
     * @return l'identifiant du besoin
     */
    long enregistrer(long compteId, String libelle);
}
