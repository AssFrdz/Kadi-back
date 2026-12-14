package fr.miage.kadi.comparaison.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.kadi.comparaison.application.port.in.DemandeOuAcheter;
import fr.miage.kadi.comparaison.application.port.in.ResultatOuAcheter;
import fr.miage.kadi.comparaison.application.port.out.MagasinsProches;
import fr.miage.kadi.comparaison.application.port.out.PrixDesMagasins;
import fr.miage.kadi.comparaison.domain.exception.DonneeInvalideException;
import fr.miage.kadi.comparaison.domain.exception.ProduitInconnuException;
import fr.miage.kadi.comparaison.domain.model.Confiance;
import fr.miage.kadi.comparaison.domain.model.Deplacement;
import fr.miage.kadi.comparaison.domain.model.Position;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Le service de F3 avec de faux ports : rayon en cercle, prix de F2, unité commune, produit inconnu. */
class OuAcheterServiceTest {

    private static final long LESSIVE = 42;
    private static final Position KARIM = new Position(48.904, 2.306);

    private final FauxMagasins magasins = new FauxMagasins();
    private final FauxPrix prix = new FauxPrix();
    private final OuAcheterService service = new OuAcheterService(magasins, prix);

    @Test
    void le_service_compare_les_magasins_du_rayon_avec_les_prix_de_f2() {
        magasin(1, "Carrefour City", 0.0054, 0, "13.40", "PIECE", Confiance.MOYENNE);   // 0,6 km
        magasin(3, "Leclerc", 0.0162, 0, "12.60", "PIECE", Confiance.ELEVEE);           // 1,8 km
        magasin(4, "Monoprix", 0.0207, 0, "14.20", "PIECE", Confiance.ELEVEE);          // 2,3 km
        magasin(6, "Auchan", 0.0378, 0, "11.95", "PIECE", Confiance.MOYENNE);           // 4,2 km
        magasin(8, "Hors du cercle", 0.04, 0.06, "1.00", "PIECE", Confiance.ELEVEE);   // 6,2 km : dans le carré, hors du cercle
        magasin(9, "Sans prix", 0.001, 0, null, null, null);

        ResultatOuAcheter resultat = service.trouver(new DemandeOuAcheter(LESSIVE, KARIM, 5, Deplacement.enVoiture(7.5, null)));

        assertThat(resultat.retenues()).extracting(c -> c.offre().magasin()).containsExactly("Carrefour City", "Leclerc", "Auchan");
        assertThat(resultat.retenues().get(1).gainNetCentimes()).isEqualTo(44);
        assertThat(resultat.ecartees()).extracting(e -> e.offre().magasin() + " < " + e.temoin().magasin())
                .containsExactly("Monoprix < Leclerc");
    }

    @Test
    void un_prix_dans_une_autre_unite_est_ecarte_avec_son_unite_et_non_oublie() {
        magasin(1, "Lidl", 0.0054, 0, "3.20", "PIECE", Confiance.MOYENNE);
        magasin(2, "Aldi", 0.0162, 0, "3.10", "PIECE", Confiance.MOYENNE);
        magasin(3, "Netto", 0.0180, 0, "3.30", "PIECE", Confiance.FAIBLE);
        magasin(4, "Casino", 0.0200, 0, "3.50", "PIECE", Confiance.FAIBLE);
        magasin(5, "Super U", 0.0250, 0, "3.40", "PIECE", Confiance.FAIBLE);
        magasin(6, "Marché", 0.0207, 0, "0.90", "KILOGRAMME", Confiance.ELEVEE);

        ResultatOuAcheter resultat = service.trouver(new DemandeOuAcheter(LESSIVE, KARIM, 5, null));

        assertThat(resultat.retenues()).extracting(c -> c.offre().magasin()).containsExactly("Lidl", "Aldi");
        assertThat(resultat.retenues().get(1).gainNetCentimes()).isNull();
        assertThat(resultat.ecartees()).hasSize(3);
        assertThat(resultat.autreUnite()).singleElement().satisfies(autre -> {
            assertThat(autre.offre().magasin()).isEqualTo("Marché");
            assertThat(autre.unite()).isEqualTo("KILOGRAMME");
            assertThat(autre.uniteComparee()).isEqualTo("PIECE");
        });
    }

    @Test
    void sans_aucun_prix_dans_le_rayon_toutes_les_listes_sont_vides() {
        magasin(9, "Sans prix", 0.001, 0, null, null, null);

        ResultatOuAcheter resultat = service.trouver(new DemandeOuAcheter(LESSIVE, KARIM, 5, null));

        assertThat(resultat.retenues()).isEmpty();
        assertThat(resultat.ecartees()).isEmpty();
        assertThat(resultat.autreUnite()).isEmpty();
    }

    @Test
    void seuls_les_magasins_les_plus_proches_sont_interroges_dans_f2() {
        // 40 magasins de 0,1 à 4,0 km, tous dans le rayon : F2 n'est appelé que pour les plus proches
        for (int i = 1; i <= 40; i++) {
            magasin(i, "Magasin " + i, 0.0009 * i, 0, "5.00", "PIECE", Confiance.MOYENNE);
        }

        service.trouver(new DemandeOuAcheter(LESSIVE, KARIM, 5, null));

        assertThat(prix.interroges).hasSize(OuAcheterService.MAGASINS_INTERROGES_MAXIMUM)
                .containsExactlyInAnyOrderElementsOf(java.util.stream.LongStream.rangeClosed(1, OuAcheterService.MAGASINS_INTERROGES_MAXIMUM)
                        .boxed().toList());
    }

    @Test
    void le_rayon_se_compare_a_la_distance_exacte_et_non_a_la_distance_arrondie() {
        double degreParKm = 180 / (Math.PI * 6371.0);
        magasin(1, "À 4,96 km", 4.96 * degreParKm, 0, "3.00", "PIECE", Confiance.MOYENNE);   // arrondi à 5,0 km : dedans
        magasin(2, "À 5,04 km", 5.04 * degreParKm, 0, "2.00", "PIECE", Confiance.ELEVEE);    // arrondi à 5,0 km : dehors

        ResultatOuAcheter resultat = service.trouver(new DemandeOuAcheter(LESSIVE, KARIM, 5, null));

        assertThat(resultat.retenues()).extracting(c -> c.offre().magasin()).containsExactly("À 4,96 km");
        assertThat(prix.interroges).containsExactly(1L);
    }

    @Test
    void un_produit_inconnu_ou_un_rayon_absurde_est_refuse() {
        assertThatThrownBy(() -> service.trouver(new DemandeOuAcheter(7, KARIM, 5, null)))
                .isInstanceOf(ProduitInconnuException.class);
        assertThatThrownBy(() -> new DemandeOuAcheter(LESSIVE, KARIM, 0, null)).isInstanceOf(DonneeInvalideException.class);
        assertThatThrownBy(() -> new DemandeOuAcheter(LESSIVE, KARIM, 80, null)).isInstanceOf(DonneeInvalideException.class);
        assertThatThrownBy(() -> new DemandeOuAcheter(LESSIVE, KARIM, 21, null)).isInstanceOf(DonneeInvalideException.class);
    }

    private void magasin(long id, String nom, double nord, double est, String prixEuros, String unite, Confiance confiance) {
        magasins.connus.add(new MagasinsProches.MagasinSitue(id, nom, new Position(KARIM.latitude() + nord, KARIM.longitude() + est)));
        if (prixEuros != null) {
            prix.connus.put(id, new PrixDesMagasins.PrixConnu(new BigDecimal(prixEuros), unite, confiance));
        }
    }

    /** Rend tous les magasins connus, comme si tous étaient dans le carré demandé. */
    private static final class FauxMagasins implements MagasinsProches {
        private final List<MagasinSitue> connus = new ArrayList<>();

        @Override
        public boolean produitExiste(long produitId) {
            return produitId == LESSIVE;
        }

        @Override
        public List<MagasinSitue> autourDe(long produitId, Position centre, double rayonKm) {
            return connus;
        }
    }

    private static final class FauxPrix implements PrixDesMagasins {
        private final Map<Long, PrixConnu> connus = new HashMap<>();
        private final List<Long> interroges = new ArrayList<>();

        @Override
        public Optional<PrixConnu> prix(long produitId, long magasinId) {
            interroges.add(magasinId);
            return Optional.ofNullable(connus.get(magasinId));
        }
    }
}
