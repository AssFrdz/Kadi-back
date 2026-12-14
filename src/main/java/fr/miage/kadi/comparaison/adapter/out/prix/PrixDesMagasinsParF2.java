package fr.miage.kadi.comparaison.adapter.out.prix;

import fr.miage.kadi.comparaison.application.port.out.PrixDesMagasins;
import fr.miage.kadi.comparaison.domain.model.Confiance;
import fr.miage.kadi.prix.application.port.in.ConsulterPrixDeReference;
import fr.miage.kadi.prix.domain.model.NiveauDeConfiance;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Demande à F2 · Prix fiable le prix d'un produit dans un magasin, et traduit sa confiance dans celle de F3. */
@Component
class PrixDesMagasinsParF2 implements PrixDesMagasins {

    private final ConsulterPrixDeReference prixFiable;

    PrixDesMagasinsParF2(ConsulterPrixDeReference prixFiable) {
        this.prixFiable = prixFiable;
    }

    @Override
    public Optional<PrixConnu> prix(long produitId, long magasinId) {
        return prixFiable.consulter(produitId, magasinId).map(reference -> new PrixConnu(
                reference.prix().valeur(), reference.unite().name(), confiance(reference.confiance().niveau())));
    }

    /** Sans cas « default » : si F2 ajoute un niveau, ce code ne compile plus tant que F3 ne le traite pas. */
    static Confiance confiance(NiveauDeConfiance niveau) {
        return switch (niveau) {
            case FAIBLE -> Confiance.FAIBLE;
            case MOYENNE -> Confiance.MOYENNE;
            case ELEVEE -> Confiance.ELEVEE;
        };
    }
}
