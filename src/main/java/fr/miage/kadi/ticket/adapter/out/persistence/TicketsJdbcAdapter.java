package fr.miage.kadi.ticket.adapter.out.persistence;

import fr.miage.kadi.ticket.application.port.out.LigneTicketVue;
import fr.miage.kadi.ticket.application.port.out.MagasinTicket;
import fr.miage.kadi.ticket.application.port.out.TicketAEnregistrer;
import fr.miage.kadi.ticket.application.port.out.TicketDetail;
import fr.miage.kadi.ticket.application.port.out.TicketResume;
import fr.miage.kadi.ticket.application.port.out.Tickets;
import fr.miage.kadi.ticket.domain.algo.Normaliseur;
import fr.miage.kadi.ticket.domain.model.ArticleTicket;
import fr.miage.kadi.ticket.domain.model.EmpreinteTicket;
import fr.miage.kadi.ticket.domain.model.Montant;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import fr.miage.kadi.ticket.domain.model.Rapprochement;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Persistance des tickets et de leurs lignes (tables ticket et ligne_ticket de V5). */
@Repository
class TicketsJdbcAdapter implements Tickets {

    /** Résumé d'un ticket : magasin facultatif, nombre de lignes et lignes en attente calculés. */
    private static final String RESUME_SQL = """
            SELECT t.id, t.magasin_id, m.nom AS magasin_nom, t.achete_le, t.total,
                   t.reutiliser_prix, t.reutiliser_catalogue, t.importe_le,
                   (SELECT count(*) FROM ligne_ticket l WHERE l.ticket_id = t.id) AS nombre_lignes,
                   (SELECT count(*) FROM ligne_ticket l
                    WHERE l.ticket_id = t.id AND l.etat IN ('A_VALIDER', 'INCONNUE')) AS a_valider
            FROM ticket t
            LEFT JOIN magasin m ON m.id = t.magasin_id
            WHERE t.compte_id = ?
            """;

    /** Garde-fou : la liste n'est pas paginée, un utilisateur n'importe pas des milliers de tickets. */
    static final int MAXIMUM_TICKETS = 500;

    private final JdbcTemplate jdbc;
    private final Normaliseur normaliseur;

    TicketsJdbcAdapter(JdbcTemplate jdbc, Normaliseur normaliseur) {
        this.jdbc = jdbc;
        this.normaliseur = normaliseur;
    }

    @Override
    public boolean existe(long compteId, EmpreinteTicket empreinte) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM ticket WHERE compte_id = ? AND empreinte = ?)",
                Boolean.class, compteId, empreinte.valeur()));
    }

    @Override
    public long enregistrer(TicketAEnregistrer ticket) {
        Long ticketId = jdbc.queryForObject("""
                        INSERT INTO ticket (compte_id, magasin_id, achete_le, total, empreinte,
                                            reutiliser_prix, reutiliser_catalogue)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        RETURNING id
                        """,
                Long.class,
                ticket.compteId(), ticket.magasin().map(MagasinTicket::magasinId).orElse(null), Timestamp.valueOf(ticket.acheteLe()),
                ticket.total().valeur(), ticket.empreinte().valeur(),
                ticket.reutiliserPrix(), ticket.reutiliserCatalogue());

        jdbc.batchUpdate("""
                        INSERT INTO ligne_ticket (ticket_id, rang, libelle_brut, libelle_normalise, quantite,
                                                  prix_unitaire, remise, montant_lu, montant, produit_id, score, etat)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                ticket.lignes(), ticket.lignes().size(), (requete, ligne) -> {
                    ArticleTicket article = ligne.article();
                    requete.setLong(1, ticketId);
                    requete.setInt(2, article.rang());
                    requete.setString(3, article.libelleBrut());
                    requete.setString(4, normaliseur.normaliser(article.libelleBrut()));
                    requete.setBigDecimal(5, article.quantite());
                    requete.setBigDecimal(6, article.prixUnitaire().map(Montant::valeur).orElse(null));
                    requete.setBigDecimal(7, article.remise().valeur());
                    requete.setString(8, article.montant().brut());
                    requete.setBigDecimal(9, article.montant().montant().map(Montant::valeur).orElse(null));
                    requete.setObject(10, ligne.produit().map(ProduitCandidat::id).orElse(null));
                    requete.setBigDecimal(11, score(ligne));
                    requete.setString(12, ligne.etat().name());
                });
        return ticketId;
    }

    @Override
    public List<TicketResume> duCompte(long compteId) {
        return jdbc.query(RESUME_SQL + " ORDER BY t.achete_le DESC, t.id DESC LIMIT ?",
                (resultat, ligne) -> resume(resultat), compteId, MAXIMUM_TICKETS);
    }

    @Override
    public Optional<TicketDetail> trouver(long compteId, long ticketId) {
        return jdbc.query(RESUME_SQL + " AND t.id = ?", (resultat, ligne) -> resume(resultat), compteId, ticketId)
                .stream().findFirst()
                .map(resume -> new TicketDetail(resume, jdbc.query("""
                                SELECT l.rang, l.libelle_brut, l.quantite, l.prix_unitaire, l.remise, l.montant_lu,
                                       l.montant, l.produit_id, p.libelle AS produit_libelle, l.score, l.etat
                                FROM ligne_ticket l
                                LEFT JOIN produit p ON p.id = l.produit_id
                                WHERE l.ticket_id = ?
                                ORDER BY l.rang
                                """,
                        (resultat, ligne) -> new LigneTicketVue(
                                resultat.getInt("rang"),
                                resultat.getString("libelle_brut"),
                                resultat.getBigDecimal("quantite"),
                                resultat.getBigDecimal("prix_unitaire"),
                                resultat.getBigDecimal("remise"),
                                resultat.getString("montant_lu"),
                                resultat.getBigDecimal("montant"),
                                resultat.getObject("produit_id", Long.class),
                                resultat.getString("produit_libelle"),
                                resultat.getBigDecimal("score"),
                                resultat.getString("etat")),
                        ticketId)));
    }

    private static TicketResume resume(ResultSet resultat) throws SQLException {
        return new TicketResume(
                resultat.getLong("id"),
                resultat.getObject("magasin_id", Long.class),
                resultat.getString("magasin_nom"),
                resultat.getTimestamp("achete_le").toLocalDateTime(),
                resultat.getBigDecimal("total"),
                resultat.getInt("nombre_lignes"),
                resultat.getInt("a_valider"),
                resultat.getBoolean("reutiliser_prix"),
                resultat.getBoolean("reutiliser_catalogue"),
                resultat.getTimestamp("importe_le").toInstant());
    }

    private static BigDecimal score(Rapprochement ligne) {
        return BigDecimal.valueOf(ligne.score()).setScale(4, RoundingMode.HALF_UP);
    }
}
