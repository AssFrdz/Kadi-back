package fr.miage.kadi.comparaison.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.kadi.comparaison.application.port.in.DemandeOuAcheter;
import fr.miage.kadi.comparaison.application.port.in.ResultatOuAcheter;
import fr.miage.kadi.comparaison.application.port.in.TrouverOuAcheter;
import fr.miage.kadi.comparaison.domain.model.Confiance;
import fr.miage.kadi.comparaison.domain.model.Position;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** F3 branchée sur la vraie base et sur le vrai calcul de F2 : les relevés deviennent des prix fiables, puis un front. */
@SpringBootTest
@Transactional
class OuAcheterIT {

    private static final Position KARIM = new Position(10.0, 10.0);

    @Autowired
    private TrouverOuAcheter ouAcheter;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void les_releves_de_la_base_passent_par_f2_puis_par_le_front_de_pareto() {
        long enseigne = jdbc.queryForObject("INSERT INTO enseigne (nom) VALUES ('Enseigne (test F3)') RETURNING id", Long.class);
        long lessive = jdbc.queryForObject(
                "INSERT INTO produit (libelle, code_barres) VALUES ('Lessive test', '2999999999982') RETURNING id", Long.class);
        long proche = magasin(enseigne, "Proche et cher", 10.005);   // 0,6 km
        long loin = magasin(enseigne, "Loin et moins cher", 10.03);  // 3,3 km
        long battu = magasin(enseigne, "Loin et cher", 10.035);       // 3,9 km
        releves(lessive, proche, "13.40", 3);
        releves(lessive, loin, "11.95", 3);
        releves(lessive, battu, "13.90", 3);

        ResultatOuAcheter resultat = ouAcheter.trouver(new DemandeOuAcheter(lessive, KARIM, 5, null));

        assertThat(resultat.retenues()).extracting(c -> c.offre().magasin()).containsExactly("Proche et cher", "Loin et moins cher");
        assertThat(resultat.retenues().get(1).economieCentimes()).isEqualTo(145);
        assertThat(resultat.ecartees()).extracting(e -> e.offre().magasin()).containsExactly("Loin et cher");
        // trois témoins récents et concordants : F2 leur accorde plus qu'une confiance faible
        assertThat(resultat.retenues().get(0).offre().confiance()).isNotEqualTo(Confiance.FAIBLE);
    }

    private long magasin(long enseigne, String nom, double latitude) {
        return jdbc.queryForObject("INSERT INTO magasin (enseigne_id, nom, latitude, longitude) VALUES (?, ?, ?, 10.0) RETURNING id",
                Long.class, enseigne, nom, latitude);
    }

    /** Des étiquettes du même prix, relevées ces derniers jours par des contributeurs différents. */
    private void releves(long produit, long magasin, String prix, int nombre) {
        for (int i = 1; i <= nombre; i++) {
            jdbc.update("""
                    INSERT INTO releve_de_prix (produit_id, magasin_id, prix, releve_le, source, type_preuve, contributeur)
                    VALUES (?, ?, ?::numeric, now() - make_interval(days => ?), 'TEST', 'ETIQUETTE', ?)
                    """, produit, magasin, prix, i, "test-" + i);
        }
    }
}
