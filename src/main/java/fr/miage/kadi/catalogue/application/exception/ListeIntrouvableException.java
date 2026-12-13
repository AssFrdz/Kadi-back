package fr.miage.kadi.catalogue.application.exception;

/** La liste n'existe pas, ou appartient à un autre compte : les deux cas ont la même réponse. */
public class ListeIntrouvableException extends RuntimeException {
    public ListeIntrouvableException() {
        super("Cette liste n'existe pas parmi vos listes.");
    }
}
