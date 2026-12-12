package fr.miage.kadi.ticket.domain.model;

import java.time.LocalDateTime;
import java.util.Optional;

/** Empreinte d'un ticket, pour refuser un second import du même ticket par le même utilisateur. */
public record EmpreinteTicket(String valeur) {

    /**
     * SHA-256 (en hexadécimal) du magasin, de la date et l'heure d'achat, du total et du numéro de ticket.
     * {@code java.security.MessageDigest} et {@code java.util.HexFormat} sont du Java pur : le domaine peut s'en servir.
     */
    public static EmpreinteTicket de(long magasinId, LocalDateTime acheteLe, Montant total, Optional<String> numeroTicket) {
        // TODO(Assia)
        throw new UnsupportedOperationException("À implémenter");
    }
}
