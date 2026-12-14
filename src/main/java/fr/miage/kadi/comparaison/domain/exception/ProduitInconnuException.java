package fr.miage.kadi.comparaison.domain.exception;

/** Levée quand on cherche où acheter un produit que Kadi ne connaît pas. */
public class ProduitInconnuException extends RuntimeException {

    public ProduitInconnuException(long produitId) {
        super("Produit inconnu : " + produitId);
    }
}
