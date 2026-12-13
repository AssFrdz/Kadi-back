package fr.miage.kadi.ticket.adapter.in.web;

import fr.miage.kadi.ticket.application.exception.FormatNonPrisEnChargeException;
import fr.miage.kadi.ticket.application.exception.MagasinIntrouvableException;
import fr.miage.kadi.ticket.domain.exception.DonneeTicketInvalideException;
import fr.miage.kadi.ticket.domain.exception.TicketDejaImporteException;
import fr.miage.kadi.ticket.domain.exception.TicketIllisibleException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Traduit les erreurs de l'import en problem+json (RFC 9457), pour les contrôleurs du module ticket. */
@RestControllerAdvice(assignableTypes = TicketController.class)
class ErreursTicketHandler {

    @ExceptionHandler(TicketDejaImporteException.class)
    ProblemDetail dejaImporte(TicketDejaImporteException exception) {
        return probleme(HttpStatus.CONFLICT, "Ticket déjà importé", exception.getMessage());
    }

    /** Deux imports simultanés du même ticket : la contrainte UNIQUE (compte_id, empreinte) refuse le second. */
    @ExceptionHandler(DuplicateKeyException.class)
    ProblemDetail importSimultane(DuplicateKeyException exception) {
        return probleme(HttpStatus.CONFLICT, "Ticket déjà importé", "Ce ticket a déjà été importé");
    }

    @ExceptionHandler(FormatNonPrisEnChargeException.class)
    ProblemDetail formatNonPrisEnCharge(FormatNonPrisEnChargeException exception) {
        return probleme(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Format non pris en charge", exception.getMessage());
    }

    @ExceptionHandler({TicketIllisibleException.class, DonneeTicketInvalideException.class})
    ProblemDetail illisible(RuntimeException exception) {
        return probleme(HttpStatus.UNPROCESSABLE_CONTENT, "Ticket illisible", exception.getMessage());
    }

    @ExceptionHandler(MagasinIntrouvableException.class)
    ProblemDetail magasinIntrouvable(MagasinIntrouvableException exception) {
        return probleme(HttpStatus.UNPROCESSABLE_CONTENT, "Magasin non reconnu", exception.getMessage());
    }

    private static ProblemDetail probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(statut, detail);
        probleme.setTitle(titre);
        return probleme;
    }
}
