package fr.miage.kadi.comparaison.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.kadi.comparaison.adapter.in.web.OuAcheterDto.EcarteReponse;
import fr.miage.kadi.comparaison.application.port.in.OffreDAutreUnite;
import fr.miage.kadi.comparaison.application.port.in.ResultatOuAcheter;
import fr.miage.kadi.comparaison.domain.model.Compromis;
import fr.miage.kadi.comparaison.domain.model.Confiance;
import fr.miage.kadi.comparaison.domain.model.Offre;
import fr.miage.kadi.comparaison.domain.model.OffreEcartee;
import java.util.List;
import org.junit.jupiter.api.Test;

/** La réponse JSON : un magasin écarté pour son unité figure dans « ecartes », sans témoin, avec une raison claire. */
class OuAcheterDtoTest {

    private static final Offre LIDL = new Offre(1, "Lidl", 320, 6, Confiance.MOYENNE);
    private static final Offre NETTO = new Offre(2, "Netto", 330, 18, Confiance.FAIBLE);
    private static final Offre MARCHE = new Offre(3, "Marché", 90, 23, Confiance.ELEVEE);

    @Test
    void un_magasin_dans_une_autre_unite_est_dans_les_ecartes_avec_sa_raison() {
        ResultatOuAcheter resultat = new ResultatOuAcheter(List.of(new Compromis(LIDL, 0, 0, null)),
                List.of(new OffreEcartee(NETTO, LIDL)), List.of(new OffreDAutreUnite(MARCHE, "KILOGRAMME", "PIECE")));

        List<EcarteReponse> ecartes = OuAcheterDto.OuAcheterReponse.de(resultat).ecartes();

        assertThat(ecartes).extracting(e -> e.magasin().magasin(), EcarteReponse::motif)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("Netto", "DOMINE"),
                        org.assertj.core.groups.Tuple.tuple("Marché", "UNITE_DIFFERENTE"));
        assertThat(ecartes.get(1).temoin()).isNull();
        assertThat(ecartes.get(1).raison())
                .isEqualTo("Prix au kilo : il ne se compare pas aux prix à la pièce des autres magasins.");
    }
}
