package fr.miage.kadi.catalogue.adapter.in.web;

import fr.miage.kadi.catalogue.adapter.in.web.ListeCoursesController.AjoutLigneRequest;
import fr.miage.kadi.catalogue.adapter.in.web.ListeCoursesController.LigneResponse;
import fr.miage.kadi.catalogue.application.port.out.MesListesRepository.ListeResume;
import fr.miage.kadi.catalogue.application.service.GererListeCoursesService.ResultatAjoutLigne;
import fr.miage.kadi.catalogue.application.service.GererMesListesService;
import fr.miage.kadi.catalogue.application.service.GererMesListesService.ListeDetaillee;
import fr.miage.kadi.catalogue.domain.model.IdentifiantCompte;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Plusieurs listes de courses par utilisateur simulé (F1 étendue par F4). La liste principale, « Ma liste », est
 * aussi celle de {@code /api/v1/liste} ; elle ne s'archive ni ne se supprime. Une liste d'un autre utilisateur
 * répond 404, comme une liste inexistante ; une liste archivée ne se modifie plus (409).
 */
@RestController
@RequestMapping("/api/v1/listes")
@Tag(name = "Mes listes", description = "F1 et F4 : plusieurs listes de courses, dont celles tirées d'un ticket")
class MesListesController {

    private final GererMesListesService listes;

    MesListesController(GererMesListesService listes) {
        this.listes = listes;
    }

    @GetMapping
    @Operation(summary = "Mes listes", description = "La principale d'abord, puis de la plus récente à la plus ancienne, avec leurs lignes.")
    List<ListeReponse> lister(@UtilisateurCourant IdentifiantCompte proprietaire) {
        return listes.lister(proprietaire).stream().map(ListeReponse::depuis).toList();
    }

    @PostMapping
    @Operation(summary = "Créer une liste", description = "Liste vide ; ticketSourceId facultatif, si elle est tirée d'un de mes tickets.")
    @ApiResponse(responseCode = "201", description = "Liste créée")
    @ApiResponse(responseCode = "400", description = "Nom vide ou de plus de 80 caractères")
    ResponseEntity<ListeReponse> creer(@UtilisateurCourant IdentifiantCompte proprietaire,
            @RequestBody NouvelleListeRequest requete) {
        ListeReponse creee = ListeReponse.depuis(listes.creer(proprietaire, requete.nom(), requete.ticketSourceId()));
        return ResponseEntity.created(URI.create("/api/v1/listes/" + creee.id())).body(creee);
    }

    @GetMapping("/{listeId}")
    @Operation(summary = "Une de mes listes")
    ListeReponse consulter(@UtilisateurCourant IdentifiantCompte proprietaire, @PathVariable long listeId) {
        return ListeReponse.depuis(listes.consulter(proprietaire, listeId));
    }

    @PatchMapping("/{listeId}")
    @Operation(summary = "Archiver ou restaurer une liste", description = "409 pour la liste principale.")
    ListeReponse archiver(@UtilisateurCourant IdentifiantCompte proprietaire, @PathVariable long listeId,
            @RequestBody ArchivageRequest requete) {
        if (requete.archivee() == null) {
            throw new IllegalArgumentException("Indiquez archivee : true ou false.");
        }
        return ListeReponse.depuis(listes.archiver(proprietaire, listeId, requete.archivee()));
    }

    @DeleteMapping("/{listeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une liste", description = "Définitif ; 409 pour la liste principale.")
    void supprimer(@UtilisateurCourant IdentifiantCompte proprietaire, @PathVariable long listeId) {
        listes.supprimer(proprietaire, listeId);
    }

    @PostMapping("/{listeId}/lignes")
    @Operation(summary = "Ajouter une ligne à une liste",
            description = "Même demande et mêmes règles de fusion que POST /api/v1/liste/lignes (F1).")
    ResponseEntity<AjoutReponse> ajouter(@UtilisateurCourant IdentifiantCompte proprietaire,
            @PathVariable long listeId, @RequestBody AjoutLigneRequest requete) {
        ResultatAjoutLigne resultat = listes.ajouter(proprietaire, listeId, ListeCoursesController.demande(requete));
        HttpStatus statut = resultat.statut() == ResultatAjoutLigne.Statut.AJOUTEE ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(statut).body(new AjoutReponse(resultat.statut().name(), resultat.ligneId(),
                resultat.lignesCandidates(), ListeReponse.depuis(listes.consulter(proprietaire, listeId))));
    }

    @PatchMapping("/{listeId}/lignes/{ligneId}")
    @Operation(summary = "Cocher une ligne ou changer sa quantité", description = "coche et quantite sont facultatifs.")
    ListeReponse modifierLigne(@UtilisateurCourant IdentifiantCompte proprietaire, @PathVariable long listeId,
            @PathVariable UUID ligneId, @RequestBody ModifierLigneRequest requete) {
        if (requete.coche() == null && requete.quantite() == null) {
            throw new IllegalArgumentException("Indiquez coche ou quantite.");
        }
        if (requete.quantite() != null) {
            listes.modifierQuantite(proprietaire, listeId, ligneId, ListeCoursesController.quantite(requete.quantite()));
        }
        if (requete.coche() != null) {
            listes.cocher(proprietaire, listeId, ligneId, requete.coche());
        }
        return ListeReponse.depuis(listes.consulter(proprietaire, listeId));
    }

    @DeleteMapping("/{listeId}/lignes/{ligneId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Retirer une ligne d'une liste")
    void supprimerLigne(@UtilisateurCourant IdentifiantCompte proprietaire, @PathVariable long listeId,
            @PathVariable UUID ligneId) {
        listes.supprimerLigne(proprietaire, listeId, ligneId);
    }

    record NouvelleListeRequest(String nom, Long ticketSourceId) {
    }

    record ArchivageRequest(Boolean archivee) {
    }

    record ModifierLigneRequest(Boolean coche, BigDecimal quantite) {
    }

    record AjoutReponse(String statut, UUID ligneId, List<UUID> lignesCandidates, ListeReponse liste) {
    }

    record ListeReponse(long id, String nom, boolean principale, boolean archivee, Instant dateCreation,
            Long ticketSourceId, List<LigneResponse> lignes) {
        static ListeReponse depuis(ListeDetaillee detail) {
            ListeResume liste = detail.liste();
            return new ListeReponse(liste.id(), liste.nom(), liste.principale(), liste.archivee(), liste.creeeLe(),
                    liste.ticketSourceId(), detail.lignes().stream().map(LigneResponse::depuis).toList());
        }
    }
}
