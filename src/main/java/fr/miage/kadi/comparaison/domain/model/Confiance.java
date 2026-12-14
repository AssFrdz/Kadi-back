package fr.miage.kadi.comparaison.domain.model;

/**
 * La confiance du prix d'un magasin, calculée par F2 · Prix fiable, du moins sûr au plus sûr.
 * F3 a sa propre énumération : un module ne dépend pas du domaine d'un autre (ArchUnit).
 */
public enum Confiance {
    FAIBLE,
    MOYENNE,
    ELEVEE;

    public boolean auMoinsAussiSureQue(Confiance autre) {
        return compareTo(autre) >= 0;
    }
}
