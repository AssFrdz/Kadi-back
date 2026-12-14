---
title: "Kadi"
subtitle: "Dossier de projet — M1 MIAGE Apprentissage — v0.1.1"
author:
  - Amal BENATALLAH, Adam BENDJEBBAR, Assia FERRADJ
date: 8 décembre 2026
---

*Les bons comptes font les bonnes courses.* Projet M1 MIAGE Apprentissage, Université Paris Nanterre. Ce dossier commence par le dossier de lancement (rendu R1 du 20 octobre 2026), puis ajoute une partie à chaque livraison. L'[historique des versions](#annexe-versions) sert de sommaire.

# Lancement du projet {.partie .sans-saut}

# Équipe, comptes développeurs et dépôt {#equipe}

Nous sommes trois apprentis en première année de master MIAGE, et le travail est partagé à parts égales. Chacun suit un fil rouge sur toute la durée du projet. Il est donc responsable de bout en bout d'une feature à chaque livraison.

| Membre | Compte GitHub | Email des commits | Fil rouge |
|---|---|---|---|
| [Amal BENATALLAH]{.retiree} | [@Amalbenatallah]{.retiree} | [42005281@parisnanterre.fr]{.retiree} | [L'optimisation de la décision d'achat, a quitté le projet]{.retiree} |
| Adam BENDJEBBAR | [@AdamBendjebbar](https://github.com/AdamBendjebbar) | 43006224@parisnanterre.fr | Le juste prix |
| Assia FERRADJ | [@AssFrdz](https://github.com/AssFrdz) | 45008425@parisnanterre.fr | La donnée d'achat et son histoire |

Chacun a vérifié que son email Git est bien associé à son compte GitHub, pour que ses commits lui soient attribués.

**Une équipe passée à deux.** Amal a quitté le projet. Nous nous sommes donc repartagé les features en cours de route (voir le [plan des features](#plan-features)). Par souci de traçabilité, ses features restent au plan, en grisé.

**Nos dépôts.** Le dépôt principal contient le serveur et ce dossier, dans `/doc`.  
Dépôt principal : <https://github.com/AssFrdz/Kadi-back>  
Front : <https://github.com/AssFrdz/Kadi-front>  
Page de projet (GitHub Pages), mise à jour à chaque version : <https://assfrdz.github.io/Kadi-back/>  
Versions publiées, avec le jar et ce dossier : <https://github.com/AssFrdz/Kadi-back/releases>

# Projet et caractère innovant {#projet}

**Le constat.** Au supermarché, comparer deux paquets de céréales demande une règle de trois que l'on fait rarement de tête. Une étiquette « −25 % » ne dit pas par rapport à quel prix. Beaucoup de clients finissent par reprendre leur marque habituelle, faute de temps pour vérifier.

Le sujet compte pour les ménages. En avril 2023, les prix alimentaires dépassaient de 21 % leur niveau moyen de 2019 (Insee). Aujourd'hui encore, un même panier de 150 € coûte une vingtaine d'euros de plus selon l'enseigne (UFC-Que Choisir, septembre 2026, voir les [références](#annexe-references)). Les gens comparent donc. Trois choses leur échappent pourtant, parce qu'aucune n'est écrite sur l'étiquette.

**La réduflation.** Un paquet de biscuits passe de 200 g à 180 g au même prix. Le prix au kilo augmente alors de 200 ÷ 180 − 1, soit 11,1 %. Depuis juillet 2024, les magasins de plus de 400 m² doivent le signaler, mais seulement pendant deux mois.

**La fausse promotion.** Une réduction doit être calculée à partir du prix le plus bas des 30 jours précédents (article L112-1-1 du Code de la consommation). Pour le vérifier, il faudrait se souvenir des prix du mois dernier.

**Le détour.** Faire 8 km de plus pour gagner 3 € semble rentable. Au barème kilométrique 2026 (0,636 € le kilomètre pour une voiture de 5 CV), ce détour coûte 8 × 0,636 = 5,09 €, soit plus que l'économie.

Les outils actuels (comparateurs d'enseignes, palmarès, bases ouvertes de prix) répondent à « où est-ce le moins cher ? ». Les ménages que nous visons se demandent plutôt : est-ce que je paie le juste prix, et que faire cette semaine avec le budget qu'il me reste ?

**Ce que Kadi apporte.**

| Ce qui existe | Ce que fait Kadi | Le calcul derrière |
|---|---|---|
| Open Prices : relevés de prix collaboratifs | Donne un prix de référence qu'une faute de saisie ne peut pas fausser, avec sa confiance et ses relevés | médiane pondérée, écart absolu médian |
| Sites de drive des enseignes | Ne garde que les magasins intéressants pour un produit : le moins cher, le plus proche, le prix le plus sûr | front de Pareto |
| Affichage des promotions en drive | Compare le prix promotionnel au plus bas prix relevé sur 30 jours, et calcule ce qu'une offre « 2e à −50 % » rapporte vraiment par unité | minimum sur une fenêtre de 30 jours |
| Calculateurs d'itinéraires | Dit s'il vaut la peine de partager sa liste entre deux magasins, une fois le trajet compté | essai de toutes les combinaisons d'au plus deux magasins |
| Insee : indice des prix à la consommation | Mesure l'inflation propre au ménage, rayon par rayon, réduflation comprise | indices de Laspeyres et de Fisher |
| Open Food Facts : fiches produits | Propose une alternative en disant ce qui change, sans rien remplacer sans accord | sac à dos à choix multiples |
| Open Prices : historique des relevés | Prévient quand un produit habituel baisse durablement, pas pour une promotion d'un jour | médiane glissante, CUSUM |

**Positionnement.** Kadi s'adresse d'abord aux ménages qui comptent chaque euro sans avoir le temps de tout vérifier : familles monoparentales, retraités, étudiants, actifs qui font leurs courses en drive. La comparaison de base restera gratuite. Nous étudierons deux pistes de revenus : un emplacement sponsorisé, clairement signalé et séparé du classement, et une offre premium. Une offre de suivi d'un panier de référence pourrait aussi intéresser les structures qui accompagnent les ménages (CCAS, associations). Ces pistes seront testées lors d'une dizaine d'entretiens avant tout développement.

**Inflation et budget.** L'inflation personnelle se calcule à partir des achats, sans connaître le salaire. Le ménage pourra, s'il le veut, saisir ses revenus et ses dépenses fixes pour estimer ce qu'il lui reste. Ces montants sont facultatifs et n'entrent pas dans le calcul de l'inflation.

**La donnée d'abord.** La difficulté de Kadi est surtout la qualité des prix. Chaque prix affiché indique sa source et sa date, et le catalogue de démonstration est présenté comme tel. Les prix viennent de sources autorisées : la base ouverte Open Prices et les tickets de caisse que les utilisateurs choisissent de partager. Les fiches produits viennent d'Open Food Facts, les indices nationaux de l'Insee. Toutes ces sources passent par une même interface, pour qu'aucune ne soit indispensable. Un prix n'est jamais affiché sur la foi d'un seul relevé : il est d'abord comparé aux autres relevés du même produit.

# Scénarios d'usage {#scenarios}

Chaque scénario part d'une situation réelle et indique la feature qui y répond. Ses chiffres servent de jeu de données au test de bout en bout de la version indiquée.

**Inès tape sa liste comme elle parle.** « lait », « pâtes barilla », « coca 6 ». Kadi reconnaît le lait demi-écrémé 1 L et le pack de Coca-Cola 6 × 33 cl, et lui demande seulement quelles pâtes Barilla elle veut. Une ligne qu'il ne reconnaît pas reste signalée, jamais devinée. Inès tient une liste pour la semaine et une autre pour l'anniversaire de sa fille. *Construction et gestion d'une liste et d'un catalogue de produits, v0.1.0 ; plusieurs listes en v0.2.0.*

**Karim, en rayon, tape 0,10 € au lieu de 1,10 €.** Au Leclerc de Clichy, le lait demi-écrémé 1 L a un prix de référence de 1,09 €, calculé sur les relevés de cinq personnes. Kadi bloque la saisie de Karim et lui demande de confirmer ce prix inhabituel. Une saisie identique à 0,10 € a déjà été écartée. Un contributeur qui a saisi 1,15 € cinq jours de suite ne compte que pour un. La référence reste à 1,09 € avec une confiance élevée, alors que la moyenne des relevés donnerait 1,02 €. *Algorithme de recherche fiable de prix, v0.1.0.*

**Karim cherche où acheter sa lessive.** Parmi douze magasins autour de chez lui, Kadi en garde trois : le moins cher, à 4,2 km, le plus proche, pour 1,45 € de plus, et un compromis à 1,8 km. Pour chacun des neuf autres, Kadi nomme un magasin au moins aussi bon sur le prix, la distance et la confiance, et meilleur sur au moins un des trois. *Où acheter ce produit, reportée en v0.2.0.*

**Thomas photographie son ticket de drive.** Kadi reconnaît 38 lignes, en laisse deux à confirmer et trouve 6,00 € d'écart avec le total imprimé. Il propose une cause : une ligne lue 7,29 € au lieu de 1,29 €. Thomas corrige, et s'il importe à nouveau le même ticket, rien n'est compté deux fois. *Import de tickets, v0.2.0.*

**Marc, 74 ans, sans voiture.** Il a deux supermarchés à pied de chez lui, et tout le quartier dit que le premier est le moins cher. Kadi compare les deux sur ce que Marc achète vraiment, à partir de ses tickets des deux derniers mois. Sur son panier de 210 € par mois, riche en produits frais, c'est le second qui revient 7 % moins cher, soit 15 € par mois. *Optimiser ma liste avec un seul magasin, v0.2.0.*

**Léa, devant une lessive à « −25 % ».** Le prix barré est 12,99 €, le prix promotionnel 9,74 €. Kadi a relevé ce même produit à 9,49 € dans ce magasin il y a trois semaines. Par rapport au plus bas prix des 30 derniers jours, la promotion est en fait une hausse de 2,6 %, et l'enseigne voisine vend la même lessive 8,95 €. Kadi ne parle pas d'infraction : il montre ses relevés datés et laisse Léa juger. *Vérification des promotions, v0.2.0.*

**Thomas et Inès, 40 articles en drive.** Leur panier coûte 112 € dans un seul drive, 98 € s'ils le partagent entre deux. L'écart est de 14 €, mais le second drive ajoute 6 km, soit 3,82 € au barème kilométrique. Il reste 10,18 € d'économie. Ils décident en connaissant le vrai gain. *Optimiser ma liste avec deux magasins, v0.2.0.*

**Nadia et ses deux ados.** Les biscuits du goûter coûtent toujours 2,19 €, mais le paquet est passé de 200 g à 180 g : le prix au kilo passe de 10,95 € à 12,17 €. Le code-barres a changé avec la quantité, comme l'imposent les règles GS1. Kadi relie l'ancien et le nouveau produit grâce à la recherche de F1, et Nadia voit la vraie hausse. *Mon inflation et réduflation, v1.0.0.*

**Sonia, seule avec deux enfants, 380 € de courses par mois.** Le 20, il lui reste 90 €. Elle fixe ce budget à sa liste de la semaine. Kadi propose des pâtes et des céréales d'une autre marque au même grammage, qui lui font gagner 6,40 € sans changer de magasin. Chaque échange attend son accord. *Alternatives, v1.0.0.*

**Martine, retraitée, suit son café moulu.** Une promotion d'un jour à −30 % ne déclenche rien. Trois semaines plus tard, le prix baisse durablement de 8 % : Kadi la prévient une seule fois, relevés datés à l'appui. *Alertes prix, v1.0.0.*

**Yanis, étudiant, 150 € par mois.** Il scanne ses tickets depuis la rentrée. En janvier, Kadi recalcule son panier de septembre aux prix du jour : il coûte 6 % de plus, et la moitié de la hausse vient des produits laitiers. Kadi met ce chiffre à côté de l'indice alimentaire de l'Insee. *Mon inflation, v1.0.0.*

# Plan des features {#plan-features}

Une feature touche la base de données, le back, l'API REST et le front. Elle est portée par une seule personne, repose sur un algorithme identifié et a sa fiche dans `doc/features/`. Elle ajoute au plus une migration Flyway à la livraison.

**Un juste milieu sur les algorithmes.** Nos features sont simples, et les volumes aussi : une liste compte une quarantaine d'articles, une zone une dizaine de magasins, un produit quelques dizaines de relevés. Pour chaque feature, nous écrivons d'abord la solution par force brute, qui essaie tous les cas. Elle sert de référence dans les tests. Elle reste la solution livrée si elle répond assez vite sur les tailles réelles. Nous ne passons à un algorithme plus fin que si les tailles l'exigent, ou s'il apporte quelque chose de plus (par exemple, nommer le magasin qui en bat un autre). Chaque fiche dit lequel des deux est livré, et pourquoi.

| Version | Amal BENATALLAH | Adam BENDJEBBAR | Assia FERRADJ |
|---|---|---|---|
| **v0.1.0** 24/11 | [**F3 · Où acheter ce produit**<br>non livrée, reportée en v0.2.0]{.retiree} | **F2 · Algorithme de recherche fiable de prix**<br>médiane pondérée par sélection rapide, écart absolu médian et score z robuste, confiance par taille effective de Kish | **F1 · Construction et gestion d'une liste et d'un catalogue de produits**<br>normalisation des libellés, présélection par trigrammes (`pg_trgm`), similarité de Dice, seuil de décision mesuré |
| **v0.2.0** 08/12 | [**F3 · Où acheter ce produit**<br>reprise par Adam]{.retiree}<br>[**F6 · Optimiser ma liste**<br>au plus deux magasins, toutes les combinaisons essayées en O(m²·n), trajet estimé à vol d'oiseau]{.retiree} | **F3 · Où acheter ce produit** (reprise d'Amal)<br>front de Pareto sur le prix, la distance à vol d'oiseau et la confiance du prix ; tri puis balayage en O(n log n), comparé à la force brute sur toutes les paires ; magasin témoin pour chaque offre écartée<br>[**F5 · Vérification des promotions**<br>reportée, Adam reprend F3]{.retiree} | **F4 · Import de tickets**<br>lecture des lignes par machine à états, rapprochement des libellés aux produits par score de ressemblance (Dice, marque, format) et choix glouton du meilleur candidat (l'algorithme hongrois, en O(n³), a été écarté), contrôle par le total, import sans doublon<br>**F1 · plusieurs listes par utilisateur** |
| **v1.0.0** 19/01 | [**F9 · Alternatives**<br>contraintes dures, sac à dos à choix multiples par programmation dynamique]{.retiree} | **F8 · Alertes prix**<br>médiane glissante, détection d'une baisse durable par CUSUM | **F7 · Mon inflation**<br>indices de Laspeyres, Paasche et Fisher chaînés, repli sur les indices Insee par rayon |

**Une répartition revue en cours de route.** Amal a quitté le projet. Nous nous sommes repartagé ses features : Adam reprend F3 en v0.2.0, à la place de F5, qui est reportée. F6 et F9 ne sont pas attribuées pour l'instant. Les features d'Amal restent au plan, en grisé, pour garder la trace de la répartition de départ.

**Ce qui a changé pour F3 et F6.** Au lancement, F6 devait calculer l'ordre de visite des magasins avec l'algorithme de Held–Karp. Amal n'a pas pu implémenter le calcul du chemin vers les magasins : il demandait les positions des magasins et un service d'itinéraire que nous n'avons pas. Nous avons donc simplifié. F3 utilise la distance à vol d'oiseau entre deux positions (formule de haversine), arrondie aux 100 m ; les positions des magasins sont ajoutées par sa migration `V6__positions_magasins.sql`. Un écart de moins d'un centime ou de moins de 100 m ne suffit pas à écarter un magasin. Le front est calculé par un tri puis un balayage qui retient le meilleur prix pour chaque niveau de confiance (faible, moyenne, élevée), en O(n log n) ; la comparaison de toutes les paires, en O(n²), sert d'oracle dans les tests. F6 se limite à un ou deux magasins. Avec deux magasins, il n'y a qu'un seul tour possible (domicile, A, B, domicile), donc plus aucun ordre de visite à chercher : la force brute suffit. Held–Karp reste une piste si l'on autorise trois magasins ou plus.

L'application s'organise autour de deux écrans : la liste de courses (F1), d'où partent F4, F6 et F9, et la fiche produit, qui affiche F2, F3, F5 et F8.

# Architecture {#architecture}

![Architecture de Kadi : le front ne parle qu'à l'API, le domaine ne dépend d'aucun framework.](diagrammes/architecture.svg){.diagramme}

| Couche | Choix | Remarques |
|---|---|---|
| Front | Angular et TypeScript, application web mobile installable | Client de l'API REST uniquement. Scan du code-barres par la caméra du téléphone. Le ticket est lu dans le navigateur, la photo ne quitte pas le téléphone. Dépôt Kadi-front. |
| API REST | Spring Boot 4 (Spring MVC), OpenAPI et Swagger UI | Versionnée sous `/api/v1`. Le contrat est écrit avant le code pour que le front avance en parallèle. Erreurs au format RFC 9457 (`problem+json`). |
| Back | Java 21, Spring Boot 4, Spring Data JPA, Bean Validation | Architecture hexagonale : un module par domaine métier. Un prix est un relevé daté, jamais un attribut du produit. Montants en `BigDecimal`. |
| BD | PostgreSQL 17 avec l'extension `pg_trgm` | Schéma versionné par Flyway, sans jamais modifier une migration livrée. Les calculs restent dans le domaine Java, pour être testés sans base. |
| Qualité | JUnit 5, AssertJ, jqwik, ArchUnit, Testcontainers, JaCoCo | Tests de propriétés face à une solution par force brute. Tests d'intégration sur un vrai PostgreSQL, car H2 ne gère pas `pg_trgm`. Intégration continue GitHub Actions. |
| Conteneurs | Docker Compose | Base de données dès v0.1.0, application complète en v0.2.0. |

**Modèle de données.** Le diagramme de classes ci-dessous montre le modèle du domaine. Les classes en trait plein sont livrées, celles en pointillés arrivent en v0.2.0. Deux évolutions y figurent déjà. Un utilisateur pourra tenir **plusieurs listes de courses** nommées : aujourd'hui, la base n'en autorise qu'une par compte (contrainte `UNIQUE` sur `liste_courses.compte_id`), et une migration de v0.2.0 retirera cette contrainte. Le **ticket de caisse** de F4 se rattache au produit, comme une ligne de liste, et au magasin, comme un relevé de prix.

![Diagramme de classes UML du modèle de domaine.](diagrammes/modele-classes.svg){.diagramme}

**Conventions de code et d'API.** Les noms reprennent le vocabulaire des ménages (`PrixDeReference`, `ReleveDePrix`, `Quantite`). Les objets valeur sont immuables et refusent un état absurde dès leur construction, comme un prix négatif ou une quantité nulle. Nous utilisons les design patterns quand ils servent, et nous les nommons dans les fiches : Stratégie pour les algorithmes de panier, Adaptateur pour les sources de prix. Les routes REST suivent les mêmes règles partout : URI de ressources, verbes HTTP adaptés, codes de statut documentés, entrées validées.

# Démarche pour chaque feature {#demarche}

Toutes les features suivent le même circuit. Une étape ne commence que lorsque la précédente est terminée.

![Circuit d'une feature, de l'issue à la release.](diagrammes/circuit-feature.svg){.diagramme}

| Étape | Ce qu'on fait | Terminé quand |
|---|---|---|
| 1. Idéation | Issue GitHub et fiche dans `doc/features/` : besoin, scénario, modèle, algorithme (force brute et version retenue, complexité), impact sur le schéma et l'API, critères d'acceptation. | Un autre membre a relu et validé la fiche. |
| 2. Back | Migration Flyway, domaine en Java pur (modèle, règles, algorithme), ports et services, adaptateurs. | Le code compile et les règles ArchUnit passent. |
| 3. Tests | Cas limites de l'algorithme, propriétés face à la force brute, services avec de faux adaptateurs, intégration sur PostgreSQL. Un test par critère d'acceptation, nommé d'après lui. | `./gradlew build` passe et chaque critère d'acceptation est couvert. |
| 4. API REST | Endpoints `/api/v1`, DTO validés, erreurs `problem+json`, tests de l'API. | Les routes sont visibles dans Swagger UI et leurs tests passent. |
| 5. Front | Écrans qui n'utilisent que l'API. | Le scénario de la section 03 se joue de bout en bout. |

**Definition of Done.** Une feature est terminée quand tous les points suivants sont vrais. Un point qui ne s'applique pas est marqué « sans objet », avec la raison.

1. La fiche de feature a été validée par un autre membre avant l'écriture du code.
2. Chaque critère d'acceptation de la fiche est couvert par au moins un test qui porte son nom.
3. Une migration Flyway est ajoutée si le schéma change ; aucune migration déjà livrée n'est modifiée.
4. Le domaine est en Java pur, les ports et services n'utilisent pas Spring, et les règles ArchUnit passent.
5. L'algorithme est testé sur ses cas limites et comparé à la solution par force brute (tests de propriétés).
6. `./gradlew build` passe en local et dans l'intégration continue : tests unitaires, d'intégration sur PostgreSQL et d'API.
7. Les endpoints REST sont documentés dans Swagger UI et leurs erreurs suivent le format `problem+json`.
8. Le scénario du dossier se joue de bout en bout dans le front.
9. Le jeu de démonstration (`db/demo`) est à jour si la feature en a besoin.
10. La fiche est complétée (bilan, nombre de tests par type, part IA et son araignée) et le dossier se compile (`make -C doc`).
11. La pull request est relue et approuvée par un autre membre, et aucun défaut bloquant connu ne reste ouvert.

Cette liste est recopiée telle quelle dans le modèle de pull request de feature (`.github/PULL_REQUEST_TEMPLATE/feature.md`). Une PR de feature n'est fusionnée que lorsque toutes les cases sont cochées.

# Protocole d'usage de l'IA {#protocole-ia}

**L'IA assiste, l'humain reste l'auteur.** Nous utilisons l'IA comme un collègue que l'on consulte : pour vérifier un fait, critiquer une idée déjà formulée ou accélérer une tâche répétitive. Les idées, la conception et le cœur des algorithmes sont notre travail. Tout ce qui est commité a été relu et compris par son auteur, qui doit pouvoir l'expliquer, le modifier et le refaire sans aide.

| Activité | Ce que fait l'IA | Ce que fait l'humain |
|---|---|---|
| Idéation et conception | Aucune proposition. Peut vérifier après coup un fait, une règle légale ou une documentation. | Trouve le besoin, conçoit, choisit, justifie et rédige la fiche. |
| Algorithme | Relit et signale un cas oublié, à notre demande. | Conçoit, écrit et justifie le cœur de l'algorithme. |
| Code technique | Peut proposer un premier jet de code d'infrastructure (configuration, DTO, mapping). | Écrit le domaine, relit chaque ligne proposée, l'adapte et l'assume. |
| Tests | Peut suggérer des cas supplémentaires. | Choisit les cas limites et les propriétés, vérifie qu'un test échoue quand on casse le code. |
| CI/CD, conteneurs | Peut générer des workflows et un Dockerfile. | Comprend chaque étape, vérifie l'exécution, gère les secrets. |
| Documentation | Aide à reformuler et à mettre en forme. | Écrit le fond, valide chaque phrase et vérifie les faits. |

**Interdits.** Commiter du code qu'on ne comprend pas, donner des secrets ou des données personnelles à l'IA, commiter sous une autre identité, présenter comme humain un travail de l'IA.

**Traçabilité.** Chaque pull request a une section « Usage de l'IA », et les commits concernés portent la mention `Assisted-by`. Chaque feature déclare sa part d'IA par compétence dans un graphe en araignée, face au plafond que l'équipe s'est fixé. Au lancement, nous avions prévu un journal `doc/journal-ia.md` et un fichier `CLAUDE.md` de consignes ; ils n'existent pas encore, et la trace est pour l'instant dans les pull requests. Parmi les propositions refusées au lancement : un backend en Python (contraire à la contrainte Java), des microservices (trop lourds pour trois développeurs) et H2 pour les tests (pas de `pg_trgm`).

# Release v0.1.0 {.partie}

# Livraison v0.1.0 {#livraison-v010}

| Feature | Responsable | Algorithme | BD | API | Tests |
|------------|--------|--------------|-------------------|-------------------|-----|
| F1 Construction et gestion d'une liste et d'un catalogue de produits | Assia | normalisation, trigrammes, Dice | `V4__comptes_utilisateur` | `/liste`<br>`/produits`<br>`/catalogue/produits`<br>`/admin/besoins`<br>`/utilisateurs` | 152 |
| F2 Algorithme de recherche fiable de prix | Adam | médiane pondérée, MAD, score z robuste, Kish | `V2__prix_fiable` | `…/prix-de-reference`<br>`/releves`<br>`/magasins` | 74 |
| F3 Où acheter ce produit | Amal | front de Pareto | — | — | reportée en v0.2.0 |

Les chemins de l'API sont relatifs à `/api/v1` ; le prix de référence se lit sur `/produits/{produitId}/magasins/{magasinId}/prix-de-reference`.

Release : [v0.1.0](https://github.com/AssFrdz/Kadi-back/releases/tag/v0.1.0), avec le jar exécutable, ce dossier et le code source, construits par l'intégration continue à partir du tag. Le back compte 236 tests, tous verts (détail en [section tests](#tests-v010)). Le front est dans [Kadi-front](https://github.com/AssFrdz/Kadi-front). Les fiches complètes sont dans `doc/features/`.

**F3 n'est pas livrée en v0.1.0.** Elle passe en v0.2.0, recadrée et reprise par Adam après le départ d'Amal (voir le [plan des features](#plan-features)). Sa fiche est rédigée (issue #11).

**Ce qui a changé depuis le lancement.**

- **Utilisateur simulé, sans connexion.** L'enseignant nous a indiqué que l'authentification n'était pas le cœur du sujet. Nous avons retiré un premier socle d'inscription par email. Il est remplacé par trois profils existants (Karim, Sophie et Admin Kadi), choisis dans une liste déroulante du front et transmis à l'API par l'en-tête `X-Utilisateur-Id`. Ce temps a servi aux algorithmes.
- **Une seule migration par feature.** Les migrations intermédiaires de F1, jamais poussées, ont été fusionnées dans `V4__comptes_utilisateur.sql`. F2 tient dans `V2__prix_fiable.sql`. `V3` n'est finalement pas utilisée : F3 prend `V6`, après `V5` pour F4.
- **F2 réutilise F1.** La recherche de produits de l'écran « Ajouter un prix » est celle de F1 (`GET /api/v1/produits`), appelée par son port d'entrée, sans dupliquer le catalogue.
- **Données réelles.** Le catalogue de démonstration utilise de vraies fiches Open Food Facts. Les réglages de F2 ont été recalibrés sur les 205 432 relevés français d'Open Prices.

# F1 — Construction et gestion d'une liste et d'un catalogue de produits (Assia) {#f1}

**Besoin.** Construire sa liste de courses sans connaître le nom exact d'un produit, ni savoir à l'avance dans quel magasin on ira. L'utilisateur tape comme il parle (« yaort », « pâtes barilla », « coca 6 ») et choisit parmi les suggestions. Le catalogue est géré à plusieurs : un utilisateur peut proposer un besoin qui n'existe pas, et un administrateur le valide avant qu'il soit visible par tous. Kadi ne devine jamais une ligne qu'il ne reconnaît pas.

**L'algorithme, simplement.** Il s'agit de retrouver un produit malgré les fautes de frappe.

1. *Normaliser* la saisie et les libellés : minuscules, sans accents, ponctuation remplacée par des espaces. « Yaourt Nature » devient « yaourt nature ».
2. *Découper en trigrammes*, c'est-à-dire en morceaux de trois caractères, avec des espaces en bordure. « yaort » donne 6 trigrammes : `␣␣y`, `␣ya`, `yao`, `aor`, `ort`, `rt␣`. « yaourt » en donne 7 : `␣␣y`, `␣ya`, `yao`, `aou`, `our`, `urt`, `rt␣`.
3. *Présélectionner* dans PostgreSQL les libellés qui partagent assez de trigrammes avec la saisie. L'opérateur `%` de `pg_trgm` utilise un index GIN, ce qui évite de comparer la saisie à tout le catalogue.
4. *Classer* les candidats par la similarité de Dice : 2 × trigrammes communs ÷ (trigrammes de la saisie + trigrammes du libellé). Ici, 4 trigrammes sont communs, donc 2 × 4 ÷ (6 + 7) = 0,62.
5. *Décider* : au-dessus de 0,5, le produit est proposé. En dessous, rien n'est attribué et l'utilisateur peut garder sa saisie comme besoin personnel. Seuls les 20 meilleurs sont gardés, grâce à un tas de taille 20, et les égalités sont départagées toujours de la même façon.

**Pourquoi ce choix.** La solution par force brute (comparer la saisie à chaque libellé du catalogue) est correcte. Elle sert de référence dans nos tests, mais elle parcourt tout le catalogue à chaque frappe. Avec l'index de trigrammes, la base ne renvoie que des candidats plausibles. Nous avons aussi écarté la distance de Levenshtein, qui compte les lettres à changer. Elle est plus coûteuse à calculer (O(a × b) pour deux mots de longueurs a et b) et ne profite d'aucun index dans PostgreSQL.

![Séquence d'une recherche dans la liste : présélection par la base, classement par le domaine.](diagrammes/sequence-f1-recherche.svg){.diagramme}

**Évaluation.** Sur un premier jeu de 12 libellés et 9 saisies, le seuil est passé de 0,3 à 0,5 après des faux positifs sur « chocolat ». Nous avons observé une précision de 14/15 et un rappel de 14/14, et les 7 premiers résultats sont identiques au classement par force brute. Ce jeu est petit : il ne prouve rien pour un catalogue réel plus grand.

**Couches.**

- **BD** : `V4__comptes_utilisateur.sql` crée les profils simulés, les catégories, la provenance Open Food Facts des fiches, les besoins personnels et leur modération, la liste et ses lignes.
- **Back** : module `catalogue`, avec un domaine en Java pur (`Quantite`, `ListeCourses`, `SimilariteRecherche`) et des services sans Spring.
- **API** : recherche (`/api/v1/produits`, `/api/v1/catalogue/produits`), liste personnelle (`/api/v1/liste`, `/lignes`), modération réservée à l'administrateur (`/api/v1/admin/besoins` ; `403` pour un autre profil, `409` si la proposition est déjà traitée).
- **Front** : écran « Ma liste », catalogue avec photos, choix de l'utilisateur, écran « Modération ».

**Limites.** Une seule liste par utilisateur pour l'instant ; plusieurs listes nommées arrivent en v0.2.0 (voir l'[architecture](#architecture)). Il manque encore les catégories personnelles, la vue regroupée, les choix mémorisés, les filtres par catégorie et l'import large d'Open Food Facts : ces critères sont reportés et listés dans la fiche. Sans authentification, n'importe qui peut choisir n'importe quel profil. Cela convient pour une démonstration, pas pour une mise en production.

**Part IA / part humaine.** Le besoin, la conception, la spécification et le choix de l'algorithme sont humains. Une grande partie du code Java, SQL et Angular, et du code des tests, a été générée par l'assistant (Claude Code), puis relue et comprise avant chaque commit. Le haut niveau tient tous ses planchers. Avec les plafonds communs fixés en v0.1.1 (Code 90 %, Tests 70 %), tous les objectifs sont tenus : **Code** 85 % et **Tests** 70 %.

![](part-ia/F1-construire-ma-liste.svg){.araignee}

# F2 — Algorithme de recherche fiable de prix (Adam) {#f2}

**Besoin.** Un prix vient de relevés : tickets, étiquettes, saisies en rayon, Open Prices. Une seule faute de frappe (0,10 € au lieu de 1,10 €) peut envoyer quelqu'un faire 8 km pour rien. Un contributeur qui saisit dix fois le même prix ne doit pas peser dix fois plus que les autres. Kadi n'affiche donc jamais un prix seul, mais **un prix de référence et la raison d'y croire**.

**L'algorithme, simplement.** Il travaille sur les relevés hors promotion des 180 derniers jours.

1. *Nettoyer* : garder une seule unité (celle qui pèse le plus) et supprimer les doublons (même contributeur, même jour, même montant).
2. *Pondérer* chaque relevé : poids de la preuve (ticket 1, étiquette 0,8, saisie 0,5) × 2^(−âge en jours ÷ 30). Un relevé vieux d'un mois compte donc deux fois moins. Un contributeur compte au plus pour un relevé.
3. *Prendre la médiane pondérée* : on range les relevés par prix et on cumule les poids jusqu'à dépasser la moitié du total.
4. *Écarter les valeurs aberrantes* : on mesure l'écart de chaque relevé à la médiane, en unités d'écart absolu médian (MAD). Au-delà de 3,5, le relevé est écarté, à condition d'avoir au moins 3 contributeurs.
5. *Donner une confiance* (faible, moyenne, élevée) à partir du nombre effectif de relevés (taille effective de Kish, (Σw)² ÷ Σw²), de leur dispersion et de leur fraîcheur.
6. *Se replier sur l'enseigne* quand le magasin a moins de 3 témoins, avec une confiance divisée par deux.

**Exemple.** Cinq relevés de lait : 0,10 € (poids 0,5), 1,05 € (1), 1,09 € (1), 1,10 € (0,8) et 1,15 € (1). Le poids total vaut 4,3, la moitié 2,15. En cumulant dans l'ordre des prix : 0,5, puis 1,5, puis 2,5 au relevé à 1,09 €, qui dépasse la moitié. La médiane pondérée vaut donc 1,09 €. La faute de frappe à 0,10 € ne la déplace pas, alors qu'elle ferait tomber la moyenne pondérée à 0,98 €.

**Pourquoi ce choix.** La façon la plus simple de trouver la médiane est de trier tous les relevés (O(n log n)). Ce tri sert de référence dans les tests. La version livrée utilise la **sélection rapide** (Hoare) : on choisit un pivot au hasard, on sépare les relevés plus petits et plus grands, et on ne continue que du côté qui contient la moitié du poids. Elle prend O(n) en moyenne. Avec quelques dizaines de relevés par produit, les deux approches répondent instantanément ; la sélection rapide est vérifiée face au tri sur 1 000 listes aléatoires.

![Séquence du calcul d'un prix de référence.](diagrammes/sequence-f2-prix.svg){.diagramme}

**Recalibration sur les données réelles.** Sur les 205 432 relevés français d'Open Prices, les réglages de départ (90 jours, demi-vie de 14 jours) ne laissaient **aucun** couple (produit, magasin) avec 3 contributeurs. L'algorithme était juste mais ne pouvait presque jamais s'appliquer. Nous sommes passés à 180 jours, à une demi-vie de 30 jours, et au repli sur l'enseigne dès qu'un magasin a moins de 3 témoins.

**Couches.**

- **BD** : `V2__prix_fiable.sql` ajoute à `releve_de_prix` la preuve, le contributeur, l'unité, la promotion et une référence externe unique (un import relancé ne crée pas de doublon), ainsi que la contrainte `prix > 0`.
- **Back** : module `prix`, avec un import Open Prices (profil `import`).
- **API** : `GET /api/v1/produits/{produitId}/magasins/{magasinId}/prix-de-reference` (200 ou 404) et `POST /api/v1/releves` (201, 400, ou 422 pour un prix inhabituel non confirmé).
- **Front** : écran « Ajouter un prix » avec l'alerte, badge de confiance et détail des relevés.

**Limites.** Le contributeur est un identifiant anonyme : sans comptes, il peut être falsifié. Le plafond par contributeur limite l'effet sans l'empêcher. Les poids des preuves et les seuils sont fixés a priori. Sur Open Prices, la plupart des couples n'ont qu'un témoin : la confiance affichée sera souvent faible tant que Kadi n'aura pas ses propres contributeurs.

**Part IA / part humaine.** Valeurs déclarées par le responsable dans `doc/part-ia/F2-prix-fiable.json` ; la lecture détaillée est dans la fiche de F2. Le bas niveau tient tous ses plafonds. Deux objectifs du haut niveau ne sont pas tenus, et nous le déclarons : **Validation** (30 % pour un plafond de 20 %) et **Algorithmique** (35 % pour 30 %). La part humaine porte sur la conception des tests (quels cas vérifier, avec quelle référence) et sur l'écriture des tests les plus simples ; le code des tests a surtout été écrit par l'assistant.

![](part-ia/F2-prix-fiable.svg){.araignee}

# Tests de la v0.1.0 {#tests-v010}

Les tests sont dans le dépôt, sous `src/test/java`, et la commande `./gradlew build` les lance tous. Il faut que Docker tourne, car les tests d'intégration démarrent un vrai PostgreSQL avec Testcontainers. Le rapport de couverture JaCoCo est produit dans `build/reports/jacoco`.

| Type de test | Ce qu'il vérifie | F1 | F2 | Commun |
|---|---|---|---|---|
| Unitaires | Domaine et services, avec de faux adaptateurs à la place de la base | 99 | 44 | — |
| Propriétés (jqwik) | Sur des centaines de cas tirés au hasard, l'algorithme donne le même résultat que la force brute | 10 | 3 | — |
| Intégration | API et persistance sur PostgreSQL 17, migrations comprises | 43 | 14 | 4 |
| Architecture (ArchUnit) | Domaine sans Spring, modules indépendants | — | — | 6 |
| **Total exécuté** | | **152** | **74** | **10** |

Le total de F2 (74) est plus grand que la somme des lignes (61), car un test paramétré compte une fois par jeu de données. Le total général est de 236 tests, tous verts sur la release.

**Ce que les tests prouvent.**

- *F1* : la similarité de Dice et les 20 premiers résultats sont identiques à un calcul par force brute, sur 300 catalogues aléatoires. Les additions de quantités sont comparées à un calcul de référence. Les tests d'intégration portent le nom du critère d'acceptation qu'ils couvrent. Un test de bout en bout (Playwright, dans le dépôt du front) joue le scénario d'Inès sur ordinateur et sur téléphone.
- *F2* : la médiane par sélection rapide est identique à celle obtenue par tri complet, sur 1 000 listes aléatoires. Une valeur aberrante ne déplace jamais un prix sur lequel 3 témoins s'accordent. Nous avons aussi vérifié que les tests échouent quand on casse le code : seuil porté à 50, arrondi au centime retiré, demi-vie remise à 14 jours. Couverture du module `prix` : 95 % des lignes, 76 % des branches.

**Ce qui n'est pas encore testé.** Aucun test de charge : les volumes réels (un catalogue complet, toute la base Open Prices) n'ont été mesurés qu'à la main. Le front n'a qu'un seul scénario de bout en bout.

# Release v0.2.0 {.partie}

# Livraison v0.2.0 {#livraison-v020}

| Feature | Responsable | Algorithme | BD | API | Tests |
|------------|--------|--------------|-------------------|-------------------|-----|
| F3 Où acheter ce produit | Adam (reprise d'Amal) | front de Pareto par tri et balayage, haversine | `V6__positions_magasins` | `/produits/{id}/ou-acheter` | 32 |
| F4 Import de tickets | Assia | machine à états, correction par le total, Dice, choix glouton | `V5__import_tickets`<br>`V7__ticket_sans_magasin` | `/tickets`<br>`/tickets/{id}`<br>`/tickets/{id}/besoins-personnalises` | 44 |
| F1 Plusieurs listes (extension) | Assia | — | `V8__listes_multiples` | `/listes`<br>`/liste/lignes/{id}/coche` | 8 |

Les chemins de l'API sont relatifs à `/api/v1`.

Release : [v0.2.0](https://github.com/AssFrdz/Kadi-back/releases/tag/v0.2.0), avec le jar exécutable, ce dossier et le code source. Le back compte 325 tests (détail en [section tests](#tests-v020)). Le front est dans [Kadi-front](https://github.com/AssFrdz/Kadi-front). Les fiches complètes sont dans `doc/features/`.

**Ce qui a changé depuis la v0.1.0.**

- **F3 reprise par Adam.** Après le départ d'Amal, F3 a été recadrée sur un seul produit et trois critères ; F5 est reportée.
- **F4 : glouton plutôt qu'hongrois.** Chaque article du ticket garde son meilleur candidat. Une affectation globale n'apporterait quelque chose que si deux articles se disputaient le même produit, et un rapprochement douteux part de toute façon en validation.
- **Plusieurs listes.** Prévues au plan, elles sont livrées avec F4 : la liste de F1 devient la liste principale, « Ma liste ».
- **Revue croisée.** Chacun a relu la PR de l'autre. Les défauts relevés (numéro de ticket mal lu, ligne de téléphone prise pour un article, score plafonné sans marque ; magasins écartés sans explication, relevés de démonstration qui vieillissaient, appels à F2 non bornés) sont corrigés et testés dans cette version.

# F3 — Où acheter ce produit (Adam) {#f3}

**Besoin.** Pour un produit, les magasins autour de soi n'affichent pas le même prix, et ce prix n'est pas toujours sûr. Le moins cher peut être à 12 km, ou reposer sur un seul relevé ancien ; le plus proche peut coûter 40 % de plus. Additionner des euros, des kilomètres et une confiance n'a pas de sens. Kadi ne choisit donc pas à la place de l'utilisateur : il écarte les magasins qui ne valent pas le coup, et dit pour chacun lequel le bat.

**L'algorithme, simplement.** Un magasin A *domine* un magasin B s'il est au moins aussi bon sur le prix, la distance et la confiance du prix, et strictement meilleur sur l'un des trois. Kadi garde les magasins qu'aucun autre ne domine : le *front de Pareto*.

1. *Mesurer la distance* à vol d'oiseau (formule de haversine), arrondie aux 100 m.
2. *Trier* les magasins du plus proche au plus loin, puis par prix.
3. *Balayer* dans cet ordre en tenant, pour chaque niveau de confiance, le prix le plus bas déjà retenu parmi les magasins au moins aussi fiables. Un magasin plus cher que cette case est écarté, avec le magasin de la case comme témoin ; sinon il est retenu.
4. *Chiffrer les compromis* : économie et détour aller-retour par rapport au plus proche et, si l'utilisateur dit comment il se déplace, le gain net après le trajet.

**Exemple.** Dans le scénario de Karim, sur douze magasins, Kadi en garde trois : le plus proche (13,40 €, 0,6 km), un compromis au prix le plus sûr (12,60 €, 1,8 km) et le moins cher (11,95 €, 4,2 km). En voiture à 0,15 € par km, le compromis rapporte 0,44 € après le trajet, le moins cher 0,37 €.

**Pourquoi ce choix.** Comparer toutes les paires de magasins est juste mais coûte O(n²) ; c'est l'oracle des tests. Le tri puis le balayage coûtent O(n log n), car il n'y a que trois niveaux de confiance. Une somme pondérée des critères aurait demandé des poids arbitraires et caché le compromis.

**Couches.**

- **BD** : `V6__positions_magasins.sql` ajoute la latitude et la longitude des magasins, remplies par l'import Open Prices (positions OpenStreetMap).
- **Back** : module `comparaison` ; le prix et sa confiance viennent de F2 par un port de sortie.
- **API** : `GET /api/v1/produits/{produitId}/ou-acheter` (rayon de 20 km au plus, 30 magasins les plus proches) ; magasins retenus avec leurs compromis, écartés avec leur raison (`DOMINE` ou `UNITE_DIFFERENTE`).
- **Front** : écran « Où acheter », ouvert depuis « Prix d'un produit ».

**Limites.** Distance à vol d'oiseau, pas un trajet. Seul le produit exact est comparé. Sur les vraies données Open Prices, deux produits seulement ont des prix récents dans au moins trois magasins de la zone de démonstration : la démonstration utilise donc un jeu simulé, présenté comme tel. Les tickets de F4 sont la source qui densifiera ces données.

**Part IA / part humaine.** Valeurs déclarées dans `doc/part-ia/F3-ou-acheter.json` et lues dans la fiche de F3. Le bas niveau tient tous ses plafonds. Deux objectifs du haut niveau ne sont pas tenus, et c'est déclaré : **Validation** (30 % pour 20 %) et **Algorithmique** (35 % pour 30 %).

![](part-ia/F3-ou-acheter.svg){.araignee}

# F4 — Import de tickets (Assia) {#f4}

**Besoin.** Ressaisir ses achats un par un décourage. L'utilisateur photographie son ticket de caisse ; Kadi en lit les lignes, retrouve les produits du catalogue et, s'il l'accepte, en tire des relevés de prix fiables pour F2. Ses tickets deviennent un historique d'achats, d'où il refait une liste en un clic.

**L'algorithme, simplement.**

1. *Lire* le ticket ligne par ligne avec une machine à états (en-tête, articles, total, pied) : une ligne « 2 x 1,05 » n'a de sens qu'après un article, une remise s'applique à l'article précédent.
2. *Corriger par le total* : si la somme des articles diffère du total imprimé, Kadi essaie les confusions courantes de l'OCR (virgule manquante, O lu à la place de 0, S à la place de 5) sur une ligne à la fois, et ne retient une correction que si elle est la seule à retomber sur le total.
3. *Noter la ressemblance* entre un libellé et chaque candidat présélectionné par F1 : 0,6 × nom (Dice) + 0,3 × marque + 0,1 × format, en ne comptant que les critères imprimés sur le ticket.
4. *Choisir* le meilleur candidat de chaque article : au-dessus de 0,90, rapprochement automatique ; entre 0,70 et 0,90, proposition à l'administrateur ; en dessous, article inconnu, que l'utilisateur peut garder comme besoin personnel.

**Exemple.** « COCA ZERO 15L 185 » : la virgule manque. Le total imprimé vaut 5,25 € et la somme lue 188,40 € ; seule la lecture 1,85 € fait retomber la somme sur le total, et elle est retenue. « FARINE T45 1KG », sans marque, face à « Farine de blé T45 1 kg » : le nom et le format suffisent à passer le seuil de validation.

**Pourquoi ce choix.** L'algorithme hongrois calcule l'affectation globale optimale en O(n³), mais il n'aide que si deux articles se disputent un produit, et il interdirait deux lignes sur le même produit, ce qui peut être juste. Le choix glouton coûte O(n × k) pour k candidats par article et donne la bonne réponse locale. Corriger deux lignes à la fois multiplierait les fausses corrections : on s'en tient à une.

**Couches.**

- **BD** : `V5__import_tickets.sql` (tickets, lignes et leurs états, correspondances de libellés, propositions de produits), `V7__ticket_sans_magasin.sql` ; `V8__listes_multiples.sql` pour les listes.
- **Back** : module `ticket` (domaine en Java pur, OCR Tesseract derrière un port), extension du module `catalogue` pour les listes.
- **API** : import (`POST /api/v1/tickets`, `409` pour un doublon, `422` pour un ticket illisible), historique, articles inconnus gardés comme besoins personnels, listes (`/api/v1/listes`).
- **Front** : import, historique et détail d'un ticket, liste créée depuis un ticket (nouvelle ou existante), « Mes listes » et checklist.

**Limites.** L'OCR lit mal une photo floue ou de travers. La correction ne traite qu'une ligne erronée. La validation des rapprochements par l'administrateur n'est pas livrée : l'écran existe sur des données d'exemple, et un libellé validé n'est pas encore mémorisé pour l'enseigne.

**Part IA / part humaine.** Valeurs déclarées dans `doc/part-ia/F4-import-tickets.json`. Le domaine algorithmique a été écrit à la main ; l'IA a relu le choix glouton face à l'algorithme hongrois, et a écrit les corrections issues de la revue. Le bas niveau tient tous ses plafonds. Deux objectifs du haut niveau ne sont pas tenus, et c'est déclaré : **Conception** (35 % pour 30 %) et **Algorithmique** (35 % pour 30 %).

![](part-ia/F4-import-tickets.svg){.araignee}

# Tests de la v0.2.0 {#tests-v020}

| Module | Feature | Tests |
|---|---|---|
| `catalogue` | F1, dont 8 pour les listes multiples | 160 |
| `prix` | F2, dont les tests de l'import des positions de F3 | 79 |
| `comparaison` | F3 | 32 |
| `ticket` | F4 | 44 |
| Commun | architecture (ArchUnit), configuration, API | 10 |
| **Total** | | **325** |

**Ce que les tests prouvent.**

- *F3* : sur 2 000 jeux de magasins aléatoires (jqwik), le front par tri et balayage est identique à celui de la comparaison de toutes les paires, et chaque témoin domine le magasin qu'il écarte. Couverture du module : 98 % des lignes.
- *F4* : la machine à états rattache quantités et remises au bon article ; la correction par le total retrouve un prix mal lu ; le choix glouton garde le meilleur candidat et départage une égalité toujours de la même façon. Les défauts relevés en revue ont chacun un test qui échouait avant la correction.
- *Listes* : la liste principale ne s'archive ni ne se supprime, une liste archivée ne se modifie plus, et un utilisateur ne voit jamais les listes d'un autre (`404`).

**Ce qui n'est pas encore testé.** La propriété « le choix glouton ne dépend pas de l'ordre des candidats » (jqwik) et les seuils de F4 exactement aux bornes. Le test de lecture d'une photo réelle ne tourne que si le modèle Tesseract `fra` est installé.

# Annexes {.partie}

# Annexe : historique des versions {#annexe-versions}

| Version | Date | Type | Contenu |
|---|---|---|---|
| dossier v0.1.2 | 20 octobre 2026 | documentation | Dossier de lancement (rendu R1), sans code applicatif. |
| v0.1.0 | 1er décembre 2026 | features | F1 (Assia) et F2 (Adam) livrées ; F3 (Amal) reportée. Page de projet GitHub Pages et release automatique à chaque tag. Voir la [livraison v0.1.0](#livraison-v010). |
| v0.1.1 | 8 décembre 2026 | documentation | Corrections après la revue de v0.1.0 : nouveaux intitulés de F1 et F2, plusieurs listes par utilisateur prévues, F3 et F6 recadrées, features repartagées après le départ d'Amal (les siennes restent en grisé), force brute assumée quand elle suffit, algorithmes expliqués avec un exemple, diagrammes UML, section tests, Definition of Done reprise dans le modèle de pull request. |
| v0.2.0 | 15 décembre 2026 | features | F3 (Adam) et F4 (Assia) livrées ; plusieurs listes par utilisateur (extension de F1). Voir la [livraison v0.2.0](#livraison-v020). |

Une **feature** ou une version **mineure fonctionnelle** (amélioration, optimisation, refactoring) a sa propre section dans ce dossier ; une version **très mineure** (documentation, outillage) n'apparaît qu'ici. Les notes de chaque version sont aussi dans `doc/releases/`.

# Annexe : part IA / part humaine du lancement {#annexe-part-ia}

![Part IA par compétence au lancement](part-ia.png)

Valeurs déclarées par l'équipe au dossier de lancement. À la livraison R1, il n'y avait encore aucune ligne de code applicatif. La part déclarée vient de la mise en place des dépôts, du script qui compile ce dossier et de l'aide au débogage de Git. Les compétences de haut niveau sont restées humaines ; l'IA n'a servi qu'à vérifier des faits.

Depuis v0.1.0, chaque feature a sa propre araignée, tenue dans `doc/part-ia/<feature>.json` et régénérée à chaque compilation du dossier (`make -C doc`). C'est l'araignée de chaque feature qu'il faut lire pour juger une démarche : une moyenne mélangerait des profils différents.

# Annexe : bibliographie et références {#annexe-references}

**Sources du projet**

1. **Insee**, *Indice des prix à la consommation — base 2015, ensemble des ménages, France*, série historique : <https://www.insee.fr/fr/statistiques/serie/001759970>.
2. **UFC-Que Choisir**, « Livraison de courses — Toujours plus, toujours plus vite ! », *Que Choisir* n° 595, octobre 2020, p. 54. Référence sur les services de livraison, pas sur les écarts de prix entre enseignes : <https://www.quechoisir.org/recherche/?keyword=prix%20des%20supermarches>.
3. **UFC-Que Choisir**, « Grande distribution — On cause plus, on flingue... », *Que Choisir* n° 563, novembre 2017, p. 27 : <https://www.quechoisir.org/recherche/?keyword=comparateur%20supermarch%C3%A9s>.
4. **Open Food Facts**, *Open Prices*, base collaborative de relevés de prix : <https://prices.openfoodfacts.org/>.
5. **Open Food Facts**, base ouverte de fiches produits : <https://world.openfoodfacts.org/>.
6. **Code de la consommation**, article L. 112-1-1, prix antérieur annoncé lors d'une réduction : <https://www.legifrance.gouv.fr/search/code?query=L112-1-1>.

**Algorithmes**

7. **Cormen T. H., Leiserson C. E., Rivest R. L., Stein C.**, *Introduction to Algorithms*, 4e édition, MIT Press, 2022. Référence générale : tri, sélection, tas, programmation dynamique, affectation.
8. **Dice L. R.**, « Measures of the Amount of Ecologic Association Between Species », *Ecology*, 26(3), 1945, p. 297-302. Similarité de Dice (F1).
9. **PostgreSQL**, documentation du module `pg_trgm` (similarité par trigrammes, index GIN) : <https://www.postgresql.org/docs/17/pgtrgm.html> (F1).
10. **Levenshtein V. I.**, « Binary Codes Capable of Correcting Deletions, Insertions, and Reversals », *Soviet Physics Doklady*, 10(8), 1966, p. 707-710. Distance d'édition, alternative écartée pour F1.
11. **Hoare C. A. R.**, « Algorithm 65: Find », *Communications of the ACM*, 4(7), 1961, p. 321-322. Sélection rapide (F2).
12. **Iglewicz B., Hoaglin D. C.**, *How to Detect and Handle Outliers*, ASQC Quality Press, 1993. Score z robuste fondé sur le MAD et seuil de 3,5 (F2).
13. **Kish L.**, *Survey Sampling*, Wiley, 1965. Taille effective d'un échantillon pondéré (F2).
14. **Kung H. T., Luccio F., Preparata F. P.**, « On Finding the Maxima of a Set of Vectors », *Journal of the ACM*, 22(4), 1975, p. 469-476. Front de Pareto (F3).
15. **Sinnott R. W.**, « Virtues of the Haversine », *Sky and Telescope*, 68(2), 1984, p. 159. Distance à vol d'oiseau (F3, F6).
16. **Kuhn H. W.**, « The Hungarian Method for the Assignment Problem », *Naval Research Logistics Quarterly*, 2(1-2), 1955, p. 83-97. Affectation des libellés aux produits (F4).
17. **Held M., Karp R. M.**, « A Dynamic Programming Approach to Sequencing Problems », *Journal of the SIAM*, 10(1), 1962, p. 196-210. Ordre de visite, piste au-delà de deux magasins (F6).
18. **Page E. S.**, « Continuous Inspection Schemes », *Biometrika*, 41(1-2), 1954, p. 100-115. CUSUM (F8).
19. **Laspeyres E.**, « Die Berechnung einer mittleren Waarenpreissteigerung », *Jahrbücher für Nationalökonomie und Statistik*, 16, 1871, p. 296-314. Indice de Laspeyres (F7).
20. **Fisher I.**, *The Making of Index Numbers*, Houghton Mifflin, 1922. Indice de Fisher (F7).
