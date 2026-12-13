package fr.miage.kadi.ticket.application.exception;

/**
 * Levée quand le magasin choisi par l'utilisateur n'existe pas : l'API répond 422.
 * Un magasin simplement non reconnu dans l'en-tête n'est pas une erreur : le ticket est importé sans magasin.
 */
public class MagasinIntrouvableException extends RuntimeException {

    public MagasinIntrouvableException(String message) {
        super(message);
    }
}
