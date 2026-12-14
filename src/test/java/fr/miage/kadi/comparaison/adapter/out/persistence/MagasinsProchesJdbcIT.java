package fr.miage.kadi.comparaison.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.kadi.comparaison.application.port.out.MagasinsProches.MagasinSitue;
import fr.miage.kadi.comparaison.domain.model.Position;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** La recherche des magasins proches sur un vrai PostgreSQL : carré autour du centre, prix connu dans le magasin ou l'enseigne. */
@SpringBootTest
@Transactional
class MagasinsProchesJdbcIT {

    /** Un point loin de toute donnée réelle, pour que le test ne voie que ses propres magasins. */
    private static final Position CENTRE = new Position(10.0, 10.0);

    @Autowired
    private MagasinsProchesJdbc magasins;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void seuls_les_magasins_proches_situes_et_dont_l_enseigne_connait_le_produit_sont_rendus() {
        long lidl = inserer("INSERT INTO enseigne (nom) VALUES ('Lidl (test F3)') RETURNING id");
        long aldi = inserer("INSERT INTO enseigne (nom) VALUES ('Aldi (test F3)') RETURNING id");
        long lessive = inserer("INSERT INTO produit (libelle, code_barres) VALUES ('Lessive test', '2999999999981') RETURNING id");
        long releveIci = magasin(lidl, "Lidl relevé", 10.01, 10.0);
        magasin(lidl, "Lidl même enseigne", 10.0, 10.02);
        magasin(aldi, "Aldi sans relevé", 10.0, 10.01);
        magasin(lidl, "Lidl trop loin", 10.5, 10.0);
        inserer("INSERT INTO magasin (enseigne_id, nom) VALUES (" + lidl + ", 'Lidl sans position') RETURNING id");
        jdbc.update("""
                INSERT INTO releve_de_prix (produit_id, magasin_id, prix, releve_le, source, type_preuve, contributeur)
                VALUES (?, ?, 9.90, now(), 'TEST', 'ETIQUETTE', 'test')
                """, lessive, releveIci);

        assertThat(magasins.autourDe(lessive, CENTRE, 5)).extracting(MagasinSitue::nom)
                .containsExactlyInAnyOrder("Lidl relevé", "Lidl même enseigne");
        assertThat(magasins.produitExiste(lessive)).isTrue();
        assertThat(magasins.produitExiste(-1)).isFalse();
    }

    private long magasin(long enseigne, String nom, double latitude, double longitude) {
        return jdbc.queryForObject("INSERT INTO magasin (enseigne_id, nom, latitude, longitude) VALUES (?, ?, ?, ?) RETURNING id",
                Long.class, enseigne, nom, latitude, longitude);
    }

    private long inserer(String sql) {
        return jdbc.queryForObject(sql, Long.class);
    }
}
