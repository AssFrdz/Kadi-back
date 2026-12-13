package fr.miage.kadi.catalogue.adapter.in.web;

import static fr.miage.kadi.UtilisateursSimulesDeTest.en;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import fr.miage.kadi.UtilisateursSimulesDeTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * Plusieurs listes enregistrées par utilisateur (V8), par HTTP sur PostgreSQL. La liste principale est celle de
 * /api/v1/liste (F1) ; tout est annulé après chaque test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MesListesControllerIT {
    private static final String LISTES = "/api/v1/listes";

    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbc;

    private long karim;
    private long coca;

    @BeforeEach
    void preparer() {
        karim = UtilisateursSimulesDeTest.creer(jdbc, "karim.listes@kadi.test");
        coca = jdbc.queryForObject("""
                INSERT INTO produit (libelle, code_barres, marque, format) VALUES ('Coca-Cola 1,5 L (test listes)',
                '2001000009991', 'Coca-Cola', '1,5 L') RETURNING id""", Long.class);
    }

    @Test
    void la_liste_principale_existe_d_emblee_et_reste_celle_de_ma_liste() throws Exception {
        mockMvc.perform(get(LISTES).with(en(karim))).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("Ma liste"))
                .andExpect(jsonPath("$[0].principale").value(true));

        mockMvc.perform(post("/api/v1/liste/lignes").with(en(karim)).contentType(MediaType.APPLICATION_JSON)
                .content(ajoutProduit())).andExpect(status().isCreated());
        mockMvc.perform(get(LISTES).with(en(karim)))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].lignes", hasSize(1)));
    }

    @Test
    void une_nouvelle_liste_est_enregistree_avec_ses_lignes_et_ses_cases_cochees() throws Exception {
        long liste = creer("Barbecue");

        String reponse = mockMvc.perform(post(LISTES + "/{id}/lignes", liste).with(en(karim))
                        .contentType(MediaType.APPLICATION_JSON).content(ajoutProduit()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.liste.lignes", hasSize(1)))
                .andReturn().getResponse().getContentAsString();
        String ligne = JsonPath.read(reponse, "$.ligneId");

        mockMvc.perform(patch(LISTES + "/{id}/lignes/{ligne}", liste, ligne).with(en(karim))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"coche\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lignes[0].coche").value(true));

        mockMvc.perform(get(LISTES).with(en(karim)))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].principale").value(true))
                .andExpect(jsonPath("$[0].lignes", hasSize(0)))
                .andExpect(jsonPath("$[1].nom").value("Barbecue"))
                .andExpect(jsonPath("$[1].lignes[0].coche").value(true));
    }

    @Test
    void une_ligne_de_ma_liste_se_coche_depuis_la_page_de_f1() throws Exception {
        String reponse = mockMvc.perform(post("/api/v1/liste/lignes").with(en(karim))
                        .contentType(MediaType.APPLICATION_JSON).content(ajoutProduit()))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String ligne = JsonPath.read(reponse, "$.ligneId");

        mockMvc.perform(patch("/api/v1/liste/lignes/{ligne}/coche", ligne).with(en(karim))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"coche\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lignes[0].coche").value(true));
        mockMvc.perform(get(LISTES).with(en(karim))).andExpect(jsonPath("$[0].lignes[0].coche").value(true));

        long sophie = UtilisateursSimulesDeTest.creer(jdbc, "sophie.listes@kadi.test");
        mockMvc.perform(patch("/api/v1/liste/lignes/{ligne}/coche", ligne).with(en(sophie))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"coche\": false}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void une_liste_archivee_ne_se_modifie_plus_puis_se_restaure() throws Exception {
        long liste = creer("Noël");
        mockMvc.perform(patch(LISTES + "/{id}", liste).with(en(karim)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"archivee\": true}")).andExpect(status().isOk()).andExpect(jsonPath("$.archivee").value(true));

        mockMvc.perform(post(LISTES + "/{id}/lignes", liste).with(en(karim))
                .contentType(MediaType.APPLICATION_JSON).content(ajoutProduit())).andExpect(status().isConflict());

        mockMvc.perform(patch(LISTES + "/{id}", liste).with(en(karim)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"archivee\": false}")).andExpect(status().isOk());
        mockMvc.perform(post(LISTES + "/{id}/lignes", liste).with(en(karim))
                .contentType(MediaType.APPLICATION_JSON).content(ajoutProduit())).andExpect(status().isCreated());
    }

    @Test
    void la_liste_principale_ne_s_archive_ni_ne_se_supprime() throws Exception {
        String reponse = mockMvc.perform(get(LISTES).with(en(karim))).andReturn().getResponse().getContentAsString();
        long principale = ((Number) JsonPath.read(reponse, "$[0].id")).longValue();

        mockMvc.perform(patch(LISTES + "/{id}", principale).with(en(karim)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"archivee\": true}")).andExpect(status().isConflict());
        mockMvc.perform(delete(LISTES + "/{id}", principale).with(en(karim))).andExpect(status().isConflict());
    }

    @Test
    void une_liste_supprimee_disparait_avec_ses_lignes() throws Exception {
        long liste = creer("À jeter");
        mockMvc.perform(post(LISTES + "/{id}/lignes", liste).with(en(karim))
                .contentType(MediaType.APPLICATION_JSON).content(ajoutProduit())).andExpect(status().isCreated());

        mockMvc.perform(delete(LISTES + "/{id}", liste).with(en(karim))).andExpect(status().isNoContent());

        mockMvc.perform(get(LISTES + "/{id}", liste).with(en(karim))).andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM ligne_liste WHERE liste_id = ?", Long.class, liste)).isZero();
    }

    @Test
    void les_listes_d_un_autre_utilisateur_sont_introuvables() throws Exception {
        long liste = creer("Privée");
        long sophie = UtilisateursSimulesDeTest.creer(jdbc, "sophie.listes@kadi.test");

        mockMvc.perform(get(LISTES + "/{id}", liste).with(en(sophie))).andExpect(status().isNotFound());
        mockMvc.perform(post(LISTES + "/{id}/lignes", liste).with(en(sophie))
                .contentType(MediaType.APPLICATION_JSON).content(ajoutProduit())).andExpect(status().isNotFound());
        mockMvc.perform(delete(LISTES + "/{id}", liste).with(en(sophie))).andExpect(status().isNotFound());
    }

    @Test
    void un_nom_vide_est_refuse() throws Exception {
        nouvelle("   ").andExpect(status().isBadRequest());
    }

    private long creer(String nom) throws Exception {
        String reponse = nouvelle(nom).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(reponse, "$.id")).longValue();
    }

    private ResultActions nouvelle(String nom) throws Exception {
        return mockMvc.perform(post(LISTES).with(en(karim)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\": \"" + nom + "\"}"));
    }

    private String ajoutProduit() {
        return "{\"type\": \"PRODUIT\", \"referenceId\": " + coca + ", \"quantite\": 1, \"unite\": \"ARTICLE\"}";
    }
}
