package fr.miage.kadi.ticket.adapter.in.web;

import fr.miage.kadi.catalogue.adapter.in.web.UtilisateurCourant;
import fr.miage.kadi.catalogue.domain.model.IdentifiantCompte;
import fr.miage.kadi.ticket.application.port.in.DemandeImport;
import fr.miage.kadi.ticket.application.port.in.ImporterTicket;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** F4 exposée en REST : importer un ticket de caisse, en photo ou en texte. */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Import de tickets", description = "F4 : lire un ticket, corriger un prix mal lu par le total, rapprocher les articles du catalogue")
class TicketController {

    private final ImporterTicket importer;

    TicketController(ImporterTicket importer) {
        this.importer = importer;
    }

    @PostMapping(value = "/tickets", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Importer un ticket de caisse",
            description = "Le fichier est une photo du ticket (PNG ou JPEG, lue par Tesseract), ou son texte "
                    + "(text/plain, une ligne du ticket par ligne). Les relevés de prix et les propositions de produits ne sont créés que si "
                    + "l'utilisateur a coché la case correspondante.")
    @ApiResponse(responseCode = "201", description = "Ticket importé, avec les lignes lues et leur rapprochement ; magasin null s'il n'est pas dans la base (prix non partagés)")
    @ApiResponse(responseCode = "400", description = "Fichier absent, ou profil absent ou inconnu dans X-Utilisateur-Id")
    @ApiResponse(responseCode = "409", description = "Ce ticket a déjà été importé par cet utilisateur")
    @ApiResponse(responseCode = "415", description = "Format de fichier non pris en charge (ni PNG, ni JPEG, ni texte)")
    @ApiResponse(responseCode = "413", description = "Photo de plus de 10 Mo")
    @ApiResponse(responseCode = "422", description = "Ticket illisible, ou magasinId choisi inexistant")
    @ApiResponse(responseCode = "503", description = "Lecture des photos non installée sur le serveur (modèle Tesseract absent)")
    ResponseEntity<TicketImporteReponse> importer(
            // l'en-tête X-Utilisateur-Id est déjà documenté par UtilisateurCourantConfiguration
            @Parameter(hidden = true) @UtilisateurCourant IdentifiantCompte compte,
            @RequestPart("fichier") MultipartFile fichier,
            @Parameter(description = "Magasin choisi ; sans lui, il est reconnu dans l'en-tête, et le ticket est importé sans magasin s'il n'est pas dans la base")
            @RequestParam(required = false) Long magasinId,
            @Parameter(description = "J'accepte que les données de mon ticket soient réutilisées pour les prix fiables")
            @RequestParam(defaultValue = "false") boolean reutiliserPrix,
            @Parameter(description = "J'accepte que les données de mon ticket soient réutilisées dans le catalogue")
            @RequestParam(defaultValue = "false") boolean reutiliserCatalogue) throws IOException {
        DemandeImport demande = new DemandeImport(
                compte.valeur(), fichier.getBytes(), fichier.getContentType(), Optional.ofNullable(magasinId),
                reutiliserPrix, reutiliserCatalogue);
        return ResponseEntity.status(HttpStatus.CREATED).body(TicketImporteReponse.de(importer.importer(demande)));
    }
}
