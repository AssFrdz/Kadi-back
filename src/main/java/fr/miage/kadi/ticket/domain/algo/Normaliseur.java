package fr.miage.kadi.ticket.domain.algo;

import fr.miage.kadi.ticket.domain.model.LibelleAnalyse;
import fr.miage.kadi.ticket.domain.model.Format;
import fr.miage.kadi.ticket.domain.model.UniteFormat;
import java.util.Map;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.math.BigDecimal;



/**
 * Normalisation des libellés (étape 3 de la fiche F4) : minuscules, sans accents, sans ponctuation
 * ni caractères spéciaux, puis extraction de la marque et du format.
 */

public final class Normaliseur {

    private static final Pattern DIACRITIQUES =
            Pattern.compile("\\p{M}+");

    private static final Pattern PONCTUATION =
            Pattern.compile("[^a-z0-9 ]");


    private static final Pattern FORMAT_MASSE_VOLUME =
            Pattern.compile(
                    "(\\d+(?:[.,]\\d+)?)\\s*(kg|g|ml|cl|l)\\b",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern FORMAT_PIECES =
            Pattern.compile(
                    "\\bx(\\d+)\\b",
                    Pattern.CASE_INSENSITIVE);

    private Optional<Format> extraireFormat(String libelleBrut) {

        Matcher pieces = FORMAT_PIECES.matcher(libelleBrut);

        if (pieces.find()) {

            BigDecimal valeur =
                    new BigDecimal(pieces.group(1));

            return Optional.of(
                    new Format(
                            valeur,
                            UniteFormat.PIECE
                    )
            );
        }

        Matcher mesure = FORMAT_MASSE_VOLUME.matcher(libelleBrut);

        if (!mesure.find()) {
            return Optional.empty();
        }

        String valeurTexte =
                mesure.group(1)
                        .replace(',', '.');

        String uniteTexte =
                mesure.group(2)
                        .toUpperCase();

        BigDecimal valeur =
                new BigDecimal(valeurTexte);

        UniteFormat unite;

        switch (uniteTexte) {

            case "KG" -> unite = UniteFormat.KILOGRAMME;
            case "G" -> unite = UniteFormat.GRAMME;
            case "ML" -> unite = UniteFormat.MILLILITRE;
            case "CL" -> unite = UniteFormat.CENTILITRE;

            case "L" -> {
                unite = UniteFormat.LITRE;

                /*
                * Règle métier F4 :
                * "15L" lu en caisse correspond généralement à 1,5 L.
                * On ne l'applique qu'aux liquides sans virgule.
                */

                if (!valeurTexte.contains(".")
                        && valeur.scale() == 0
                        && valeur.compareTo(BigDecimal.TEN) >= 0
                        && valeur.compareTo(new BigDecimal("99")) <= 0) {

                    valeur = valeur.movePointLeft(1);
                }
            }

            default -> {
                return Optional.empty();
            }
        }

        return Optional.of(
                new Format(
                        valeur,
                        unite
                )
        );
    }    


    public String normaliser(String texte) {

        if (texte == null || texte.isBlank()) {
            return "";
        }

        String resultat = texte.toLowerCase();

        resultat = Normalizer.normalize(
                resultat,
                Normalizer.Form.NFD
        );

        resultat = DIACRITIQUES
                .matcher(resultat)
                .replaceAll("");

        resultat = resultat
                .replace('-', ' ')
                .replace('/', ' ');

        resultat = PONCTUATION
                .matcher(resultat)
                .replaceAll(" ");

        resultat = resultat
                .replaceAll("\\s+", " ")
                .trim();

        return resultat;
    }

    /**
     * @param libelleBrut     libellé de caisse
     * @param marquesConnues  abréviation de caisse ou marque, normalisée → marque officielle du catalogue, normalisée
     *                        (« coca » → « coca cola », « bn » → « bn »)
     */
    public LibelleAnalyse analyser(
            String libelleBrut,
            Map<String, String> marquesConnues
    ) {

        Optional<Format> format = extraireFormat(libelleBrut);

        String normalise = normaliser(libelleBrut);

        // clé : abréviation lue sur le ticket, à retirer du nom ; valeur : marque officielle, à garder
        Optional<Map.Entry<String, String>> marqueReconnue =
                extraireMarque(normalise, marquesConnues);

        Optional<String> marque = marqueReconnue.map(Map.Entry::getValue);

        String nom = normalise;

        if (marqueReconnue.isPresent()) {
            nom = nom.replace(marqueReconnue.get().getKey(), "")
                    .replaceAll("\\s+", " ")
                    .trim();
        }


        nom = supprimerFormat(nom);

        return new LibelleAnalyse(normalise, nom, marque, format);
    }

    private Optional<Map.Entry<String, String>> extraireMarque(
            String libelle,
            Map<String, String> marquesConnues
    ) {

        return marquesConnues.entrySet().stream()
                .filter(entree -> libelle.contains(entree.getKey()))
                .max(Comparator.comparingInt(entree -> entree.getKey().length()));
    }

    private String supprimerFormat(String texte) {

        // du plus spécifique au plus générique : « 6x33cl » doit partir en entier avant que « 33cl » ne parte seul
        return texte
                .replaceAll("\\b\\d+x\\d+(?:\\s+\\d+)?\\s*(cl|ml|l|g|kg)\\b", "")
                .replaceAll("\\bx\\d+\\b", "")
                .replaceAll("\\b\\d+(?:\\s+\\d+)?\\s*(g|kg|ml|cl|l)\\b", "")
                .replaceAll("\\s+", " ")
                .trim();
    }
}