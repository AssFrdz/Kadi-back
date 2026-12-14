package fr.miage.kadi.comparaison.application.port.in;

/** F3 · Où acheter ce produit. */
public interface TrouverOuAcheter {

    /** @throws fr.miage.kadi.comparaison.domain.exception.ProduitInconnuException si le produit n'existe pas */
    ResultatOuAcheter trouver(DemandeOuAcheter demande);
}
