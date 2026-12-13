package fr.miage.kadi.ticket.application.exception;

/** Levée quand le fichier envoyé n'est pas d'un type que le lecteur sait lire : l'API répond 415. */
public class FormatNonPrisEnChargeException extends RuntimeException {

    public FormatNonPrisEnChargeException(String message) {
        super(message);
    }
}
