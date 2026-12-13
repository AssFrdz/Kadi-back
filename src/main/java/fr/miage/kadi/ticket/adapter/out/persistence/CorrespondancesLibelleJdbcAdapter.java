package fr.miage.kadi.ticket.adapter.out.persistence;

import fr.miage.kadi.ticket.application.port.out.CorrespondancesLibelle;
import fr.miage.kadi.ticket.domain.algo.Normaliseur;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Table des libellés validés par un administrateur, par enseigne. */
@Repository
class CorrespondancesLibelleJdbcAdapter implements CorrespondancesLibelle {

    private final JdbcTemplate jdbc;
    private final Normaliseur normaliseur;

    CorrespondancesLibelleJdbcAdapter(JdbcTemplate jdbc, Normaliseur normaliseur) {
        this.jdbc = jdbc;
        this.normaliseur = normaliseur;
    }

    @Override
    public Optional<ProduitCandidat> produitPour(long enseigneId, String libelleNormalise) {
        return jdbc.query("""
                        SELECT p.id, p.libelle, p.marque, p.format
                        FROM correspondance_libelle c
                        JOIN produit p ON p.id = c.produit_id
                        WHERE c.enseigne_id = ? AND c.libelle_normalise = ?
                        """,
                (resultat, ligne) -> ProduitCandidatSql.candidat(normaliseur, resultat.getLong("id"),
                        resultat.getString("libelle"), resultat.getString("marque"), resultat.getString("format")),
                enseigneId, libelleNormalise).stream().findFirst();
    }

    @Override
    public void memoriser(long enseigneId, String libelleNormalise, long produitId, long administrateurId) {
        jdbc.update("""
                        INSERT INTO correspondance_libelle (enseigne_id, libelle_normalise, produit_id, valide_par)
                        VALUES (?, ?, ?, ?)
                        ON CONFLICT (enseigne_id, libelle_normalise)
                        DO UPDATE SET produit_id = EXCLUDED.produit_id,
                                      valide_par = EXCLUDED.valide_par,
                                      valide_le = CURRENT_TIMESTAMP
                        """,
                enseigneId, libelleNormalise, produitId, administrateurId);
    }
}
