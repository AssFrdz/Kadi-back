package fr.miage.kadi.comparaison.adapter.out.prix;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.kadi.comparaison.domain.exception.ProduitInconnuException;
import fr.miage.kadi.prix.domain.exception.MagasinInconnuException;

import fr.miage.kadi.prix.domain.model.NiveauDeConfiance;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** F3 reprend la confiance de F2 telle quelle, et traduit ses exceptions pour ne jamais laisser passer une erreur 500. */
class PrixDesMagasinsParF2Test {

    @ParameterizedTest
    @EnumSource(NiveauDeConfiance.class)
    void chaque_niveau_de_confiance_de_f2_garde_son_nom_dans_f3(NiveauDeConfiance niveauF2) {
        assertThat(PrixDesMagasinsParF2.confiance(niveauF2).name()).isEqualTo(niveauF2.name());
    }

    @Test
    void un_magasin_disparu_pour_f2_n_a_simplement_pas_de_prix() {
        PrixDesMagasinsParF2 adaptateur = new PrixDesMagasinsParF2((produitId, magasinId) -> {
            throw new MagasinInconnuException(magasinId);
        });

        assertThat(adaptateur.prix(1, 2)).isEmpty();
    }

    @Test
    void un_produit_inconnu_de_f2_devient_le_produit_inconnu_de_f3() {
        PrixDesMagasinsParF2 adaptateur = new PrixDesMagasinsParF2((produitId, magasinId) -> {
            throw new fr.miage.kadi.prix.domain.exception.ProduitInconnuException(produitId);
        });

        assertThatThrownBy(() -> adaptateur.prix(1, 2)).isInstanceOf(ProduitInconnuException.class);
    }
}
