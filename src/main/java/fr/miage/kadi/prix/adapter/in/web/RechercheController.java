package fr.miage.kadi.prix.adapter.in.web;

import fr.miage.kadi.prix.application.port.in.RechercherPourLaSaisie;
import fr.miage.kadi.prix.application.port.in.RechercherPourLaSaisie.MagasinTrouve;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Recherche de magasins pour les écrans de F2.
 * Les produits se cherchent avec la recherche du catalogue (F1), sur GET /api/v1/produits.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Recherche de magasins", description = "Trouver un magasin par son nom ou son enseigne")
class RechercheController {

    private final RechercherPourLaSaisie rechercher;

    RechercheController(RechercherPourLaSaisie rechercher) {
        this.rechercher = rechercher;
    }

    @GetMapping("/magasins")
    @Operation(summary = "Magasins dont le nom ou l'enseigne contient tous les mots tapés (20 au plus)")
    List<MagasinTrouve> magasins(@RequestParam(defaultValue = "") String recherche) {
        return rechercher.magasins(recherche);
    }
}
