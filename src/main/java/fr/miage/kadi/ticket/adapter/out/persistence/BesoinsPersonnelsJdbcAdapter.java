package fr.miage.kadi.ticket.adapter.out.persistence;

import fr.miage.kadi.ticket.application.port.out.BesoinsPersonnels;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Écrit dans la table besoin_personnalise de F1 (V4), comme le fait « Ma liste » quand on ajoute une saisie
 * inconnue : même statut EN_ATTENTE, même unicité (compte, libellé sans casse). Le module catalogue n'est pas
 * modifié ; seule la table est partagée, comme le catalogue lu par {@link CatalogueProduitsJdbcAdapter}.
 */
@Repository
class BesoinsPersonnelsJdbcAdapter implements BesoinsPersonnels {

    private final JdbcTemplate jdbc;

    BesoinsPersonnelsJdbcAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public long enregistrer(long compteId, String libelle) {
        jdbc.update("""
                        INSERT INTO besoin_personnalise (compte_id, libelle) VALUES (?, ?)
                        ON CONFLICT (compte_id, lower(libelle)) DO NOTHING
                        """,
                compteId, libelle);
        return jdbc.queryForObject(
                "SELECT id FROM besoin_personnalise WHERE compte_id = ? AND lower(libelle) = lower(?)",
                Long.class, compteId, libelle);
    }
}
