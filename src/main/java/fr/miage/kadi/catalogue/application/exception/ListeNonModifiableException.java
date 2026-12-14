package fr.miage.kadi.catalogue.application.exception;

/** Liste principale qu'on voudrait archiver ou supprimer, ou liste archivée qu'on voudrait modifier. */
public class ListeNonModifiableException extends RuntimeException {
    public ListeNonModifiableException(String message) {
        super(message);
    }
}
