package fr.miage.kadi.ticket.adapter.in.web;

import fr.miage.kadi.ticket.application.exception.FormatNonPrisEnChargeException;
import fr.miage.kadi.ticket.application.exception.LigneNonConservableException;
import fr.miage.kadi.ticket.application.exception.MagasinIntrouvableException;
import fr.miage.kadi.ticket.application.exception.OcrIndisponibleException;
import fr.miage.kadi.ticket.application.exception.TicketIntrouvableException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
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

    @ExceptionHandler(OcrIndisponibleException.class)
    ProblemDetail ocrIndisponible(OcrIndisponibleException exception) {
        return probleme(HttpStatus.SERVICE_UNAVAILABLE, "Lecture des photos indisponible", exception.getMessage());
    }

    /** Photo plus lourde que spring.servlet.multipart.max-file-size. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ProblemDetail tropLourd(MaxUploadSizeExceededException exception) {
        return probleme(HttpStatus.CONTENT_TOO_LARGE, "Fichier trop lourd", "La photo dépasse 10 Mo : réduisez sa taille");
    }

    @ExceptionHandler({TicketIllisibleException.class, DonneeTicketInvalideException.class})
    ProblemDetail illisible(RuntimeException exception) {
        return probleme(HttpStatus.UNPROCESSABLE_CONTENT, "Ticket illisible", exception.getMessage());
    }

    @ExceptionHandler(MagasinIntrouvableException.class)
    ProblemDetail magasinIntrouvable(MagasinIntrouvableException exception) {
        return probleme(HttpStatus.UNPROCESSABLE_CONTENT, "Magasin introuvable", exception.getMessage());
    }

    @ExceptionHandler(TicketIntrouvableException.class)
    ProblemDetail ticketIntrouvable(TicketIntrouvableException exception) {
        return probleme(HttpStatus.NOT_FOUND, "Ticket introuvable", exception.getMessage());
    }

    @ExceptionHandler(LigneNonConservableException.class)
    ProblemDetail ligneNonConservable(LigneNonConservableException exception) {
        return probleme(HttpStatus.BAD_REQUEST, "Article non conservable", exception.getMessage());
    }

    private static ProblemDetail probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(statut, detail);
        probleme.setTitle(titre);
        return probleme;
    }
}
