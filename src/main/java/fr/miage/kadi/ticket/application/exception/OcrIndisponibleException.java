package fr.miage.kadi.ticket.application.exception;

/** Levée quand une photo est envoyée mais que l'OCR n'est pas installé ou a échoué : l'API répond 503. */
public class OcrIndisponibleException extends RuntimeException {

    public OcrIndisponibleException(String message) {
        super(message);
    }

    public OcrIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
