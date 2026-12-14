package fr.miage.kadi.comparaison.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.kadi.comparaison.application.port.in.DemandeOuAcheter;
import fr.miage.kadi.comparaison.application.port.in.ResultatOuAcheter;
import fr.miage.kadi.comparaison.application.port.in.TrouverOuAcheter;
import fr.miage.kadi.comparaison.domain.model.Confiance;
import fr.miage.kadi.comparaison.domain.model.Position;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.annotation.Transactional;

/** Le jeu de démonstration rejoue le scénario de Karim de la fiche F3, avec le vrai calcul de F2 ; tout est annulé après. */
@SpringBootTest
@Transactional
class DemoOuAcheterIT {

    @Autowired
    private TrouverOuAcheter ouAcheter;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private DataSource dataSource;

    @Test
    void la_demo_garde_trois_magasins_sur_douze_le_plus_proche_le_prix_sur_et_le_moins_cher() {
        // chargé deux fois : le script doit rester idempotent
        new ResourceDatabasePopulator(new ClassPathResource("db/demo/R__donnees_demo.sql"),
                new ClassPathResource("db/demo/R__donnees_demo.sql")).execute(dataSource);
        long lessive = jdbc.queryForObject("SELECT id FROM produit WHERE code_barres = '2000000000053'", Long.class);

        ResultatOuAcheter resultat = ouAcheter.trouver(new DemandeOuAcheter(lessive, new Position(48.904, 2.306), 5, null));

        assertThat(resultat.retenues()).extracting(c -> c.offre().magasin()).containsExactly(
                "Carrefour City Clichy (démonstration)", "Leclerc Clichy (démonstration)", "Auchan Gennevilliers (démonstration)");
        assertThat(resultat.retenues()).extracting(c -> c.offre().confiance())
                .containsExactly(Confiance.MOYENNE, Confiance.ELEVEE, Confiance.MOYENNE);
        assertThat(resultat.ecartees()).extracting(e -> e.offre().magasin() + " < " + e.temoin().magasin()).containsExactlyInAnyOrder(
                "Franprix Clichy (démonstration) < Carrefour City Clichy (démonstration)",
                "Casino Shop Clichy (démonstration) < Carrefour City Clichy (démonstration)",
                "Monoprix Levallois (démonstration) < Leclerc Clichy (démonstration)",
                "Carrefour Market Levallois (démonstration) < Leclerc Clichy (démonstration)",
                "Lidl Clichy (démonstration) < Leclerc Clichy (démonstration)",
                "Lidl Gennevilliers (démonstration) < Leclerc Clichy (démonstration)",
                "Super U Asnières (démonstration) < Leclerc Clichy (démonstration)",
                "Intermarché Colombes (démonstration) < Auchan Gennevilliers (démonstration)",
                "Netto Saint-Ouen (démonstration) < Auchan Gennevilliers (démonstration)");
    }
}
