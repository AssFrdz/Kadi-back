package fr.miage.kadi.ticket.application.exception;

/**
 * Levée quand le magasin du ticket n'a pas été reconnu dans l'en-tête et que l'utilisateur n'en a pas choisi,
 * ou que le magasin choisi n'existe pas : l'API répond 422 et l'utilisateur choisit le magasin dans la liste.
 */
public class MagasinIntrouvableException extends RuntimeException {

    public MagasinIntrouvableException(String message) {
        super(message);
    }
}
