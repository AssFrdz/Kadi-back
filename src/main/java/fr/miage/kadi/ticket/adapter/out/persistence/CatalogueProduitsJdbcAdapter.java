package fr.miage.kadi.ticket.adapter.out.persistence;

import fr.miage.kadi.ticket.application.port.out.CatalogueProduits;
import fr.miage.kadi.ticket.domain.algo.Normaliseur;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Lit le catalogue de F1 directement dans la base : le module ticket ne dépend pas du module catalogue. */
@Repository
class CatalogueProduitsJdbcAdapter implements CatalogueProduits {

    /** Présélection par trigrammes (pg_trgm), comme la recherche de F1 ; départage par identifiant. */
    static final String CANDIDATS_SQL = """
            SELECT p.id, p.libelle, p.marque, p.format
            FROM produit p
            WHERE p.type_reference = 'PRECIS'
            ORDER BY word_similarity(?, %s) DESC, p.id
            LIMIT ?
            """.formatted(ProduitCandidatSql.NORMALISER.formatted("concat_ws(' ', p.libelle, p.marque, p.format)"));

    private static final String MARQUES_CATALOGUE_SQL = """
            SELECT DISTINCT trim(m.valeur)
            FROM produit p
            CROSS JOIN LATERAL unnest(string_to_array(p.marque, ',')) AS m (valeur)
            WHERE p.marque IS NOT NULL
            """;

    private static final String ABREVIATIONS_SQL =
            "SELECT abreviation, marque FROM abreviation_marque WHERE enseigne_id = ?";

    private final JdbcTemplate jdbc;
    private final Normaliseur normaliseur;

    CatalogueProduitsJdbcAdapter(JdbcTemplate jdbc, Normaliseur normaliseur) {
        this.jdbc = jdbc;
        this.normaliseur = normaliseur;
    }

    @Override
    public List<ProduitCandidat> candidats(String libelleNormalise, int maximum) {
        return jdbc.query(CANDIDATS_SQL,
                (resultat, ligne) -> ProduitCandidatSql.candidat(normaliseur, resultat.getLong("id"),
                        resultat.getString("libelle"), resultat.getString("marque"), resultat.getString("format")),
                libelleNormalise, maximum);
    }

    @Override
    public Map<String, String> marquesConnues(Optional<Long> enseigneId) {
        Map<String, String> marques = new HashMap<>();
        jdbc.queryForList(MARQUES_CATALOGUE_SQL, String.class).stream()
                .map(normaliseur::normaliser)
                .filter(marque -> !marque.isBlank())
                .forEach(marque -> marques.put(marque, marque));
        // les abréviations de l'enseigne passent devant : « coca » désigne « coca cola » chez cette enseigne
        enseigneId.ifPresent(enseigne -> jdbc.query(ABREVIATIONS_SQL, resultat -> {
            marques.put(normaliseur.normaliser(resultat.getString("abreviation")),
                    normaliseur.normaliser(resultat.getString("marque")));
        }, enseigne));
        return marques;
    }
}
