package fr.miage.kadi.comparaison.adapter.out.persistence;

import fr.miage.kadi.comparaison.application.port.out.MagasinsProches;
import fr.miage.kadi.comparaison.domain.model.Position;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Les magasins autour d'une position, en SQL direct : un carré en degrés (rapide grâce à l'index de la V6),
 * que le service affine ensuite en cercle avec la vraie distance.
 */
@Component
class MagasinsProchesJdbc implements MagasinsProches {

    /** Longueur d'un degré de latitude, en kilomètres. */
    private static final double KM_PAR_DEGRE = 111.32;

    private final JdbcTemplate jdbc;

    MagasinsProchesJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean produitExiste(long produitId) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM produit WHERE id = ?)", Boolean.class, produitId));
    }

    @Override
    public List<MagasinSitue> autourDe(long produitId, Position centre, double rayonKm) {
        double deltaLatitude = rayonKm / KM_PAR_DEGRE;
        // un degré de longitude rétrécit vers les pôles
        double deltaLongitude = rayonKm / (KM_PAR_DEGRE * Math.cos(Math.toRadians(centre.latitude())));
        // un prix est connu si le produit a été relevé dans le magasin ou dans un magasin de la même enseigne (repli de F2)
        return jdbc.query("""
                SELECT m.id, m.nom, m.latitude, m.longitude
                FROM magasin m
                WHERE m.latitude BETWEEN ? AND ?
                  AND m.longitude BETWEEN ? AND ?
                  AND EXISTS (SELECT 1
                              FROM releve_de_prix r
                              JOIN magasin voisin ON voisin.id = r.magasin_id
                              WHERE r.produit_id = ? AND voisin.enseigne_id = m.enseigne_id)
                """,
                (ligne, numero) -> new MagasinSitue(ligne.getLong("id"), ligne.getString("nom"),
                        new Position(ligne.getDouble("latitude"), ligne.getDouble("longitude"))),
                centre.latitude() - deltaLatitude, centre.latitude() + deltaLatitude,
                centre.longitude() - deltaLongitude, centre.longitude() + deltaLongitude,
                produitId);
    }
}
