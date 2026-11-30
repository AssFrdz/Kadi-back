package fr.miage.kadi.prix.application.service;

import fr.miage.kadi.prix.application.port.in.RechercherPourLaSaisie;
import fr.miage.kadi.prix.application.port.out.CatalogueDeRecherche;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Recherche de magasins : découpe le texte tapé en mots, puis les cherche tous dans les noms. */
public class RechercheService implements RechercherPourLaSaisie {

    static final int LIMITE = 20;
    private static final int MOTS_MAXIMUM = 5;

    private final CatalogueDeRecherche catalogue;

    public RechercheService(CatalogueDeRecherche catalogue) {
        this.catalogue = catalogue;
    }

    @Override
    public List<MagasinTrouve> magasins(String recherche) {
        String texte = nettoyer(recherche);
        if (texte.length() < 2) {
            return List.of();
        }
        return catalogue.magasinsContenant(mots(texte), LIMITE);
    }

    private static String nettoyer(String recherche) {
        return recherche == null ? "" : recherche.strip().toLowerCase(Locale.FRENCH);
    }

    private static List<String> mots(String texte) {
        return Arrays.stream(texte.split("\\s+")).limit(MOTS_MAXIMUM).toList();
    }
}
