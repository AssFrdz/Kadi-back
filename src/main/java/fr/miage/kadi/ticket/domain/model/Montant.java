package fr.miage.kadi.ticket.domain.model;

import fr.miage.kadi.ticket.domain.exception.DonneeTicketInvalideException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Une somme en euros, au centime près, positive ou nulle. Jamais de double pour de l'argent.
 * Le module prix a son propre Montant : les domaines des modules ne dépendent pas les uns des autres.
 */
public record Montant(BigDecimal valeur) implements Comparable<Montant> {

    public static final Montant ZERO = new Montant(BigDecimal.ZERO);

    public Montant {
        if (valeur == null) {
            throw new DonneeTicketInvalideException("Le montant est obligatoire");
        }
        if (valeur.signum() < 0) {
            throw new DonneeTicketInvalideException("Un montant ne peut pas être négatif : " + valeur);
        }
        if (valeur.stripTrailingZeros().scale() > 2) {
            throw new DonneeTicketInvalideException("Un montant a au plus 2 décimales : " + valeur);
        }
        valeur = valeur.setScale(2, RoundingMode.UNNECESSARY);
    }

    public static Montant de(String valeur) {
        return new Montant(new BigDecimal(valeur));
    }

    public Montant plus(Montant autre) {
        return new Montant(valeur.add(autre.valeur));
    }

    @Override
    public int compareTo(Montant autre) {
        return valeur.compareTo(autre.valeur);
    }
}
