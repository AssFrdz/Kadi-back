package fr.miage.kadi.comparaison.domain.algo;

import fr.miage.kadi.comparaison.domain.model.Confiance;
import fr.miage.kadi.comparaison.domain.model.FrontDePareto;
import fr.miage.kadi.comparaison.domain.model.Offre;
import fr.miage.kadi.comparaison.domain.model.OffreEcartee;
import fr.miage.kadi.comparaison.domain.model.Position;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * L'algorithme de F3 · Où acheter ce produit (fiche F3, section Algorithme), en trois méthodes :
 * la distance entre deux points, la règle de dominance, et le front de Pareto par tri puis balayage.
 */
public final class OuAcheter {

    /** Rayon moyen de la Terre, en kilomètres. */
    private static final double RAYON_TERRE_KM = 6371.0;

    /** Ordre du balayage : chaque offre arrive après toutes celles qui pourraient la dominer. */
    private static final Comparator<Offre> ORDRE_DE_BALAYAGE = Comparator
            .comparingInt(Offre::distanceHectometres)
            .thenComparingLong(Offre::prixCentimes)
            .thenComparing(Offre::confiance, Comparator.reverseOrder());

    private OuAcheter() {
    }

    /** 1. Distance à vol d'oiseau (formule de haversine), arrondie aux 100 m. O(1). */
    public static int distanceHectometres(Position a, Position b) {
        double dLat = Math.toRadians(b.latitude() - a.latitude());
        double dLon = Math.toRadians(b.longitude() - a.longitude());
        double h = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(a.latitude())) * Math.cos(Math.toRadians(b.latitude())) * Math.pow(Math.sin(dLon / 2), 2);
        double km = 2 * RAYON_TERRE_KM * Math.asin(Math.sqrt(h));
        return (int) Math.round(km * 10);
    }

    /** 2. a domine b : au moins aussi bonne sur les trois critères, strictement meilleure sur un. O(1). */
    public static boolean domine(Offre a, Offre b) {
        boolean auMoinsAussiBonne = a.prixCentimes() <= b.prixCentimes()
                && a.distanceHectometres() <= b.distanceHectometres()
                && a.confiance().auMoinsAussiSureQue(b.confiance());
        boolean strictementMeilleure = a.prixCentimes() < b.prixCentimes()
                || a.distanceHectometres() < b.distanceHectometres()
                || a.confiance().compareTo(b.confiance()) > 0;
        return auMoinsAussiBonne && strictementMeilleure;
    }

    /**
     * 3. Les offres qu'aucune autre ne domine, et pour chaque offre écartée, un témoin qui la domine.
     * Tri en O(n log n), puis un seul parcours où chaque offre lit une case et en met à jour au plus trois.
     */
    public static FrontDePareto frontDePareto(List<Offre> offres) {
        // meilleurPrix[n] : l'offre retenue la moins chère parmi celles dont la confiance est au moins n
        Offre[] meilleurPrix = new Offre[Confiance.values().length];
        List<Offre> retenues = new ArrayList<>();
        List<OffreEcartee> ecartees = new ArrayList<>();

        for (Offre offre : offres.stream().sorted(ORDRE_DE_BALAYAGE).toList()) {
            int niveau = offre.confiance().ordinal();
            Offre temoin = meilleurPrix[niveau];
            if (temoin != null && domine(temoin, offre)) {
                ecartees.add(new OffreEcartee(offre, temoin));
            } else {
                retenues.add(offre);
                for (int n = 0; n <= niveau; n++) {
                    if (meilleurPrix[n] == null || offre.prixCentimes() < meilleurPrix[n].prixCentimes()) {
                        meilleurPrix[n] = offre;
                    }
                }
            }
        }
        return new FrontDePareto(retenues, ecartees);
    }
}
