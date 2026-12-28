# Vérification du module

## Java — 9 tests d'intégration réussis sur H2

| Scénario | Résultat |
|---|---|
| Création en brouillon et publication | Réussi |
| Joueur ne peut pas créer ; gérant ne modifie pas un autre club | Réussi |
| Dates d'inscription inversées | Réussi |
| Doublon utilisateur / équipe et dépassement de capacité | Réussi |
| Deux demandes concurrentes pour une dernière place | Réussi |
| Désactivation conserve l'inscription et retire le tournoi du catalogue | Réussi |
| Désinscription puis fermeture des inscriptions | Réussi |
| Programmation, score, recalcul du classement et clôture | Réussi |
| Refus d'inscription sans acceptation des conditions | Réussi |

Le backend a été compilé et empaqueté par Maven avec le compilateur ECJ ciblant Java 17 (l'environnement ne possédait qu'un JRE Java 21). Le projet est prévu pour le JDK 17+ standard.

## Angular et intégration HTTP

- Build de production Angular : réussi.
- Chromium : navigation, création / publication par un gérant, inscription par un joueur, affichage dans Mes tournois, consultation du classement et des résultats : réussis.
- Catalogue responsive à 390 px : pas de débordement horizontal.
- API Spring Boot effectivement démarrée pendant le test ; aucune simulation des appels HTTP dans le scénario de bout en bout.

## Non vérifié dans l'environnement de travail

Docker, MySQL réel, Keycloak/Gateway/Eureka du groupe, et intégration à son dépôt Angular. Les configurations d'intégration sont à adapter.
