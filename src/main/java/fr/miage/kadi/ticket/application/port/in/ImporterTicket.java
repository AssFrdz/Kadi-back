package fr.miage.kadi.ticket.application.port.in;

/** Importer un ticket de caisse. */
public interface ImporterTicket {

    /**
     * @throws fr.miage.kadi.ticket.domain.exception.TicketIllisibleException si rien n'a pu être lu (422)
     * @throws fr.miage.kadi.ticket.domain.exception.TicketDejaImporteException si le ticket est déjà importé (409)
     */
    ResultatImport importer(DemandeImport demande);
}
