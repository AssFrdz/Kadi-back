package fr.miage.kadi.comparaison.application.service;

import fr.miage.kadi.comparaison.application.port.in.DemandeOuAcheter;
import fr.miage.kadi.comparaison.application.port.in.OffreDAutreUnite;
import fr.miage.kadi.comparaison.application.port.in.ResultatOuAcheter;
import fr.miage.kadi.comparaison.application.port.in.TrouverOuAcheter;
import fr.miage.kadi.comparaison.application.port.out.MagasinsProches;
import fr.miage.kadi.comparaison.application.port.out.MagasinsProches.MagasinSitue;
import fr.miage.kadi.comparaison.application.port.out.PrixDesMagasins;
import fr.miage.kadi.comparaison.application.port.out.PrixDesMagasins.PrixConnu;
import fr.miage.kadi.comparaison.domain.algo.OuAcheter;
import fr.miage.kadi.comparaison.domain.exception.ProduitInconnuException;
import fr.miage.kadi.comparaison.domain.model.FrontDePareto;
import fr.miage.kadi.comparaison.domain.model.Offre;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Construit une offre par magasin du rayon (distance, puis prix et confiance de F2), puis confie le classement
 * à l'algorithme. Chaque prix est un calcul complet de F2 : seuls les 30 magasins les plus proches sont interrogés.
 * Pour m magasins dans le rayon : O(m log m) pour les trier, au plus 30 calculs de prix, puis le front.
 */
public class OuAcheterService implements TrouverOuAcheter {

    /** Au plus 30 calculs de prix par F2 par recherche, quel que soit le nombre de magasins du rayon. */
    public static final int MAGASINS_INTERROGES_MAXIMUM = 30;

    private final MagasinsProches magasins;
    private final PrixDesMagasins prix;

    public OuAcheterService(MagasinsProches magasins, PrixDesMagasins prix) {
        this.magasins = magasins;
        this.prix = prix;
    }

    @Override
    public ResultatOuAcheter trouver(DemandeOuAcheter demande) {
        if (!magasins.produitExiste(demande.produitId())) {
            throw new ProduitInconnuException(demande.produitId());
        }
        // TreeMap : à égalité de fréquence, le choix de l'unité ne dépend pas du hasard
        Map<String, List<Offre>> offresParUnite = new TreeMap<>();
        for (MagasinADistance proche : lesPlusProches(demande)) {
            MagasinSitue magasin = proche.magasin();
            int distance = OuAcheter.distanceHectometres(demande.position(), magasin.position());
            prix.prix(demande.produitId(), magasin.id()).ifPresent((PrixConnu connu) -> offresParUnite
                    .computeIfAbsent(connu.unite(), unite -> new ArrayList<>())
                    .add(Offre.de(magasin.id(), magasin.nom(), connu.prixEuros(), distance, connu.confiance())));
        }
        String unite = uniteLaPlusFrequente(offresParUnite);
        if (unite == null) {
            return new ResultatOuAcheter(List.of(), List.of(), List.of());
        }
        FrontDePareto front = OuAcheter.frontDePareto(offresParUnite.getOrDefault(unite, List.of()));
        List<OffreDAutreUnite> autreUnite = new ArrayList<>();
        offresParUnite.forEach((autre, offres) -> {
            if (!autre.equals(unite)) {
                offres.forEach(offre -> autreUnite.add(new OffreDAutreUnite(offre, autre, unite)));
            }
        });
        return new ResultatOuAcheter(OuAcheter.compromis(front, demande.deplacement()), front.ecartees(), autreUnite);
    }

    /**
     * Les magasins du cercle (le port renvoie un carré), du plus proche au plus loin, limités aux 30 premiers.
     * Le rayon se compare à la distance exacte : arrondie aux 100 m, un magasin à 5,04 km entrerait dans 5 km.
     */
    private List<MagasinADistance> lesPlusProches(DemandeOuAcheter demande) {
        return magasins.autourDe(demande.produitId(), demande.position(), demande.rayonKm()).stream()
                .map(magasin -> new MagasinADistance(magasin, OuAcheter.distanceKm(demande.position(), magasin.position())))
                .filter(proche -> proche.distanceKm() <= demande.rayonKm())
                .sorted(Comparator.comparingDouble(MagasinADistance::distanceKm))
                .limit(MAGASINS_INTERROGES_MAXIMUM)
                .toList();
    }

    private record MagasinADistance(MagasinSitue magasin, double distanceKm) {
    }

    /**
     * On ne compare que des prix de même unité : celle que donnent le plus de magasins (à égalité, la première
     * dans l'ordre alphabétique, grâce à la TreeMap). Les autres sont rendues à part, avec leur unité.
     */
    private static String uniteLaPlusFrequente(Map<String, List<Offre>> offresParUnite) {
        String laPlusFrequente = null;
        for (Map.Entry<String, List<Offre>> entree : offresParUnite.entrySet()) {
            if (laPlusFrequente == null || entree.getValue().size() > offresParUnite.get(laPlusFrequente).size()) {
                laPlusFrequente = entree.getKey();
            }
        }
        return laPlusFrequente;
    }
}
