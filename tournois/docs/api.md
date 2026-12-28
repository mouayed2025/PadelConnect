# Contrat des API — Tournament

Préfixe : `/api/tournaments` — port local 8085. OpenAPI : `/v3/api-docs`, Swagger UI : `/swagger-ui.html`. Les routes de démo utilisent HTTP Basic. En intégration, utiliser un Bearer JWT Keycloak.

| Méthode | Route relative | Acteur | Fonction |
|---|---|---|---|
| GET | / | Public | Catalogue publié |
| GET | /{id} | Public / droits sur brouillons-annulés | Détail, équipes, calendrier, classement |
| GET | /manage | GERANT | Liste de ses clubs |
| GET | /clubs | GERANT | Clubs autorisés |
| GET | /mine | JOUEUR | Tournois de ses inscriptions |
| POST | / | GERANT | Créer un brouillon |
| PUT | /{id} | GERANT | Modifier |
| PATCH | /{id}/status | GERANT | Changer le statut |
| DELETE | /{id} | GERANT | Supprimer brouillon ou annuler |
| POST | /{id}/registrations | JOUEUR | Inscription d’une équipe |
| DELETE | /{id}/registrations/me | JOUEUR | Retirer son équipe |
| GET | /{id}/registrations | GERANT | Participants détaillés |
| POST | /{id}/matches | GERANT | Programmer un match |
| PATCH | /{id}/matches/{matchId}/score | GERANT | Saisir/modifier les sets |
| DELETE | /{id}/matches/{matchId} | GERANT | Supprimer match non joué |

## Exemples de requêtes

Création (adapter les dates au jour de test) :
```json
{
  "name": "Open Padel Tabarka",
  "clubId": 1,
  "registrationStart": "2027-01-01",
  "registrationEnd": "2027-01-15",
  "startDate": "2027-01-20",
  "endDate": "2027-01-21",
  "format": "POULES",
  "level": "TOUS",
  "capacity": 16,
  "fee": 60.000,
  "conditions": "Équipes de deux joueurs.",
  "rules": "Deux sets gagnants.",
  "description": "Compétition de padel.",
  "imageUrl": ""
}
```

Publication : `PATCH /{id}/status` avec `{"status":"OUVERT"}`.

Inscription depuis un autre compte (joueur) :
```json
{"teamName":"Team Smash","partnerName":"Partenaire démo","level":"INTERMEDIAIRE","accepted":true}
```

Programmation d'un match après fermeture des inscriptions (utiliser les IDs d'équipes retournés par le GET détail) :
```json
{"teamAId":1,"teamBId":2,"scheduledAt":"2027-01-20T09:00:00","round":"Poule A","court":"Terrain 1"}
```

Résultat du match en cours : `{"scoreA":2,"scoreB":1}`.

Les erreurs métier sont retournées sous forme `{"message":"Les inscriptions sont fermées ou le tournoi est complet."}` avec un code HTTP approprié : 400 (entrée invalide), 401 (authentification absente), 403 (droits insuffisants), 404 (objet absent ou non visible), 409 (conflit métier). Les erreurs d'authentification Spring Security peuvent avoir un corps différent.
