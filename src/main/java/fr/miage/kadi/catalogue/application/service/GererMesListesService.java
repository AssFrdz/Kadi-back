package fr.miage.kadi.catalogue.application.service;

import fr.miage.kadi.catalogue.application.exception.LigneListeIntrouvableException;
import fr.miage.kadi.catalogue.application.exception.ListeIntrouvableException;
import fr.miage.kadi.catalogue.application.exception.ListeNonModifiableException;
import fr.miage.kadi.catalogue.application.port.out.LigneListeVue;
import fr.miage.kadi.catalogue.application.port.out.ListePersonnelleRepository;
import fr.miage.kadi.catalogue.application.port.out.MesListesRepository;
import fr.miage.kadi.catalogue.application.port.out.MesListesRepository.ListeResume;
import fr.miage.kadi.catalogue.application.service.GererListeCoursesService.DemandeAjoutLigne;
import fr.miage.kadi.catalogue.application.service.GererListeCoursesService.ResultatAjoutLigne;
import fr.miage.kadi.catalogue.domain.model.IdentifiantCompte;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Plusieurs listes de courses par compte (F1 étendue par F4). La liste principale, « Ma liste », reste celle de
 * F1 : elle ne s'archive ni ne se supprime. Une liste archivée ne se modifie plus. Les règles d'ajout et de fusion
 * des lignes sont celles de F1 ({@link GererListeCoursesService}), appliquées à la liste choisie.
 * Sans Spring : branché dans {@code catalogue.config}.
 */
public class GererMesListesService {
    public static final int LONGUEUR_MAXIMALE_NOM = 80;

    private final MesListesRepository listes;
    private final ListePersonnelleRepository lignes;
    private final GererListeCoursesService liste;

    public GererMesListesService(MesListesRepository listes, ListePersonnelleRepository lignes,
            GererListeCoursesService liste) {
        this.listes = Objects.requireNonNull(listes);
        this.lignes = Objects.requireNonNull(lignes);
        this.liste = Objects.requireNonNull(liste);
    }

    public List<ListeDetaillee> lister(IdentifiantCompte proprietaire) {
        return listes.lister(proprietaire).stream()
                .map(resume -> new ListeDetaillee(resume, lignes.consulter(proprietaire, resume.id())))
                .toList();
    }

    public ListeDetaillee consulter(IdentifiantCompte proprietaire, long listeId) {
        ListeResume resume = trouver(proprietaire, listeId);
        return new ListeDetaillee(resume, lignes.consulter(proprietaire, listeId));
    }

    public ListeDetaillee creer(IdentifiantCompte proprietaire, String nom, Long ticketSourceId) {
        String valide = nom == null ? "" : nom.strip();
        if (valide.isEmpty() || valide.codePointCount(0, valide.length()) > LONGUEUR_MAXIMALE_NOM) {
            throw new IllegalArgumentException(
                    "Le nom de la liste fait entre 1 et " + LONGUEUR_MAXIMALE_NOM + " caractères.");
        }
        return new ListeDetaillee(listes.creer(proprietaire, valide, ticketSourceId), List.of());
    }

    public ListeDetaillee archiver(IdentifiantCompte proprietaire, long listeId, boolean archivee) {
        if (trouver(proprietaire, listeId).principale()) {
            throw new ListeNonModifiableException("« Ma liste » est ta liste principale : elle ne s'archive pas.");
        }
        listes.archiver(proprietaire, listeId, archivee);
        return consulter(proprietaire, listeId);
    }

    public void supprimer(IdentifiantCompte proprietaire, long listeId) {
        if (trouver(proprietaire, listeId).principale()) {
            throw new ListeNonModifiableException("« Ma liste » est ta liste principale : elle ne se supprime pas.");
        }
        listes.supprimer(proprietaire, listeId);
    }

    public ResultatAjoutLigne ajouter(IdentifiantCompte proprietaire, long listeId, DemandeAjoutLigne demande) {
        modifiable(proprietaire, listeId);
        return liste.ajouter(proprietaire, listeId, demande);
    }

    public void modifierQuantite(IdentifiantCompte proprietaire, long listeId, UUID ligneId, BigDecimal quantite) {
        modifiable(proprietaire, listeId);
        liste.modifierQuantite(proprietaire, listeId, ligneId, quantite);
    }

    public void supprimerLigne(IdentifiantCompte proprietaire, long listeId, UUID ligneId) {
        modifiable(proprietaire, listeId);
        liste.supprimer(proprietaire, listeId, ligneId);
    }

    public void cocher(IdentifiantCompte proprietaire, long listeId, UUID ligneId, boolean coche) {
        modifiable(proprietaire, listeId);
        if (!listes.cocher(proprietaire, listeId, Objects.requireNonNull(ligneId), coche)) {
            throw new LigneListeIntrouvableException();
        }
    }

    /** Coche une ligne de la liste principale (« Ma liste », gérée sur /api/v1/liste), créée au besoin. */
    public void cocherDansPrincipale(IdentifiantCompte proprietaire, UUID ligneId, boolean coche) {
        long principale = listes.lister(Objects.requireNonNull(proprietaire)).stream()
                .filter(ListeResume::principale).findFirst().orElseThrow(ListeIntrouvableException::new).id();
        cocher(proprietaire, principale, ligneId, coche);
    }

    private ListeResume trouver(IdentifiantCompte proprietaire, long listeId) {
        return listes.trouver(Objects.requireNonNull(proprietaire), listeId).orElseThrow(ListeIntrouvableException::new);
    }

    private void modifiable(IdentifiantCompte proprietaire, long listeId) {
        if (trouver(proprietaire, listeId).archivee()) {
            throw new ListeNonModifiableException("Cette liste est archivée : restaure-la pour la modifier.");
        }
    }

    public record ListeDetaillee(ListeResume liste, List<LigneListeVue> lignes) {
    }
}
