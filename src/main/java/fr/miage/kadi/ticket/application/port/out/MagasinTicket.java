package fr.miage.kadi.ticket.application.port.out;

/** Magasin reconnu à partir de l'en-tête du ticket. */
public record MagasinTicket(long magasinId, long enseigneId, String nom) {
}
