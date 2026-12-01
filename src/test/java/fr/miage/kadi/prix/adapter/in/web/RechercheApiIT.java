package fr.miage.kadi.prix.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** La recherche de magasins des écrans de F2, sur un vrai PostgreSQL. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RechercheApiIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void preparer() {
        long enseigne = jdbc.queryForObject("INSERT INTO enseigne (nom) VALUES ('Enseigne Zorglub') RETURNING id", Long.class);
        jdbc.update("INSERT INTO magasin (enseigne_id, nom) VALUES (?, 'Zorglub Clichy')", enseigne);
    }

    @Test
    void un_texte_trop_court_ou_des_caracteres_speciaux_ne_renvoient_rien_de_faux() throws Exception {
        mockMvc.perform(get("/api/v1/magasins").param("recherche", "z"))
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/v1/magasins").param("recherche", "zorglub %"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void un_magasin_se_trouve_par_son_nom_ou_son_enseigne() throws Exception {
        mockMvc.perform(get("/api/v1/magasins").param("recherche", "zorglub clichy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Zorglub Clichy"))
                .andExpect(jsonPath("$[0].enseigne").value("Enseigne Zorglub"));
    }
}
