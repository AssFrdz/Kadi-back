## Identification de la feature

| Version | Responsable | Algorithme(s) |
|---|---|---|
| v0.1.0 / v0.2.0 / v1.0.0 | Prénom NOM (`@compte-github`) | <nom de l'algorithme> |

## Issue associée
Closes #
<!-- L'issue est fermée automatiquement à la fusion dans la branche par défaut. -->

## 1. Idéation

### Besoin
<!-- Quel problème de l'utilisateur ? Pourquoi est-ce difficile à résoudre « à la main » ? -->

### Scénarios d'usage
- *En tant que …*, je … **afin de …**

### Modèle
<!-- Entités et objets valeur ; invariants (règles toujours vraies), où ils sont vérifiés et lien avec l'entité pivot. -->

### Algorithme
<!-- Principe, pseudo-code ou déroulé sur un petit exemple, complexité en temps et en mémoire,
     alternatives écartées et pourquoi, structures de données choisies. -->

### Impact sur les couches
- **BD** : migration `V<n>__<nom>.sql` (tables, contraintes)
- **Back** : module `<module>` (domain, application, adapters)
- **API** : `MÉTHODE /api/v1/...` (codes de retour)
- **Front** : <écran>

### Critères d'acceptation
- [ ] <comportement observable et testable>
- [ ] <cas d'erreur>

### Limites connues
<!-- Ce qui n'est pas traité, les simplifications assumées et les pistes pour plus tard. -->

### Description des modifications
<!-- Résumé de ce qui a été implémenté et lien vers la fiche de la feature. -->

## Definition of Done (dossier, section 06)
<!-- Cocher chaque point. Un point qui ne s'applique pas est marqué « sans objet », avec la raison dans la description.
     La PR n'est fusionnée que lorsque toutes les cases sont cochées. -->
- [ ] 1. La fiche de feature a été validée par un autre membre avant l'écriture du code
- [ ] 2. Chaque critère d'acceptation de la fiche est couvert par au moins un test qui porte son nom
- [ ] 3. Une migration Flyway est ajoutée si le schéma change ; aucune migration déjà livrée n'est modifiée
- [ ] 4. Le domaine est en Java pur, les ports et services n'utilisent pas Spring, et les règles ArchUnit passent
- [ ] 5. L'algorithme est testé sur ses cas limites et comparé à la solution par force brute (tests de propriétés)
- [ ] 6. `./gradlew build` passe en local et dans l'intégration continue : tests unitaires, d'intégration sur PostgreSQL et d'API
- [ ] 7. Les endpoints REST sont documentés dans Swagger UI et leurs erreurs suivent le format `problem+json`
- [ ] 8. Le scénario du dossier se joue de bout en bout dans le front
- [ ] 9. Le jeu de démonstration (`db/demo`) est à jour si la feature en a besoin
- [ ] 10. La fiche est complétée (bilan, nombre de tests par type, part IA et son araignée) et le dossier se compile (`make -C doc`)
- [ ] 11. La pull request est relue et approuvée par un autre membre, et aucun défaut bloquant connu ne reste ouvert

## Tests réalisés
<!-- Commandes, résultats, vérifications manuelles et éventuelles limites.
     Indiquer le nombre de tests par type, les propriétés vérifiées et la couverture du module. -->

## Impact éventuel
<!-- Migration, contrat d'API, autre module ou front concerné. -->

## Usage de l'IA sur cette PR
<!-- Outil, objet de la demande, ce qui a été repris, modifié ou rejeté. -->

## 2. Bilan (à compléter en fin de feature)

### Tests
<!-- Nombre de tests par type, propriétés vérifiées, couverture du module. -->

### Part IA / part humaine
<!-- Valeurs déclarées pour cette feature (mêmes axes que doc/part-ia.json). Le JSON garde la part IA et le plafond ; l'araignée montre la part humaine (100 − part IA) et le plancher (100 − plafond) pour le haut niveau, la part IA et le plafond pour le bas niveau. Expliquer chaque objectif non tenu. -->

| Compétence | Part IA | Plafond |
|---|---|---|
| Idéation | % | 30 % |
| Conception | % | 30 % |
| Spécification | % | 40 % |
| Algorithmique | % | 30 % |
| Validation | % | 20 % |
| Code | % | 70 % |
| Tests | % | 60 % |
| CI/CD | % | 80 % |
| Rédaction | % | 70 % |
| Débogage | % | 70 % |
