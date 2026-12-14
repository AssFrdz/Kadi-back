package fr.miage.kadi.ticket.domain.algo;

import fr.miage.kadi.ticket.domain.model.ArticleTicket;
import fr.miage.kadi.ticket.domain.model.Montant;
import fr.miage.kadi.ticket.domain.model.TicketLu;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class TicketBuilder {

    private Optional<String> nomMagasin = Optional.empty();
    private Optional<LocalDateTime> acheteLe = Optional.empty();
    private Optional<String> numeroTicket = Optional.empty();
    private Optional<Montant> totalImprime = Optional.empty();

    private final List<ArticleTicket> articles = new ArrayList<>();
    private final List<String> lignesNonReconnues = new ArrayList<>();

    void nomMagasin(String nomMagasin) {
        this.nomMagasin = Optional.ofNullable(nomMagasin);
    }

    void acheteLe(LocalDateTime acheteLe) {
        this.acheteLe = Optional.ofNullable(acheteLe);
    }

    void numeroTicket(String numeroTicket) {
        this.numeroTicket = Optional.ofNullable(numeroTicket);
    }

    void totalImprime(Montant totalImprime) {
        this.totalImprime = Optional.ofNullable(totalImprime);
    }

    void ajouterArticle(ArticleTicket article) {
        articles.add(article);
    }

    void ajouterLigneNonReconnu(String ligne) {
        lignesNonReconnues.add(ligne);
    }

    List<ArticleTicket> articles() {
        return articles;
    }

    /** Rang du prochain article, à partir de 1. */
    int prochainRang() {
        return articles.size() + 1;
    }

    /** Dernier article lu, auquel se rattachent une ligne de quantité ou de remise ; vide en début de ticket. */
    Optional<ArticleTicket> dernierArticle() {
        return articles.isEmpty() ? Optional.empty() : Optional.of(articles.get(articles.size() - 1));
    }

    /** Les articles sont immuables : on remplace le dernier par sa copie complétée. */
    void remplacerDernierArticle(ArticleTicket article) {
        articles.set(articles.size() - 1, article);
    }

    TicketLu build() {
        return new TicketLu(
                nomMagasin,
                acheteLe,
                numeroTicket,
                articles,
                totalImprime,
                lignesNonReconnues
        );
    }
}