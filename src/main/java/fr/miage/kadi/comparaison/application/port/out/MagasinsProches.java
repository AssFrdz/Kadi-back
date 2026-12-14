package fr.miage.kadi.comparaison.application.port.out;

import fr.miage.kadi.comparaison.domain.model.Position;
import java.util.List;

/** Les magasins situés autour de l'utilisateur. */
public interface MagasinsProches {

    boolean produitExiste(long produitId);

    /**
     * Les magasins qui ont une position, dans un carré de côté 2 × rayon autour du centre (le service affine en cercle),
     * et dont un prix est connu pour ce produit, dans le magasin ou dans son enseigne.
     */
    List<MagasinSitue> autourDe(long produitId, Position centre, double rayonKm);

    record MagasinSitue(long id, String nom, Position position) {
    }
}
