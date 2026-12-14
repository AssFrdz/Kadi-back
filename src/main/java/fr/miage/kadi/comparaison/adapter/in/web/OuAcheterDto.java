package fr.miage.kadi.comparaison.adapter.in.web;

import fr.miage.kadi.comparaison.application.port.in.OffreDAutreUnite;
import fr.miage.kadi.comparaison.application.port.in.ResultatOuAcheter;
import fr.miage.kadi.comparaison.domain.model.Compromis;
import fr.miage.kadi.comparaison.domain.model.Offre;
import fr.miage.kadi.comparaison.domain.model.OffreEcartee;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** La réponse JSON de GET …/ou-acheter : montants en euros, distances en kilomètres. */
final class OuAcheterDto {

    private OuAcheterDto() {
    }

    record MagasinReponse(long magasinId, String magasin, BigDecimal prix, BigDecimal distanceKm, String confiance) {

        static MagasinReponse de(Offre offre) {
            return new MagasinReponse(offre.magasinId(), offre.magasin(), euros(offre.prixCentimes()),
                    km(offre.distanceHectometres()), offre.confiance().name());
        }
    }

    /** Un magasin gardé et ce qu'il rapporte face au plus proche ; le gain net est null si le déplacement n'est pas donné. */
    record RetenuReponse(MagasinReponse magasin, BigDecimal economie, BigDecimal detourKm, BigDecimal economieParKm,
            BigDecimal gainNet) {

        static RetenuReponse de(Compromis compromis) {
            return new RetenuReponse(MagasinReponse.de(compromis.offre()), euros(compromis.economieCentimes()),
                    km(compromis.detourHectometres()),
                    compromis.centimesParKm() == null ? null : euros(compromis.centimesParKm()),
                    compromis.gainNetCentimes() == null ? null : euros(compromis.gainNetCentimes()));
        }
    }

    /**
     * Un magasin écarté et pourquoi, en une phrase. Motif DOMINE : un témoin le bat sur les trois critères.
     * Motif UNITE_DIFFERENTE : son prix est dans une autre unité, il n'a pas de témoin (null).
     */
    record EcarteReponse(MagasinReponse magasin, MagasinReponse temoin, String raison, String motif) {

        static EcarteReponse de(OffreEcartee ecartee) {
            return new EcarteReponse(MagasinReponse.de(ecartee.offre()), MagasinReponse.de(ecartee.temoin()),
                    OuAcheterDto.raison(ecartee.temoin(), ecartee.offre()), "DOMINE");
        }

        static EcarteReponse de(OffreDAutreUnite autre) {
            return new EcarteReponse(MagasinReponse.de(autre.offre()), null,
                    "Prix " + UNITES.getOrDefault(autre.unite(), autre.unite()) + " : il ne se compare pas aux prix "
                            + UNITES.getOrDefault(autre.uniteComparee(), autre.uniteComparee()) + " des autres magasins.",
                    "UNITE_DIFFERENTE");
        }
    }

    private static final Map<String, String> UNITES = Map.of("PIECE", "à la pièce", "KILOGRAMME", "au kilo", "LITRE", "au litre");

    record OuAcheterReponse(List<RetenuReponse> retenus, List<EcarteReponse> ecartes) {

        static OuAcheterReponse de(ResultatOuAcheter resultat) {
            return new OuAcheterReponse(resultat.retenues().stream().map(RetenuReponse::de).toList(),
                    Stream.concat(resultat.ecartees().stream().map(EcarteReponse::de),
                            resultat.autreUnite().stream().map(EcarteReponse::de)).toList());
        }
    }

    /** « Leclerc Clichy est plus proche, moins cher et son prix est aussi sûr. » */
    static String raison(Offre temoin, Offre offre) {
        List<String> criteres = new ArrayList<>();
        criteres.add(temoin.distanceHectometres() < offre.distanceHectometres() ? "plus proche" : "aussi proche");
        criteres.add(temoin.prixCentimes() < offre.prixCentimes() ? "moins cher" : "au même prix");
        criteres.add(temoin.confiance().compareTo(offre.confiance()) > 0 ? "son prix est plus sûr" : "son prix est aussi sûr");
        return temoin.magasin() + " est " + criteres.get(0) + ", " + criteres.get(1) + " et " + criteres.get(2) + ".";
    }

    private static BigDecimal euros(long centimes) {
        return BigDecimal.valueOf(centimes, 2);
    }

    private static BigDecimal km(int hectometres) {
        return BigDecimal.valueOf(hectometres, 1);
    }
}
