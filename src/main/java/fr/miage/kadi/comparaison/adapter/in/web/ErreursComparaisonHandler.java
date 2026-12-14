package fr.miage.kadi.comparaison.adapter.in.web;

import fr.miage.kadi.comparaison.domain.exception.DonneeInvalideException;
import fr.miage.kadi.comparaison.domain.exception.ProduitInconnuException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Traduit les exceptions de F3 en erreurs HTTP au format RFC 9457 (application/problem+json). */
@RestControllerAdvice(assignableTypes = OuAcheterController.class)
class ErreursComparaisonHandler {

    @ExceptionHandler(ProduitInconnuException.class)
    ProblemDetail introuvable(ProduitInconnuException exception) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        probleme.setTitle("Introuvable");
        return probleme;
    }

    @ExceptionHandler(DonneeInvalideException.class)
    ProblemDetail invalide(DonneeInvalideException exception) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        probleme.setTitle("Recherche invalide");
        return probleme;
    }
}
