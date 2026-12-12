package fr.miage.kadi.ticket.application.port.in;

/**
 * Ce que l'utilisateur envoie : la photo et les deux cases cochées au moment de l'import.
 *
 * @param reutiliserPrix      « J'accepte que les données de mon ticket soient réutilisées pour les prix fiables »
 * @param reutiliserCatalogue « J'accepte que les données de mon ticket soient réutilisées dans le catalogue »
 */
public record DemandeImport(
        long compteId, byte[] image, String typeMime, boolean reutiliserPrix, boolean reutiliserCatalogue) {
}
