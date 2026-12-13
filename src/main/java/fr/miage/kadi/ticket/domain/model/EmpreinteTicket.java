package fr.miage.kadi.ticket.domain.model;

import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.security.MessageDigest;

/** Empreinte d'un ticket, pour refuser un second import du même ticket par le même utilisateur. */
public record EmpreinteTicket(String valeur) {

    /**
     * SHA-256 (en hexadécimal) du magasin, de la date et l'heure d'achat, du total et du numéro de ticket.
     * {@code java.security.MessageDigest} et {@code java.util.HexFormat} sont du Java pur : le domaine peut s'en servir.
     */
        public static EmpreinteTicket de(
            long magasinId,
            LocalDateTime acheteLe,
            Montant total,
            String numero) {

        try {

            String donnees =
                    magasinId + "|"
                    + acheteLe + "|"
                    + total.valeur() + "|"
                    + (numero == null ? "" : numero);

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash =
                    digest.digest(
                            donnees.getBytes(StandardCharsets.UTF_8));

            String empreinte =
                    HexFormat.of().formatHex(hash);

            return new EmpreinteTicket(empreinte);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
