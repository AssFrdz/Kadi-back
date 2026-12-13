package fr.miage.kadi.catalogue.application.port.out;

import fr.miage.kadi.catalogue.domain.model.IdentifiantCompte;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Les listes d'un compte, sans leurs lignes : création, archivage, suppression et case « acheté ». */
public interface MesListesRepository {

    /** Toutes les listes du compte, la principale d'abord puis de la plus récente à la plus ancienne. */
    List<ListeResume> lister(IdentifiantCompte proprietaire);

    Optional<ListeResume> trouver(IdentifiantCompte proprietaire, long listeId);

    ListeResume creer(IdentifiantCompte proprietaire, String nom, Long ticketSourceId);

    void archiver(IdentifiantCompte proprietaire, long listeId, boolean archivee);

    void supprimer(IdentifiantCompte proprietaire, long listeId);

    /** @return faux si la ligne n'existe pas dans cette liste */
    boolean cocher(IdentifiantCompte proprietaire, long listeId, UUID ligneId, boolean coche);

    /** {@code ticketSourceId} : ticket dont la liste a été tirée, nul pour une liste créée à la main. */
    record ListeResume(long id, String nom, boolean principale, boolean archivee, Instant creeeLe,
            Long ticketSourceId) {
    }
}
