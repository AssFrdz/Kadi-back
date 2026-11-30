package fr.miage.kadi.prix.application.port.in;

import java.util.List;

/**
 * Trouver le magasin d'une saisie ou d'une consultation de prix (le nom contient les mots tapés).
 * Le produit, lui, se trouve avec la recherche du catalogue (F1).
 */
public interface RechercherPourLaSaisie {

    record MagasinTrouve(long id, String nom, String enseigne) {
    }

    /** Par mots du nom du magasin ou de son enseigne ; vide en dessous de 2 caractères. */
    List<MagasinTrouve> magasins(String recherche);
}
