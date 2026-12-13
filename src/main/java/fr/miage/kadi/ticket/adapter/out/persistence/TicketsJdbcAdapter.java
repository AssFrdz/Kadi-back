package fr.miage.kadi.ticket.adapter.out.persistence;

import fr.miage.kadi.ticket.application.port.out.MagasinTicket;
import fr.miage.kadi.ticket.application.port.out.TicketAEnregistrer;
import fr.miage.kadi.ticket.application.port.out.Tickets;
import fr.miage.kadi.ticket.domain.algo.Normaliseur;
import fr.miage.kadi.ticket.domain.model.ArticleTicket;
import fr.miage.kadi.ticket.domain.model.EmpreinteTicket;
import fr.miage.kadi.ticket.domain.model.Montant;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import fr.miage.kadi.ticket.domain.model.Rapprochement;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Persistance des tickets et de leurs lignes (tables ticket et ligne_ticket de V5). */
@Repository
class TicketsJdbcAdapter implements Tickets {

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

    private static BigDecimal score(Rapprochement ligne) {
        return BigDecimal.valueOf(ligne.score()).setScale(4, RoundingMode.HALF_UP);
    }
}
