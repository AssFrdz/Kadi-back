package fr.miage.kadi.ticket.domain.algo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import fr.miage.kadi.ticket.domain.exception.TicketIllisibleException;
import fr.miage.kadi.ticket.domain.model.ArticleTicket;
import fr.miage.kadi.ticket.domain.model.Montant;
import fr.miage.kadi.ticket.domain.model.MontantLu;
import fr.miage.kadi.ticket.domain.model.TicketLu;
import fr.miage.kadi.ticket.domain.model.Zone;

/**
 * Étape 1 de la fiche F4 : lecture des lignes par machine à états.
 */
public final class LecteurDeTicket {

    /**
     * « libellé … prix » : le dernier mot doit ressembler à un prix, même mal lu par l'OCR
     * (chiffres, ou O/S/l/I confondus avec 0/5/1, au moins un vrai chiffre, 2 décimales au plus).
     * Ainsi « 12 RUE DES LILAS » ou « 21/11/2026 09:05 » ne sont pas pris pour des articles.
     */
    private static final Pattern ARTICLE =
            Pattern.compile("^(.+?)\\s+(?=\\S*\\d)([\\dOSlI]+(?:[,.][\\dOSlI]{2})?)$");

    private static final Pattern QUANTITE =
            Pattern.compile(
                    "^(\\d+)\\s*x\\s*(\\d+[,.]\\d{2})$",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern REMISE =
            Pattern.compile(
                    "^REMISE.*-(\\d+[,.]\\d{2})$",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern TOTAL =
            Pattern.compile(
                    "^TOTAL.*?(\\d+[,.]\\d{2})$",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern DATE_HEURE =
            Pattern.compile(
                    "(\\d{2}/\\d{2}/\\d{4})\\s+(\\d{2}:\\d{2})");

    /**
     * « TICKET N° 0042-1187 », « TICKET 0042 », « N° 0042-1187 » : le numéro commence par un chiffre, pour ne pas
     * prendre le « N » de « N° ».
     */
    private static final Pattern NUMERO_TICKET =
            Pattern.compile(
                    "\\b(?:TICKET\\s*(?:N°|NO\\b\\.?)?|N°|NO\\b\\.?)\\s*:?\\s*(\\d[0-9A-Z\\-]*)",
                    Pattern.CASE_INSENSITIVE);

    /**
     * Lignes d'en-tête ou de pied qui finissent par des chiffres sans être des articles : téléphone, fax,
     * SIRET, TVA, ou tout numéro de téléphone « 01 23 45 67 89 ».
     */
    private static final Pattern COORDONNEES =
            Pattern.compile(
                    "^(?:T[EÉ]L|FAX|SIRE[TN]|TVA|N°\\s*TVA|NAF|APE)\\b.*|.*\\b0\\d(?:[\\s.]?\\d{2}){4}\\b.*",
                    Pattern.CASE_INSENSITIVE);

    public TicketLu lire(List<String> lignes) {

        Zone zoneCourante = Zone.EN_TETE;

        TicketBuilder constructeur = new TicketBuilder();

        for (String ligne : lignes) {

            String texte = ligne.strip();

            switch (zoneCourante) {

                case EN_TETE -> {

                    if (estLigneArticle(texte)) {

                        constructeur.ajouterArticle(
                                lireArticle(constructeur, texte)
                        );

                        zoneCourante = Zone.ARTICLES;

                    } else {

                        analyserEntete(
                                constructeur,
                                texte
                        );
                    }
                }

                case ARTICLES -> {

                    if (estTotal(texte)) {

                        constructeur.totalImprime(
                                extraireTotal(texte)
                        );

                        zoneCourante = Zone.TOTAL;

                    } else if (estQuantite(texte)) {

                        constructeur.dernierArticle()
                                .ifPresentOrElse(
                                        article -> constructeur.remplacerDernierArticle(
                                                appliquerQuantite(article, texte)
                                        ),
                                        () -> constructeur.ajouterLigneNonReconnu(texte)
                                );

                    } else if (estRemise(texte)) {

                        constructeur.dernierArticle()
                                .ifPresentOrElse(
                                        article -> constructeur.remplacerDernierArticle(
                                                appliquerRemise(article, texte)
                                        ),
                                        () -> constructeur.ajouterLigneNonReconnu(texte)
                                );

                    } else if (estLigneArticle(texte)) {

                        constructeur.ajouterArticle(
                                lireArticle(constructeur, texte)
                        );

                    } else {

                        constructeur.ajouterLigneNonReconnu(texte);
                    }
                }

                case TOTAL -> {

                    analyserPied(
                            constructeur,
                            texte
                    );

                    zoneCourante = Zone.PIED;
                }

                case PIED -> analyserPied(
                        constructeur,
                        texte
                );
            }
        }

        TicketLu ticket = constructeur.build();

        if (ticket.articles().isEmpty()
                && ticket.totalImprime().isEmpty()) {

            throw new TicketIllisibleException(
                    "Aucun article ni total détecté");
        }

        return ticket;
    }

    private boolean estLigneArticle(String ligne) {
        return ARTICLE.matcher(ligne).matches()
                && !COORDONNEES.matcher(ligne).matches();
    }

    private boolean estQuantite(String ligne) {
        return QUANTITE.matcher(ligne).matches();
    }

    private boolean estRemise(String ligne) {
        return REMISE.matcher(ligne).matches();
    }

    private boolean estTotal(String ligne) {
        return TOTAL.matcher(ligne).matches();
    }

    private void analyserEntete(
            TicketBuilder constructeur,
            String ligne) {

        if (ligne.isBlank()) {
            return;
        }

        lireNumero(constructeur, ligne);

        lireDate(constructeur, ligne);

        if (ligne.equals(ligne.toUpperCase())
                && ligne.length() > 2
                && constructeur.build()
                               .nomMagasin()
                               .isEmpty()) {

            constructeur.nomMagasin(ligne);
        }
    }

    private void analyserPied(
            TicketBuilder constructeur,
            String ligne) {

        lireNumero(constructeur, ligne);

        // Certaines enseignes impriment la date en bas du ticket.
        if (constructeur.build().acheteLe().isEmpty()) {
            lireDate(constructeur, ligne);
        }
    }

    private void lireDate(
            TicketBuilder constructeur,
            String ligne) {

        Matcher date = DATE_HEURE.matcher(ligne);

        if (date.find()) {

            try {

                DateTimeFormatter formatter =
                        DateTimeFormatter.ofPattern(
                                "dd/MM/yyyy HH:mm");

                constructeur.acheteLe(
                        LocalDateTime.parse(
                                date.group(1)
                                        + " "
                                        + date.group(2),
                                formatter
                        )
                );

            } catch (Exception ignore) {
                // Ligne ignorée
            }
        }
    }

    private void lireNumero(
            TicketBuilder constructeur,
            String ligne) {

        Matcher numero =
                NUMERO_TICKET.matcher(ligne);

        if (numero.find()) {

            constructeur.numeroTicket(
                    numero.group(1)
            );
        }
    }

    private Montant extraireTotal(String ligne) {

        Matcher matcher =
                TOTAL.matcher(ligne);

        if (!matcher.matches()) {

            throw new IllegalArgumentException(
                    "Ligne TOTAL invalide : " + ligne);
        }

        return new Montant(
                new BigDecimal(
                        matcher.group(1)
                                .replace(',', '.')
                )
        );
    }

        private ArticleTicket lireArticle(
                TicketBuilder builder,
                String ligne) {

        Matcher matcher = ARTICLE.matcher(ligne);

        if (!matcher.matches()) {
                throw new IllegalArgumentException(
                        "Ligne article invalide : " + ligne);
        }

        String libelle = matcher.group(1);
        String montantTexte = matcher.group(2);

        MontantLu montant;

        try {

                if (!montantTexte.contains(",")
                        && !montantTexte.contains(".")) {

                montant = MontantLu.illisible(montantTexte);

                } else {

                montant = MontantLu.lisible(
                        montantTexte,
                        new Montant(
                                new BigDecimal(
                                        montantTexte.replace(',', '.')
                                )
                        )
                );
                }

        } catch (NumberFormatException e) {

                montant = MontantLu.illisible(montantTexte);
        }

        return new ArticleTicket(
                builder.prochainRang(),
                libelle,
                BigDecimal.ONE,
                Optional.empty(),
                Montant.ZERO,
                montant
        );
        }

/** Rattache une ligne « 2 x 1,05 » à l'article précédent. */
    private ArticleTicket appliquerQuantite(ArticleTicket article, String ligne) {
        Matcher matcher = QUANTITE.matcher(ligne);
        matcher.matches();   // toujours vrai : on n'arrive ici que si estQuantite(ligne)

        BigDecimal quantite = new BigDecimal(matcher.group(1));                  // « 2 »
        Montant prixUnitaire = Montant.de(matcher.group(2).replace(',', '.'));   // « 1,05 » -> 1.05

        // un record est immuable : on renvoie une copie avec la quantité et le prix unitaire lus
        return new ArticleTicket(
                article.rang(),
                article.libelleBrut(),
                quantite,
                Optional.of(prixUnitaire),
                article.remise(),
                article.montant());
    }



    
        /** Rattache une ligne « REMISE … -0,60 » à l'article précédent. */
    private ArticleTicket appliquerRemise(ArticleTicket article, String ligne) {
        Matcher matcher = REMISE.matcher(ligne);
        matcher.matches();

        Montant remise = Montant.de(matcher.group(1).replace(',', '.'));   // « -0,60 » -> 0.60 (le motif ne capture pas le « - »)

        return new ArticleTicket(
                article.rang(),
                article.libelleBrut(),
                article.quantite(),
                article.prixUnitaire(),
                remise,
                article.montant());
    }
}