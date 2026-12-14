package fr.miage.kadi.comparaison.domain.algo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.kadi.comparaison.domain.exception.DonneeInvalideException;
import fr.miage.kadi.comparaison.domain.model.Compromis;
import fr.miage.kadi.comparaison.domain.model.Confiance;
import fr.miage.kadi.comparaison.domain.model.FrontDePareto;
import fr.miage.kadi.comparaison.domain.model.Offre;
import fr.miage.kadi.comparaison.domain.model.OffreEcartee;
import fr.miage.kadi.comparaison.domain.model.Position;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import org.junit.jupiter.api.Test;

/** L'algorithme de F3 face au scénario de Karim et à un oracle évident : comparer toutes les paires (fiche F3). */
class OuAcheterTest {

    private static final Offre A = new Offre(1, "Carrefour City", 1340, 6, Confiance.MOYENNE);
    private static final Offre B = new Offre(2, "Franprix", 1390, 9, Confiance.FAIBLE);
    private static final Offre C = new Offre(3, "Leclerc Clichy", 1260, 18, Confiance.ELEVEE);
    private static final Offre D = new Offre(4, "Monoprix", 1420, 23, Confiance.ELEVEE);
    private static final Offre E = new Offre(5, "Lidl", 1280, 31, Confiance.FAIBLE);
    private static final Offre F = new Offre(6, "Auchan", 1195, 42, Confiance.MOYENNE);
    private static final Offre G = new Offre(7, "Intermarché", 1260, 48, Confiance.MOYENNE);

    @Test
    void la_distance_est_a_vol_d_oiseau_et_arrondie_aux_100_metres() {
        Position paris = new Position(48.8566, 2.3522);

        assertThat(OuAcheter.distanceHectometres(paris, new Position(45.7640, 4.8357))).isEqualTo(3915); // Lyon, 391,5 km
        assertThat(OuAcheter.distanceHectometres(paris, paris)).isZero();
        assertThat(OuAcheter.distanceHectometres(paris, new Position(48.8566, 2.3528))).isZero(); // 44 m
    }

    @Test
    void une_offre_domine_si_elle_est_au_moins_aussi_bonne_partout_et_meilleure_sur_un_critere() {
        assertThat(OuAcheter.domine(C, D)).isTrue();           // plus proche et moins chère, aussi sûre
        assertThat(OuAcheter.domine(A, F)).isFalse();          // plus proche mais plus chère : un compromis
        assertThat(OuAcheter.domine(F, A)).isFalse();
        Offre jumelle = new Offre(8, "Lidl bis", 1280, 31, Confiance.FAIBLE);
        assertThat(OuAcheter.domine(E, jumelle)).isFalse();    // identiques : aucune ne domine l'autre
    }

    @Test
    void karim_garde_le_plus_proche_le_compromis_sur_et_le_moins_cher() {
        FrontDePareto front = OuAcheter.frontDePareto(List.of(G, E, A, D, F, B, C));

        assertThat(front.retenues()).containsExactly(A, C, F);
        assertThat(front.ecartees()).containsExactlyInAnyOrder(
                new OffreEcartee(B, A), new OffreEcartee(D, C), new OffreEcartee(E, C), new OffreEcartee(G, F));
    }

    @Test
    void chaque_magasin_garde_dit_ce_qu_il_rapporte_par_km_et_net_du_trajet() {
        FrontDePareto front = OuAcheter.frontDePareto(List.of(G, E, A, D, F, B, C));

        List<Compromis> aPied = OuAcheter.compromis(front, null);
        List<Compromis> enVoiture = OuAcheter.compromis(front, 0.15);

        // Leclerc : 0,80 € de moins pour 2 × 1,2 km de détour, soit 0,33 €/km ; à 0,15 €/km, il reste 0,44 €
        assertThat(aPied.get(1)).isEqualTo(new Compromis(C, 80, 24, null));
        assertThat(aPied.get(1).centimesParKm()).isEqualTo(33);
        assertThat(enVoiture.get(1).gainNetCentimes()).isEqualTo(44);
        // Auchan : 1,45 € de moins pour 7,2 km de détour, soit 0,20 €/km ; à 0,15 €/km, il reste 0,37 €
        assertThat(enVoiture.get(2)).isEqualTo(new Compromis(F, 145, 72, 37L));
        // le plus proche : ni économie ni détour
        assertThat(enVoiture.get(0)).isEqualTo(new Compromis(A, 0, 0, 0L));
        assertThat(enVoiture.get(0).centimesParKm()).isNull();
        assertThatThrownBy(() -> OuAcheter.compromis(front, -0.10)).isInstanceOf(DonneeInvalideException.class);
    }

    @Test
    void deux_offres_egales_une_fois_arrondies_sont_gardees_toutes_les_deux() {
        Offre lidl = Offre.de(1, "Lidl", new BigDecimal("12.601"), 18, Confiance.MOYENNE);
        Offre aldi = Offre.de(2, "Aldi", new BigDecimal("12.604"), 18, Confiance.MOYENNE);

        assertThat(OuAcheter.frontDePareto(List.of(lidl, aldi)).retenues()).containsExactlyInAnyOrder(lidl, aldi);
        assertThat(OuAcheter.frontDePareto(List.of()).retenues()).isEmpty();
    }

    @Property(tries = 2000)
    void le_balayage_donne_le_meme_front_que_la_comparaison_de_toutes_les_paires(@ForAll("offres") List<Offre> offres) {
        FrontDePareto front = OuAcheter.frontDePareto(offres);

        assertThat(front.retenues()).containsExactlyInAnyOrderElementsOf(frontNaif(offres));
        assertThat(front.retenues().size() + front.ecartees().size()).isEqualTo(offres.size());
        for (OffreEcartee ecartee : front.ecartees()) {
            assertThat(OuAcheter.domine(ecartee.temoin(), ecartee.offre())).isTrue();
        }
    }

    /** L'oracle, évident mais en O(n²) : une offre est retenue si aucune autre ne la domine. */
    private static List<Offre> frontNaif(List<Offre> offres) {
        List<Offre> retenues = new ArrayList<>();
        for (Offre candidate : offres) {
            if (offres.stream().noneMatch(autre -> OuAcheter.domine(autre, candidate))) {
                retenues.add(candidate);
            }
        }
        return retenues;
    }

    /** Des prix et des distances dans de petits intervalles, pour provoquer beaucoup d'égalités. */
    @Provide
    Arbitrary<List<Offre>> offres() {
        Arbitrary<int[]> criteres = Combinators.combine(
                        Arbitraries.integers().between(1, 15),
                        Arbitraries.integers().between(0, 10),
                        Arbitraries.of(Confiance.class).map(Enum::ordinal))
                .as((prix, distance, confiance) -> new int[] {prix, distance, confiance});
        return criteres.list().ofMaxSize(40).map(liste -> {
            List<Offre> offres = new ArrayList<>();
            for (int i = 0; i < liste.size(); i++) {
                int[] c = liste.get(i);
                offres.add(new Offre(i + 1, "Magasin " + (i + 1), c[0], c[1], Confiance.values()[c[2]]));
            }
            return offres;
        });
    }
}
