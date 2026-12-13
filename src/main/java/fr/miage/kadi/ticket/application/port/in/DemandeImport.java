package fr.miage.kadi.ticket.application.port.in;

import java.util.Optional;

/**
 * Ce que l'utilisateur envoie : le ticket (photo, ou texte tant que l'OCR n'est pas branché) et les deux
 * cases cochées au moment de l'import.
 *
 * @param fichier             contenu du fichier envoyé
 * @param typeMime            type du fichier (text/plain pour un texte de ticket)
 * @param magasinId           magasin choisi par l'utilisateur ; vide pour le reconnaître à partir de l'en-tête
 * @param reutiliserPrix      « J'accepte que les données de mon ticket soient réutilisées pour les prix fiables »
 * @param reutiliserCatalogue « J'accepte que les données de mon ticket soient réutilisées dans le catalogue »
 */
public record DemandeImport(
        long compteId,
        byte[] fichier,
        String typeMime,
        Optional<Long> magasinId,
        boolean reutiliserPrix,
        boolean reutiliserCatalogue) {

    public DemandeImport {
        magasinId = magasinId == null ? Optional.empty() : magasinId;
    }
}
