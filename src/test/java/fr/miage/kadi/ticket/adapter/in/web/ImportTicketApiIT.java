package fr.miage.kadi.ticket.adapter.in.web;

import static fr.miage.kadi.UtilisateursSimulesDeTest.en;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import fr.miage.kadi.UtilisateursSimulesDeTest;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * Import d'un ticket de bout en bout par HTTP : contexte complet, PostgreSQL, Flyway (V5).
 * La farine est un libellé déjà validé pour l'enseigne : elle est rapprochée sans calcul de score,
 * ce qui rend le test indépendant des seuils. Tout est annulé après chaque test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ImportTicketApiIT {

    private static final String TICKET = """
            SUPER KADI TEST
            12 RUE DES LILAS
            01/12/2026 09:05
            FARINE T45 1KG           0,95
            ARTICLE MYSTERE          2,00
            TOTAL                    2,95
            CB                       2,95
            TICKET N° 0042-9999
            MERCI DE VOTRE VISITE
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private long karim;
    private long magasin;
    private long farine;

    @BeforeEach
    void preparer() {
        karim = UtilisateursSimulesDeTest.creer(jdbc, "karim.ticket@kadi.test");
        long admin = UtilisateursSimulesDeTest.idDe(jdbc, "admin@kadi.local");
        long enseigne = jdbc.queryForObject("INSERT INTO enseigne (nom) VALUES ('Super Kadi (test ticket)') RETURNING id", Long.class);
        magasin = jdbc.queryForObject("INSERT INTO magasin (enseigne_id, nom) VALUES (?, 'Super Kadi Test') RETURNING id",
                Long.class, enseigne);
        farine = jdbc.queryForObject("INSERT INTO produit (libelle, code_barres) VALUES ('Farine de blé T45 (test ticket)', '2999999999971') RETURNING id",
                Long.class);
        jdbc.update("INSERT INTO correspondance_libelle (enseigne_id, libelle_normalise, produit_id, valide_par) VALUES (?, 'farine t45 1kg', ?, ?)",
                enseigne, farine, admin);
    }

    @Test
    void le_ticket_est_lu_rapproche_et_ses_prix_publies_si_l_utilisateur_l_accepte() throws Exception {
        importer(TICKET, MediaType.TEXT_PLAIN_VALUE, "true", "true")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nomMagasinLu").value("SUPER KADI TEST"))
                .andExpect(jsonPath("$.magasin.id").value(magasin))
                .andExpect(jsonPath("$.prixPartages").value(true))
                .andExpect(jsonPath("$.totalImprime").value(2.95))
                .andExpect(jsonPath("$.coherent").value(true))
                .andExpect(jsonPath("$.lignes.length()").value(2))
                .andExpect(jsonPath("$.lignes[0].produitId").value(farine))
                .andExpect(jsonPath("$.lignes[0].etat").value("RAPPROCHEE_AUTO"))
                .andExpect(jsonPath("$.lignes[0].score").value(1.0))
                .andExpect(jsonPath("$.lignes[1].etat").value("INCONNUE"));

        assertThat(compter("SELECT count(*) FROM ticket WHERE compte_id = ?", karim)).isEqualTo(1);
        assertThat(compter("SELECT count(*) FROM ligne_ticket l JOIN ticket t ON t.id = l.ticket_id WHERE t.compte_id = ?", karim))
                .isEqualTo(2);
        // un relevé TICKET pour la farine, dans le magasin du ticket ; aucun pour l'article inconnu
        assertThat(compter("SELECT count(*) FROM releve_de_prix WHERE produit_id = ? AND magasin_id = ? AND type_preuve = 'TICKET' AND prix = 0.95",
                farine, magasin)).isEqualTo(1);
        assertThat(compter("SELECT count(*) FROM proposition_produit p JOIN ticket t ON t.id = p.ticket_id WHERE t.compte_id = ? AND p.libelle_brut = 'ARTICLE MYSTERE'",
                karim)).isEqualTo(1);
    }

    @Test
    void sans_case_cochee_aucun_prix_ni_aucune_proposition_n_est_cree() throws Exception {
        importer(TICKET, MediaType.TEXT_PLAIN_VALUE, "false", "false").andExpect(status().isCreated());

        assertThat(compter("SELECT count(*) FROM releve_de_prix WHERE produit_id = ?", farine)).isZero();
        assertThat(compter("SELECT count(*) FROM proposition_produit p JOIN ticket t ON t.id = p.ticket_id WHERE t.compte_id = ?", karim))
                .isZero();
    }

    @Test
    void importer_deux_fois_le_meme_ticket_renvoie_409_sans_rien_creer_de_plus() throws Exception {
        importer(TICKET, MediaType.TEXT_PLAIN_VALUE, "true", "false").andExpect(status().isCreated());

        importer(TICKET, MediaType.TEXT_PLAIN_VALUE, "true", "false")
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        assertThat(compter("SELECT count(*) FROM ticket WHERE compte_id = ?", karim)).isEqualTo(1);
        assertThat(compter("SELECT count(*) FROM releve_de_prix WHERE produit_id = ?", farine)).isEqualTo(1);
    }

    @Test
    void un_fichier_qui_n_est_pas_une_image_lisible_est_refuse_en_415() throws Exception {
        importer(TICKET, MediaType.IMAGE_PNG_VALUE, "false", "false")
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void un_texte_sans_article_ni_total_est_illisible() throws Exception {
        importer("MERCI DE VOTRE VISITE\n", MediaType.TEXT_PLAIN_VALUE, "false", "false")
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void un_magasin_absent_de_la_base_n_empeche_pas_l_import_mais_aucun_prix_n_est_partage() throws Exception {
        importer(TICKET.replace("SUPER KADI TEST", "ZZZ QWX"), MediaType.TEXT_PLAIN_VALUE, "true", "true")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.magasin").doesNotExist())
                .andExpect(jsonPath("$.prixPartages").value(false))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.lignes.length()").value(2));

        assertThat(compter("SELECT count(*) FROM ticket WHERE compte_id = ? AND magasin_id IS NULL", karim)).isEqualTo(1);
        assertThat(compter("SELECT count(*) FROM releve_de_prix WHERE produit_id = ?", farine)).isZero();
        // la proposition de l'article inconnu est gardée, sans enseigne
        assertThat(compter("SELECT count(*) FROM proposition_produit p JOIN ticket t ON t.id = p.ticket_id "
                + "WHERE t.compte_id = ? AND p.libelle_brut = 'ARTICLE MYSTERE' AND p.enseigne_id IS NULL", karim)).isEqualTo(1);
    }

    @Test
    void sans_magasin_le_meme_ticket_importe_deux_fois_est_refuse() throws Exception {
        String inconnu = TICKET.replace("SUPER KADI TEST", "ZZZ QWX");
        importer(inconnu, MediaType.TEXT_PLAIN_VALUE, "false", "false").andExpect(status().isCreated());

        importer(inconnu, MediaType.TEXT_PLAIN_VALUE, "false", "false").andExpect(status().isConflict());
    }

    @Test
    void le_magasin_choisi_par_l_utilisateur_remplace_celui_de_l_en_tete() throws Exception {
        mockMvc.perform(multipart("/api/v1/tickets")
                        .file(fichier(TICKET.replace("SUPER KADI TEST", "ZZZ QWX"), MediaType.TEXT_PLAIN_VALUE))
                        .param("magasinId", String.valueOf(magasin))
                        .param("reutiliserPrix", "true")
                        .with(en(karim)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.magasin.id").value(magasin))
                .andExpect(jsonPath("$.prixPartages").value(true));

        mockMvc.perform(multipart("/api/v1/tickets")
                        .file(fichier(TICKET, MediaType.TEXT_PLAIN_VALUE))
                        .param("magasinId", "999999999")
                        .with(en(karim)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Magasin introuvable"));
    }

    @Test
    void l_utilisateur_retrouve_son_ticket_et_ses_lignes() throws Exception {
        String reponse = importer(TICKET, MediaType.TEXT_PLAIN_VALUE, "false", "false")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/v1/tickets/")))
                .andReturn().getResponse().getContentAsString();
        long ticketId = ((Number) JsonPath.read(reponse, "$.id")).longValue();

        mockMvc.perform(get("/api/v1/tickets").with(en(karim)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(ticketId))
                .andExpect(jsonPath("$[0].magasinNom").value("Super Kadi Test"))
                .andExpect(jsonPath("$[0].total").value(2.95))
                .andExpect(jsonPath("$[0].nombreLignes").value(2))
                .andExpect(jsonPath("$[0].aValider").value(1));

        mockMvc.perform(get("/api/v1/tickets/{id}", ticketId).with(en(karim)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticket.id").value(ticketId))
                .andExpect(jsonPath("$.lignes.length()").value(2))
                .andExpect(jsonPath("$.lignes[0].rang").value(1))
                .andExpect(jsonPath("$.lignes[0].produitLibelle").value("Farine de blé T45 (test ticket)"))
                .andExpect(jsonPath("$.lignes[0].etat").value("RAPPROCHEE_AUTO"))
                .andExpect(jsonPath("$.lignes[1].produitId").doesNotExist())
                .andExpect(jsonPath("$.lignes[1].etat").value("INCONNUE"));
    }

    @Test
    void un_utilisateur_ne_voit_pas_les_tickets_des_autres() throws Exception {
        String reponse = importer(TICKET, MediaType.TEXT_PLAIN_VALUE, "false", "false")
                .andReturn().getResponse().getContentAsString();
        long ticketId = ((Number) JsonPath.read(reponse, "$.id")).longValue();
        long sophie = UtilisateursSimulesDeTest.creer(jdbc, "sophie.ticket@kadi.test");

        mockMvc.perform(get("/api/v1/tickets").with(en(sophie)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/v1/tickets/{id}", ticketId).with(en(sophie)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void un_article_inconnu_est_conserve_comme_besoin_personnalise_en_attente_de_moderation() throws Exception {
        long ticketId = importerEtLireId();

        mockMvc.perform(post("/api/v1/tickets/{id}/besoins-personnalises", ticketId).with(en(karim))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rangs\": [2]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].rang").value(2))
                .andExpect(jsonPath("$[0].libelle").value("ARTICLE MYSTERE"));

        assertThat(compter("SELECT count(*) FROM besoin_personnalise WHERE compte_id = ? AND libelle = 'ARTICLE MYSTERE' "
                + "AND statut = 'EN_ATTENTE'", karim)).isEqualTo(1);

        // Le même article conservé une seconde fois réutilise le besoin existant.
        mockMvc.perform(post("/api/v1/tickets/{id}/besoins-personnalises", ticketId).with(en(karim))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rangs\": [2]}"))
                .andExpect(status().isOk());
        assertThat(compter("SELECT count(*) FROM besoin_personnalise WHERE compte_id = ?", karim)).isEqualTo(1);
    }

    @Test
    void une_ligne_deja_rapprochee_n_est_pas_conservee_et_rien_n_est_cree() throws Exception {
        long ticketId = importerEtLireId();

        mockMvc.perform(post("/api/v1/tickets/{id}/besoins-personnalises", ticketId).with(en(karim))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rangs\": [2, 1]}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Article non conservable"));

        assertThat(compter("SELECT count(*) FROM besoin_personnalise WHERE compte_id = ?", karim)).isZero();
    }

    @Test
    void on_ne_conserve_pas_les_articles_du_ticket_d_un_autre() throws Exception {
        long ticketId = importerEtLireId();
        long sophie = UtilisateursSimulesDeTest.creer(jdbc, "sophie.besoin@kadi.test");

        mockMvc.perform(post("/api/v1/tickets/{id}/besoins-personnalises", ticketId).with(en(sophie))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rangs\": [2]}"))
                .andExpect(status().isNotFound());
    }

    private long importerEtLireId() throws Exception {
        String reponse = importer(TICKET, MediaType.TEXT_PLAIN_VALUE, "false", "false")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(reponse, "$.id")).longValue();
    }

    private ResultActions importer(String texte, String typeMime, String reutiliserPrix, String reutiliserCatalogue)
            throws Exception {
        return mockMvc.perform(multipart("/api/v1/tickets")
                .file(fichier(texte, typeMime))
                .param("reutiliserPrix", reutiliserPrix)
                .param("reutiliserCatalogue", reutiliserCatalogue)
                .with(en(karim)));
    }

    private static MockMultipartFile fichier(String texte, String typeMime) {
        return new MockMultipartFile("fichier", "ticket.txt", typeMime, texte.getBytes(StandardCharsets.UTF_8));
    }

    private long compter(String sql, Object... parametres) {
        return jdbc.queryForObject(sql, Long.class, parametres);
    }
}
