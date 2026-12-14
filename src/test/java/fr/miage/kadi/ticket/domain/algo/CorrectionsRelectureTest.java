package fr.miage.kadi.ticket.domain.algo;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.kadi.ticket.domain.model.LibelleAnalyse;
import fr.miage.kadi.ticket.domain.model.ProduitCandidat;
import fr.miage.kadi.ticket.domain.model.TicketLu;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Les trois défauts relevés en relecture de la PR F4 (numéro, ligne de téléphone, score sans marque). */
class CorrectionsRelectureTest {

    private final LecteurDeTicket lecteur = new LecteurDeTicket();

    @Test
    void le_numero_du_ticket_est_lu_apres_n_degre() {
        TicketLu ticket = lecteur.lire(List.of(
                "SUPER KADI DEMO", "14/11/2026 18:42", "LAIT DEMI ECR 1L  0,99", "TOTAL  0,99", "CB  0,99",
                "TICKET N° 0042-1187"));

        assertThat(ticket.numeroTicket()).contains("0042-1187");
    }

    @Test
    void la_ligne_de_telephone_n_est_pas_un_article_et_la_date_qui_suit_est_lue() {
        TicketLu ticket = lecteur.lire(List.of(
                "SUPER KADI DEMO", "12 RUE DES LILAS", "75011 PARIS", "TEL 01 23 45 67 89", "14/11/2026 18:42",
                "LAIT DEMI ECR 1L  0,99", "TOTAL  0,99"));

        assertThat(ticket.articles()).hasSize(1);
        assertThat(ticket.articles().get(0).libelleBrut()).isEqualTo("LAIT DEMI ECR 1L");
        assertThat(ticket.acheteLe()).contains(LocalDateTime.of(2026, 11, 14, 18, 42));
    }

    @Test
    void la_date_imprimee_en_bas_du_ticket_est_lue() {
        TicketLu ticket = lecteur.lire(List.of(
                "SUPER KADI DEMO", "LAIT DEMI ECR 1L  0,99", "TOTAL  0,99", "CB  0,99", "14/11/2026 18:42"));

        assertThat(ticket.acheteLe()).contains(LocalDateTime.of(2026, 11, 14, 18, 42));
    }

    @Test
    void un_libelle_sans_marque_peut_atteindre_le_seuil_de_validation() {
        Normaliseur normaliseur = new Normaliseur();
        ScoreDeRessemblance score = new ScoreDeRessemblance(new SimilariteDice());
        LibelleAnalyse libelle = normaliseur.analyser("FARINE T45 1KG", Map.of());
        LibelleAnalyse catalogue = normaliseur.analyser("Farine de blé T45 1 kg", Map.of());
        ProduitCandidat farine = new ProduitCandidat(7, "Farine de blé T45 1 kg", catalogue.nom(),
                Optional.of("francine"), catalogue.format());

        assertThat(score.score(libelle, farine)).isGreaterThanOrEqualTo(RapprochementGlouton.SEUIL_VALIDATION);
    }
}
