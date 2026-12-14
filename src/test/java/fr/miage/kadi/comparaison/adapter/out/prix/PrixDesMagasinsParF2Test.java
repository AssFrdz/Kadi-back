package fr.miage.kadi.comparaison.adapter.out.prix;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.kadi.prix.domain.model.NiveauDeConfiance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** F3 reprend la confiance calculée par F2 telle quelle : chaque niveau de F2 donne le niveau du même nom. */
class PrixDesMagasinsParF2Test {

    @ParameterizedTest
    @EnumSource(NiveauDeConfiance.class)
    void chaque_niveau_de_confiance_de_f2_garde_son_nom_dans_f3(NiveauDeConfiance niveauF2) {
        assertThat(PrixDesMagasinsParF2.confiance(niveauF2).name()).isEqualTo(niveauF2.name());
    }
}
