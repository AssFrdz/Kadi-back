package fr.miage.kadi.comparaison.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * F3 de bout en bout par HTTP : relevés en base, prix fiables calculés par F2, front de Pareto, réponse JSON.
 * Les magasins sont placés loin de toute donnée réelle (10° N, 10° E) ; tout est annulé après chaque test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OuAcheterApiIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private long lessive;

    @BeforeEach
    void preparer() {
        long enseigne = jdbc.queryForObject("INSERT INTO enseigne (nom) VALUES ('Enseigne (test API F3)') RETURNING id", Long.class);
        lessive = jdbc.queryForObject(
                "INSERT INTO produit (libelle, code_barres) VALUES ('Lessive test API', '2999999999972') RETURNING id", Long.class);
        releves(magasin(enseigne, "Proche et cher", 10.005), "13.40");      // 0,6 km
        releves(magasin(enseigne, "Loin et moins cher", 10.03), "11.95");   // 3,3 km
        releves(magasin(enseigne, "Loin et cher", 10.035), "13.90");        // 3,9 km
    }

    @Test
    void les_releves_passent_par_f2_puis_par_le_front_et_chaque_magasin_ecarte_dit_qui_le_bat() throws Exception {
        mockMvc.perform(get("/api/v1/produits/{id}/ou-acheter", lessive)
                        .param("latitude", "10.0").param("longitude", "10.0")
                        .param("deplacement", "VOITURE").param("litresAux100Km", "7.5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.retenus.length()").value(2))
                .andExpect(jsonPath("$.retenus[0].magasin.magasin").value("Proche et cher"))
                .andExpect(jsonPath("$.retenus[0].magasin.distanceKm").value(0.6))
                .andExpect(jsonPath("$.retenus[1].magasin.magasin").value("Loin et moins cher"))
                .andExpect(jsonPath("$.retenus[1].economie").value(1.45))
                .andExpect(jsonPath("$.retenus[1].detourKm").value(5.4))
                // 1,45 € − 5,4 km × 0,15 € = 0,64 €
                .andExpect(jsonPath("$.retenus[1].gainNet").value(0.64))
                .andExpect(jsonPath("$.ecartes[0].magasin.magasin").value("Loin et cher"))
                .andExpect(jsonPath("$.ecartes[0].raison").value("Loin et moins cher est plus proche, moins cher et son prix est aussi sûr."));
    }

    @Test
    void une_recherche_invalide_renvoie_400_et_un_produit_inconnu_404_en_problem_json() throws Exception {
        mockMvc.perform(get("/api/v1/produits/{id}/ou-acheter", lessive).param("latitude", "95").param("longitude", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mockMvc.perform(get("/api/v1/produits/{id}/ou-acheter", lessive)
                        .param("latitude", "10").param("longitude", "10").param("rayonKm", "80"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/produits/{id}/ou-acheter", lessive)
                        .param("latitude", "10").param("longitude", "10").param("deplacement", "VOITURE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("En voiture, indiquer la consommation (litresAux100Km)"));
        mockMvc.perform(get("/api/v1/produits/{id}/ou-acheter", -1).param("latitude", "10").param("longitude", "10"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    private long magasin(long enseigne, String nom, double latitude) {
        return jdbc.queryForObject("INSERT INTO magasin (enseigne_id, nom, latitude, longitude) VALUES (?, ?, ?, 10.0) RETURNING id",
                Long.class, enseigne, nom, latitude);
    }

    /** Trois étiquettes du même prix, relevées ces derniers jours par des contributeurs différents. */
    private void releves(long magasin, String prix) {
        for (int jour = 1; jour <= 3; jour++) {
            jdbc.update("""
                    INSERT INTO releve_de_prix (produit_id, magasin_id, prix, releve_le, source, type_preuve, contributeur)
                    VALUES (?, ?, ?::numeric, now() - make_interval(days => ?), 'TEST', 'ETIQUETTE', ?)
                    """, lessive, magasin, prix, jour, "test-" + jour);
        }
    }
}
