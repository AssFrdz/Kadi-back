package fr.miage.kadi.ticket.adapter.out.persistence;

import fr.miage.kadi.ticket.application.port.out.PropositionsProduit;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Articles inconnus proposés à l'administrateur (table proposition_produit de V5). */
@Repository
class PropositionsProduitJdbcAdapter implements PropositionsProduit {

    private final JdbcTemplate jdbc;

    PropositionsProduitJdbcAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void proposer(long ticketId, int rang, String libelleBrut, Optional<Long> enseigneId) {
        jdbc.update("""
                        INSERT INTO proposition_produit (ticket_id, rang, libelle_brut, enseigne_id)
                        VALUES (?, ?, ?, ?)
                        ON CONFLICT (ticket_id, rang) DO NOTHING
                        """,
                ticketId, rang, libelleBrut, enseigneId.orElse(null));
    }
}
