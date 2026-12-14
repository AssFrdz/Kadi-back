package fr.miage.kadi.comparaison.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import fr.miage.kadi.comparaison.domain.exception.DonneeInvalideException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Les invariants du modèle de F3 (fiche F3, Modèle). */
class ModeleDeComparaisonTest {

    @ParameterizedTest
    @CsvSource({"91, 2.3", "-91, 2.3", "48.9, 181", "48.9, -181", "NaN, 2.3"})
    void une_position_hors_de_la_terre_est_refusee(double latitude, double longitude) {
        assertThatThrownBy(() -> new Position(latitude, longitude)).isInstanceOf(DonneeInvalideException.class);
    }

    @Test
    void le_prix_d_une_offre_est_arrondi_au_centime() {
        assertThat(offre("12.604").prixCentimes()).isEqualTo(1260);
        assertThat(offre("12.605").prixCentimes()).isEqualTo(1261);
    }

    @Test
    void une_offre_sans_prix_ou_a_distance_negative_est_refusee() {
        assertThatThrownBy(() -> offre("0.004")).isInstanceOf(DonneeInvalideException.class);
        assertThatThrownBy(() -> new Offre(1, "Lidl", 125, -1, Confiance.FAIBLE)).isInstanceOf(DonneeInvalideException.class);
        assertThatThrownBy(() -> new Offre(1, " ", 125, 3, Confiance.FAIBLE)).isInstanceOf(DonneeInvalideException.class);
    }

    @Test
    void le_temoin_d_une_offre_ecartee_doit_etre_retenu() {
        Offre leclerc = new Offre(1, "Leclerc", 1260, 18, Confiance.ELEVEE);
        Offre monoprix = new Offre(2, "Monoprix", 1420, 23, Confiance.ELEVEE);
        Offre lidl = new Offre(3, "Lidl", 1280, 31, Confiance.FAIBLE);

        assertThat(new FrontDePareto(List.of(leclerc), List.of(new OffreEcartee(monoprix, leclerc))).retenues())
                .containsExactly(leclerc);
        assertThatThrownBy(() -> new FrontDePareto(List.of(leclerc), List.of(new OffreEcartee(monoprix, lidl))))
                .isInstanceOf(DonneeInvalideException.class);
        assertThatThrownBy(() -> new OffreEcartee(monoprix, monoprix)).isInstanceOf(DonneeInvalideException.class);
    }

    @Test
    void en_voiture_le_cout_par_km_vient_de_la_consommation_et_du_prix_du_litre() {
        assertThat(Deplacement.enVoiture(5.5, null).coutParKmEuros()).isCloseTo(0.11, within(1e-9)); // 2 € le litre par défaut
        assertThat(Deplacement.enVoiture(6, 1.80).coutParKmEuros()).isCloseTo(0.108, within(1e-9));
        assertThat(Deplacement.aPied().coutParKmEuros()).isZero();
        assertThatThrownBy(() -> Deplacement.enVoiture(0, null)).isInstanceOf(DonneeInvalideException.class);
        assertThatThrownBy(() -> Deplacement.enVoiture(6, -2.0)).isInstanceOf(DonneeInvalideException.class);
    }

    private static Offre offre(String prixEuros) {
        return Offre.de(1, "Lidl", new BigDecimal(prixEuros), 10, Confiance.MOYENNE);
    }
}
