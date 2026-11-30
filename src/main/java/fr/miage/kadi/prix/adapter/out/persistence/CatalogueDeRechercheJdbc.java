package fr.miage.kadi.prix.adapter.out.persistence;

import fr.miage.kadi.prix.application.port.in.RechercherPourLaSaisie.MagasinTrouve;
import fr.miage.kadi.prix.application.port.out.CatalogueDeRecherche;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Recherche de magasins en SQL : chaque mot doit apparaître dans le nom ou l'enseigne (LIKE, insensible à la casse).
 * Les mots sont passés en paramètres, jamais concaténés dans la requête (pas d'injection SQL).
 */
@Component
class CatalogueDeRechercheJdbc implements CatalogueDeRecherche {

    private final JdbcTemplate jdbc;

    CatalogueDeRechercheJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MagasinTrouve> magasinsContenant(List<String> mots, int limite) {
        String conditions = String.join(" AND ",
                mots.stream().map(mot -> "lower(m.nom || ' ' || e.nom) LIKE ?").toList());
        return jdbc.query("""
                        SELECT m.id, m.nom, e.nom AS enseigne
                        FROM magasin m JOIN enseigne e ON e.id = m.enseigne_id
                        WHERE %s
                        ORDER BY m.nom LIMIT ?
                        """.formatted(conditions),
                (ligne, numero) -> new MagasinTrouve(ligne.getLong("id"), ligne.getString("nom"), ligne.getString("enseigne")),
                parametres(mots, limite));
    }

    /** Chaque mot devient « %mot% » ; les caractères spéciaux de LIKE sont neutralisés. */
    private static Object[] parametres(List<String> mots, int limite) {
        List<Object> valeurs = new ArrayList<>();
        for (String mot : mots) {
            valeurs.add("%" + mot.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%");
        }
        valeurs.add(limite);
        return valeurs.toArray();
    }
}
