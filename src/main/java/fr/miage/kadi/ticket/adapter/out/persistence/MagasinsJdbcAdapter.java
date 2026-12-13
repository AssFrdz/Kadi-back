package fr.miage.kadi.ticket.adapter.out.persistence;

import fr.miage.kadi.ticket.application.port.out.MagasinTicket;
import fr.miage.kadi.ticket.application.port.out.Magasins;
import fr.miage.kadi.ticket.domain.algo.Normaliseur;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/** Retrouve le magasin du ticket par ressemblance de son nom (trigrammes) avec le nom lu dans l'en-tête. */
@Repository
class MagasinsJdbcAdapter implements Magasins {

    /** En dessous, le nom lu ressemble trop peu à un magasin connu : l'utilisateur le choisira. */
    static final double SEUIL_RESSEMBLANCE = 0.6;

    private static final RowMapper<MagasinTicket> MAGASIN = (resultat, ligne) ->
            new MagasinTicket(resultat.getLong("id"), resultat.getLong("enseigne_id"), resultat.getString("nom"));

    private static final String TROUVER_SQL = """
            SELECT id, enseigne_id, nom
            FROM (SELECT m.id, m.enseigne_id, m.nom, word_similarity(?, %s) AS ressemblance FROM magasin m) r
            WHERE ressemblance >= ?
            ORDER BY ressemblance DESC, id
            LIMIT 1
            """.formatted(ProduitCandidatSql.NORMALISER.formatted("m.nom"));

    private final JdbcTemplate jdbc;
    private final Normaliseur normaliseur;

    MagasinsJdbcAdapter(JdbcTemplate jdbc, Normaliseur normaliseur) {
        this.jdbc = jdbc;
        this.normaliseur = normaliseur;
    }

    @Override
    public Optional<MagasinTicket> trouver(String nomLu) {
        String nom = normaliseur.normaliser(nomLu);
        if (nom.isBlank()) {
            return Optional.empty();
        }
        return jdbc.query(TROUVER_SQL, MAGASIN, nom, SEUIL_RESSEMBLANCE).stream().findFirst();
    }

    @Override
    public Optional<MagasinTicket> parId(long magasinId) {
        return jdbc.query("SELECT id, enseigne_id, nom FROM magasin WHERE id = ?", MAGASIN, magasinId)
                .stream().findFirst();
    }
}
