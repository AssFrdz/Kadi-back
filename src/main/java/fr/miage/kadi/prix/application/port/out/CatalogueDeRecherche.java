package fr.miage.kadi.prix.application.port.out;

import fr.miage.kadi.prix.application.port.in.RechercherPourLaSaisie.MagasinTrouve;
import java.util.List;

/** Les magasins dont le nom ou l'enseigne contient tous les mots donnés (déjà en minuscules). */
public interface CatalogueDeRecherche {

    List<MagasinTrouve> magasinsContenant(List<String> mots, int limite);
}
