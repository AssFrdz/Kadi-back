package fr.miage.kadi.catalogue.adapter.out.persistence;

import fr.miage.kadi.catalogue.application.port.out.MesListesRepository;
import fr.miage.kadi.catalogue.domain.model.IdentifiantCompte;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Listes d'un compte (table liste_courses, étendue par V8). Chaque requête est limitée au propriétaire. */
@Repository
class MesListesJdbcAdapter implements MesListesRepository {

    private static final String COLONNES = "id, nom, principale, archivee, cree_le, ticket_source_id";

    private final JdbcTemplate jdbc;

    MesListesJdbcAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public List<ListeResume> lister(IdentifiantCompte proprietaire) {
        // La liste principale existe toujours, même avant le premier ajout dans « Ma liste ».
        jdbc.update("""
                INSERT INTO liste_courses(compte_id, principale) VALUES (?, TRUE)
                ON CONFLICT (compte_id) WHERE principale DO NOTHING
                """, proprietaire.valeur());
        return jdbc.query("SELECT " + COLONNES + " FROM liste_courses WHERE compte_id = ? "
                + "ORDER BY principale DESC, cree_le DESC, id DESC", MesListesJdbcAdapter::resume, proprietaire.valeur());
    }

    @Override
    public Optional<ListeResume> trouver(IdentifiantCompte proprietaire, long listeId) {
        return jdbc.query("SELECT " + COLONNES + " FROM liste_courses WHERE id = ? AND compte_id = ?",
                MesListesJdbcAdapter::resume, listeId, proprietaire.valeur()).stream().findFirst();
    }

    @Override
    public ListeResume creer(IdentifiantCompte proprietaire, String nom, Long ticketSourceId) {
        // Un ticket d'un autre compte n'est pas relié : la liste est créée sans origine.
        return jdbc.queryForObject("""
                INSERT INTO liste_courses(compte_id, nom, ticket_source_id)
                VALUES (?, ?, (SELECT id FROM ticket WHERE id = ? AND compte_id = ?))
                RETURNING %s
                """.formatted(COLONNES), MesListesJdbcAdapter::resume,
                proprietaire.valeur(), nom, ticketSourceId, proprietaire.valeur());
    }

    @Override
    public void archiver(IdentifiantCompte proprietaire, long listeId, boolean archivee) {
        jdbc.update("UPDATE liste_courses SET archivee = ? WHERE id = ? AND compte_id = ? AND NOT principale",
                archivee, listeId, proprietaire.valeur());
    }

    @Override
    public void supprimer(IdentifiantCompte proprietaire, long listeId) {
        jdbc.update("DELETE FROM liste_courses WHERE id = ? AND compte_id = ? AND NOT principale",
                listeId, proprietaire.valeur());
    }

    @Override
    public boolean cocher(IdentifiantCompte proprietaire, long listeId, UUID ligneId, boolean coche) {
        return jdbc.update("""
                UPDATE ligne_liste l SET coche = ?
                FROM liste_courses lc
                WHERE l.id = ? AND l.liste_id = ? AND lc.id = l.liste_id AND lc.compte_id = ?
                """, coche, ligneId, listeId, proprietaire.valeur()) == 1;
    }

    private static ListeResume resume(ResultSet resultat, int ligne) throws SQLException {
        long ticket = resultat.getLong("ticket_source_id");
        return new ListeResume(resultat.getLong("id"), resultat.getString("nom"), resultat.getBoolean("principale"),
                resultat.getBoolean("archivee"), resultat.getTimestamp("cree_le").toInstant(),
                resultat.wasNull() ? null : ticket);
    }
}
