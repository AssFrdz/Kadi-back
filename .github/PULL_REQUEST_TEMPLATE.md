Closes #

## Description des modifications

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

## Impact éventuel
<!-- Migration, contrat d'API, autre module concerné. -->

## Usage de l'IA sur cette PR
<!-- Outil, objet de la demande, ce qui a été repris, modifié ou rejeté. -->

## Part IA par compétence (en %)
| Idéation | Conception | Spécification | Algorithmique | Validation | Code | Tests | CI/CD | Rédaction | Débogage |
|---|---|---|---|---|---|---|---|---|---|
| | | | | | | | | | |
