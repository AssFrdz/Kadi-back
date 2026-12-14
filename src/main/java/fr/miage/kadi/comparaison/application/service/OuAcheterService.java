package fr.miage.kadi.comparaison.application.service;

import fr.miage.kadi.comparaison.application.port.in.DemandeOuAcheter;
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
import java.util.Collection;
import java.util.TreeMap;
import java.util.List;
import java.util.Map;

/**
 * Construit une offre par magasin du rayon (distance, puis prix et confiance de F2), puis confie le classement
 * à l'algorithme. Pour m magasins : m calculs de prix par F2, puis O(m log m) pour le front.
 */
public class OuAcheterService implements TrouverOuAcheter {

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
        for (MagasinSitue magasin : magasins.autourDe(demande.produitId(), demande.position(), demande.rayonKm())) {
            int distance = OuAcheter.distanceHectometres(demande.position(), magasin.position());
            // le port renvoie un carré : on ne garde que le cercle du rayon demandé
            if (distance > demande.rayonKm() * 10) {
                continue;
            }
            prix.prix(demande.produitId(), magasin.id()).ifPresent((PrixConnu connu) -> offresParUnite
                    .computeIfAbsent(connu.unite(), unite -> new ArrayList<>())
                    .add(Offre.de(magasin.id(), magasin.nom(), connu.prixEuros(), distance, connu.confiance())));
        }
        FrontDePareto front = OuAcheter.frontDePareto(uniteLaPlusFrequente(offresParUnite.values()));
        return new ResultatOuAcheter(OuAcheter.compromis(front, demande.deplacement()), front.ecartees());
    }

    /** On ne compare que des prix de même unité : celle que donnent le plus de magasins. */
    private static List<Offre> uniteLaPlusFrequente(Collection<List<Offre>> offresParUnite) {
        return offresParUnite.stream().max((a, b) -> Integer.compare(a.size(), b.size())).orElse(List.of());
    }
}
