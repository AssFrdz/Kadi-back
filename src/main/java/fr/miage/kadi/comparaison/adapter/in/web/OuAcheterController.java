package fr.miage.kadi.comparaison.adapter.in.web;

import fr.miage.kadi.comparaison.adapter.in.web.OuAcheterDto.OuAcheterReponse;
import fr.miage.kadi.comparaison.application.port.in.DemandeOuAcheter;
import fr.miage.kadi.comparaison.application.port.in.TrouverOuAcheter;
import fr.miage.kadi.comparaison.domain.exception.DonneeInvalideException;
import fr.miage.kadi.comparaison.domain.model.Deplacement;
import fr.miage.kadi.comparaison.domain.model.Position;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** F3 exposée en REST : où acheter un produit autour d'une position. */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Où acheter", description = "F3 : les magasins qui valent le coup pour un produit, selon le prix, la distance et la confiance")
class OuAcheterController {

    enum ModeDeDeplacement { PIED, VOITURE }

    private final TrouverOuAcheter ouAcheter;

    OuAcheterController(TrouverOuAcheter ouAcheter) {
        this.ouAcheter = ouAcheter;
    }

    @GetMapping("/produits/{produitId}/ou-acheter")
    @Operation(summary = "Où acheter ce produit",
            description = "Garde les magasins qu'aucun autre ne bat à la fois sur le prix, la distance et la confiance du prix ; "
                    + "chaque magasin écarté vient avec celui qui le bat. Pour chaque magasin gardé : économie et détour "
                    + "aller-retour face au plus proche, et gain net si le déplacement est donné.")
    @ApiResponse(responseCode = "200", description = "Magasins gardés (du plus proche au plus loin) et magasins écartés ; listes vides si aucun magasin")
    @ApiResponse(responseCode = "400", description = "Position, rayon, déplacement ou consommation invalides",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Produit inconnu",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    OuAcheterReponse ouAcheter(
            @PathVariable long produitId,
            @RequestParam double latitude,
            @RequestParam double longitude,
            @Parameter(description = "Rayon de recherche, entre 0 et 20 km ; seuls les 30 magasins les plus proches sont comparés") @RequestParam(defaultValue = "5") double rayonKm,
            @Parameter(description = "Facultatif : sans lui, pas de gain net") @RequestParam(required = false) ModeDeDeplacement deplacement,
            @Parameter(description = "En voiture : consommation lue sur le tableau de bord") @RequestParam(required = false) Double litresAux100Km,
            @Parameter(description = "En voiture : 2 € par défaut") @RequestParam(required = false) Double prixDuLitre) {
        DemandeOuAcheter demande = new DemandeOuAcheter(produitId, new Position(latitude, longitude), rayonKm,
                deplacement(deplacement, litresAux100Km, prixDuLitre));
        return OuAcheterReponse.de(ouAcheter.trouver(demande));
    }

    private static Deplacement deplacement(ModeDeDeplacement mode, Double litresAux100Km, Double prixDuLitre) {
        if (mode == null) {
            return null;
        }
        if (mode == ModeDeDeplacement.PIED) {
            return Deplacement.aPied();
        }
        if (litresAux100Km == null) {
            throw new DonneeInvalideException("En voiture, indiquer la consommation (litresAux100Km)");
        }
        return Deplacement.enVoiture(litresAux100Km, prixDuLitre);
    }
}
