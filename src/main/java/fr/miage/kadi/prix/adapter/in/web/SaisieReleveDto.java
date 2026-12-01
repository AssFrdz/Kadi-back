package fr.miage.kadi.prix.adapter.in.web;

import fr.miage.kadi.prix.domain.model.TypeDePreuve;
import fr.miage.kadi.prix.domain.model.UniteDePrix;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Le corps de POST /api/v1/releves, tel que le front l'envoie.
 * Pas de contributeur ici : c'est l'utilisateur courant (en-tête X-Utilisateur-Id), pour qu'une personne
 * ne puisse pas se faire passer pour plusieurs témoins en changeant ce champ.
 * Les champs facultatifs prennent une valeur par défaut : pièce, saisie sans preuve, pas de promotion, date de l'enregistrement.
 */
record SaisieReleveDto(
        @NotNull @Positive Long produitId,
        @NotNull @Positive Long magasinId,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal prix,
        UniteDePrix unite,
        TypeDePreuve preuve,
        Boolean enPromotion,
        Instant releveLe,
        Boolean confirmerMalgreAlerte) {
}
