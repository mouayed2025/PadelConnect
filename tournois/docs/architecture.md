# Conception du microservice Tournament

## Architecture
```mermaid
flowchart LR
 A[Angular - Tournois] --> B[API Gateway ou proxy local]
 B --> C[TournamentController]
 C --> D[TournamentService]
 D --> E[Repositories JPA]
 E --> F[(MySQL / H2 demo)]
 K[Keycloak - JWT] -. identité et rôles .-> C
 T[Service Terrain] -. annuaire des clubs à connecter .-> D
```

## Classes métier
```mermaid
classDiagram
 class Tournament {
   Long id
   Long clubId
   String name
   LocalDate registrationStart
   LocalDate registrationEnd
   LocalDate startDate
   LocalDate endDate
   Format format
   Level level
   int capacity
   BigDecimal fee
   String conditions
   String rules
   Status status
 }
 class Registration {
   Long id
   String playerId
   String teamName
   String partnerName
   Level level
   Instant registeredAt
 }
 class TournamentMatch {
   Long id
   LocalDateTime scheduledAt
   String round
   String court
   Integer scoreA
   Integer scoreB
 }
 Tournament "1" --> "0..*" Registration : inscriptions
 Tournament "1" --> "0..*" TournamentMatch : calendrier
 TournamentMatch "0..*" --> "1" Registration : équipe A
 TournamentMatch "0..*" --> "1" Registration : équipe B
```

Le classement est calculé depuis les résultats validés, et non stocké séparément. Un gérant peut uniquement agir sur les tournois dont le club est autorisé par son identité. La suppression physique est limitée aux brouillons non inscrits.

## Cycle de vie
```mermaid
stateDiagram-v2
 [*] --> BROUILLON
 BROUILLON --> OUVERT
 OUVERT --> FERME
 FERME --> OUVERT
 FERME --> EN_COURS
 EN_COURS --> TERMINE
 BROUILLON --> ANNULE
 OUVERT --> ANNULE
 FERME --> ANNULE
 EN_COURS --> ANNULE
```

OUVERT : les inscriptions sont acceptées uniquement dans la période configurée et s'il reste des places. FERME : calendrier modifiable par le gérant. EN_COURS : résultats saisissables après début du match. TERMINE : historique verrouillé. ANNULE : retiré du catalogue, accessible à son gérant et aux joueurs inscrits.

## Protection de la capacité (RM08)
```mermaid
sequenceDiagram
 participant J as Joueur
 participant C as Controller
 participant S as Service transactionnel
 participant DB as Base
 J->>C: POST /{id}/registrations
 C->>S: contrôler rôle et données
 S->>DB: verrou pessimiste de la ligne Tournament
 S->>DB: compter inscriptions et vérifier doublons
 alt capacité disponible et conditions valides
 S->>DB: INSERT Registration
 DB-->>S: COMMIT, libération du verrou
 S-->>J: 201 Created
 else complet, doublon ou fermé
 DB-->>S: ROLLBACK
 S-->>J: 409 Conflict
 end
```

Contraintes uniques (tournoi, joueur) et (tournoi, nom normalisé d'équipe). Les dates et les règles sont vérifiées côté serveur. Toutes les mutations d'un tournoi passent par le même verrou de ligne, y compris les modifications de capacité ou d'état.
