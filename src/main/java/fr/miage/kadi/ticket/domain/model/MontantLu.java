package fr.miage.kadi.ticket.domain.model;

import fr.miage.kadi.ticket.domain.exception.DonneeTicketInvalideException;
import java.util.Optional;

/**
 * Un montant tel que l'OCR l'a lu, avec le texte d'origine.
 *
 * <p>Le texte brut est gardé pour que la correction par le total puisse essayer les confusions OCR
 * sur les caractères eux-mêmes (« 1,8S » → « 1,85 », « O,99 » → « 0,99 »). Une fois converti en
 * nombre, cette information serait perdue.
 *
 * @param brut    texte lu, par exemple « 185 », « 1,8S » ou « 2,10 »
 * @param montant valeur obtenue en lisant ce texte comme un nombre, vide s'il n'est pas lisible tel quel
 */
public record MontantLu(String brut, Optional<Montant> montant) {

    public MontantLu {
        if (brut == null || brut.isBlank()) {
            throw new DonneeTicketInvalideException("Le texte lu du montant est obligatoire");
        }
        if (montant == null) {
            throw new DonneeTicketInvalideException("Le montant est vide ou présent, jamais null");
        }
    }

    /** Montant lu correctement, dont le texte brut est déjà propre (utile pour les tests). */
    public static MontantLu lisible(String brut, Montant montant) {
        return new MontantLu(brut, Optional.of(montant));
    }

    /** Texte que l'OCR n'a pas pu lire comme un nombre, à corriger. */
    public static MontantLu illisible(String brut) {
        return new MontantLu(brut, Optional.empty());
    }

    public boolean estLisible() {
        return montant.isPresent();
    }
}
