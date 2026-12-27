# PadelConnect — Module Tournois

Projet académique ESPRIT 2026–2027. Module indépendant correspondant aux exigences BF29 à BF33 et RM08–RM10 du cahier des charges. Frontend Angular, API REST Java Spring Boot.

## 1. Démonstration locale (sans MySQL ni Keycloak à installer)

### Prérequis
- JDK 17 ou 21 (un **JDK**, pas seulement un JRE), IntelliJ IDEA ou Maven 3.9+.
- Node.js 22.12+ (ou 24) et npm.
- Connexion Internet lors de la première installation des dépendances.

### Backend (IntelliJ ou terminal)

Ouvrir le dossier `backend` dans IntelliJ IDEA en tant que projet Maven (fichier `pom.xml`). Choisir JDK 17 ou 21, patienter pendant l'import Maven, puis exécuter la classe `TournamentApplication`.

Ou depuis le dossier décompressé :

```bash
cd backend
mvn spring-boot:run
```

Par défaut, le profil **demo** démarre sur le port 8085. Il crée une base H2 locale persistante dans `backend/data/` et des tournois fictifs à partir de la date du jour. Le Swagger est accessible à http://localhost:8085/swagger-ui.html ; la santé du service à http://localhost:8085/api/health.

### Frontend (nouveau terminal)

```bash
cd frontend
npm ci
npm start
```

Ouvrir **http://localhost:4200**. Le proxy Angular redirige `/api` vers le service Java local (8085).

Sous Windows, les scripts `start-backend.bat` et `start-frontend.bat` permettent de faire la même chose par double-clic, si Maven et npm sont dans le PATH.

### Comptes de démonstration (locaux uniquement)

La barre de navigation propose quatre profils. Le frontend ajoute automatiquement les identifiants HTTP Basic de la démonstration. Les autorisations sont vérifiées côté serveur, et non uniquement dans Angular.

| Compte | Mot de passe de démo | Rôle / périmètre |
|---|---|---|
| joueur | demo1234 | JOUEUR |
| joueur2 | demo1234 | JOUEUR (autre compte) |
| gerant | demo1234 | GERANT : clubs 1 et 2 |
| autre-gerant | demo1234 | GERANT : club 3 |

**Ne jamais exposer le profil demo sur Internet.** Il contient volontairement des comptes de test publics et des données fictives. Pour repartir de zéro, arrêter le backend et supprimer uniquement son dossier local `data/` (ceci efface toutes les données de démo).

### Alternative Docker

Si Docker Desktop est installé, depuis la racine :

```bash
docker compose up --build
```

Puis http://localhost:4200. Les données de démo sont conservées dans le volume `tournament-data`. Le premier démarrage peut être lent ; actualiser le catalogue lorsque le service Java est prêt. Les ports sont publiés uniquement sur localhost. Docker Compose est fourni mais n'a pas été exécuté dans l'environnement de réalisation.

## 2. Fonctionnalités et parcours de démonstration

### Joueur
1. Choisir le profil Joueur.
2. Chercher un tournoi par nom, club ou ville ; filtrer par format, niveau ou statut.
3. Ouvrir un tournoi publié ; lire les conditions et le règlement, voir la période et les places restantes.
4. Cliquer sur **S’inscrire au tournoi**, renseigner le nom d'équipe, le partenaire et le niveau, accepter les règles ; confirmer.
5. Consulter **Mes tournois** et, si la période l'autorise, annuler son inscription.
6. Ouvrir un tournoi en cours ou terminé pour voir calendrier, résultats, classement et équipes inscrites.

### Gérant
1. Choisir le profil Gérant.
2. Cliquer sur **Ajouter un tournoi** et remplir le formulaire. Enregistrer le brouillon.
3. Dans la liste, choisir le statut **Inscriptions ouvertes** pour publier le tournoi. Modifier les informations si besoin, dans le périmètre autorisé.
4. Après les inscriptions, choisir **Inscriptions fermées**. Dans **Suivi → Calendrier**, programmer les matchs entre deux équipes réellement inscrites.
5. À la période de déroulement du tournoi, passer le statut **En cours**. Dans **Suivi → Résultats**, saisir les scores des matchs déjà commencés ; consulter le classement recalculé.
6. Terminer le tournoi après publication de tous les scores. Un brouillon peut être supprimé ; un tournoi publié est désactivé (annulé) en conservant son historique. Un tournoi terminé reste conservé.

### Correspondance avec le cahier des charges

| ID | Réalisation |
|---|---|
| BF29 | Création : nom, club, périodes, format, capacité, niveau, frais, conditions et règlement |
| BF30 | Modification avec contrôle de périmètre et validation des dates ; protection des conditions acceptées |
| BF31 | Suppression d'un brouillon ou désactivation avec conservation de l'historique |
| BF32 | Catalogue, détails, filtres, inscription et prévention des doublons / surcapacité |
| BF33 | Calendrier, saisie et consultation des résultats, classement recalculé |
| RM08 | Contrôle de capacité transactionnel et verrou pessimiste sur le tournoi |
| RM09 | Vérification par le backend du club assigné au gérant |
| RM10 | Authentification, autorisation, journalisation des actions métier |

### Choix métier à valider avec le groupe
- Capacité exprimée en **équipes de double**, une équipe de deux joueurs ; le compte connecté inscrit l'équipe et déclare le partenaire. Le partenaire n'est pas associé à un second compte authentifié. Le niveau est déclaré par le joueur.
- Le prix est en DT par équipe ; seule l'inscription est enregistrée. Aucun débit ni paiement réel. Une intégration au service Payment pourra être étudiée.
- Dates et horaires en Afrique/Tunis, dates d'inscription inclusives. Le gérant pilote le statut ; la date et la capacité sont contrôlées à chaque inscription.
- Calendrier administré manuellement. Les formats Poules, Élimination directe et Mixte sont des informations et ne génèrent pas automatiquement les poules ou l'arbre. Le terrain est un libellé local ; le contrôle d'occupation global et les durées de réservation relèvent des modules Terrain/Réservation non fournis.
- Scores en sets 2–0 ou 2–1. Classement statistique : 3 points/victoire, 0/défaite ; différence de sets puis ordre alphabétique pour départager. En élimination directe, ce classement ne remplace pas un tableau d'élimination.
- Les photos sont optionnelles. La photo par défaut est affichée à partir de la référence Terrains fournie par le groupe, cadrée via CSS ; remplacer par les actifs originaux de l'équipe si disponibles. 
- Les noms, tarifs, dates, équipes et clubs de démo sont des exemples fictifs, pas des données réelles.

## 3. Architecture et structure

```text
PadelConnect-Tournois/
├── frontend/          Angular standalone, TypeScript, HTML, CSS
│   ├── src/app/        Composants, routes, modèles, AuthService, TournamentService
│   ├── public/assets/  Photo de référence
│   ├── proxy.conf.json
│   └── package.json
├── backend/           Spring Boot, Java, Spring Data JPA, Validation, Security
│   ├── src/main/java/tn/padelconnect/tournament/
│   │   ├── TournamentController.java
│   │   ├── TournamentService.java
│   │   ├── TournamentRepository.java
│   │   ├── Tournament.java, Registration.java, TournamentMatch.java
│   │   ├── RegistrationRepository.java, TournamentMatchRepository.java
│   │   ├── ApiModels.java, SecurityConfig.java, Actor.java
│   │   └── DemoData.java, ClubDirectory.java, ApiExceptionHandler.java, ...
│   ├── src/main/resources/
│   ├── src/test/       Tests d'intégration
│   └── pom.xml
├── docs/
├── compose.yaml
└── README.md
```

Voir `docs/architecture.md` pour les relations métier et les règles techniques.

## 4. Intégration avec le projet commun (MySQL / Keycloak)

Le code de Terrain, de la Gateway et du portail Angular du groupe n'a pas été communiqué. Le module est fourni sous forme autonome afin d'être testé sans dépendre de ces services. Les versions/ports/noms des packages devront correspondre au dépôt du groupe.

### MySQL
Créer une base propre au microservice :
```sql
CREATE DATABASE tournament_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
Créer un utilisateur MySQL dédié avec les droits nécessaires uniquement sur cette base. Le profil `mysql` utilise le connecteur MySQL, sans accès direct aux bases des autres services. L'option Hibernate `ddl-auto: update` facilite la démo ; utiliser des migrations versionnées et des droits minimaux avant production.

### Keycloak
Configurer les rôles de realm `JOUEUR` et `GERANT`. Le token d'accès doit contenir :
- `sub` : identifiant du compte ;
- `realm_access.roles` : les rôles ;
- `club_ids` : liste d'identifiants de clubs que le gérant a le droit d'administrer, attribués par une source de confiance, jamais éditables par le joueur ;
- `aud` : audience du service, par défaut `padelconnect-api`.

Le profil sans `demo` vérifie la signature, l'émetteur, la validité temporelle et l'audience du JWT. Le service applique lui-même le périmètre de club. Les opérations de gérant ne doivent pas être autorisées par simple choix d'un rôle dans l'interface.

Exemple PowerShell (remplacer les valeurs et utiliser votre realm réel) :
```powershell
$env:SPRING_PROFILES_ACTIVE="mysql"
$env:MYSQL_URL="jdbc:mysql://localhost:3306/tournament_db?serverTimezone=Africa/Tunis"
$env:MYSQL_USER="tournament_user"
$env:MYSQL_PASSWORD="<mot_de_passe>"
$env:KEYCLOAK_ISSUER_URI="http://localhost:8080/realms/padelconnect"
$env:JWT_AUDIENCE="padelconnect-api"
$env:TOURNAMENT_CLUBS="1|Sporty|Tabarka;2|Padel Arena|Tunis"
cd backend
mvn spring-boot:run
```

Ne pas activer simultanément les profils `mysql` et `demo`. Utiliser HTTPS hors démonstration locale. En production, protéger ou désactiver les endpoints Swagger. Le catalogue de clubs configurable (`TOURNAMENT_CLUBS`) sert d'adaptateur provisoire ; remplacer `ClubDirectory` par l'appel REST au microservice Terrain en respectant son contrat réel. Aucun service ne lit la base d'un autre.

### Angular commun et Gateway
- Intégrer les composants/fichiers de `frontend/src/app/` dans l'arborescence de l'équipe et ajouter les routes de `app.routes.ts` au router existant.
- Conserver la barre de navigation globale du groupe au lieu d'importer une deuxième barre. Reprendre les styles du module ou les isoler dans le thème du groupe.
- Mettre `demoMode: false` dans `config.ts`. Relier `AuthService.setSession(role, () => tokenActuel)` au service Keycloak du portail **avant** d'utiliser les routes. Exemple : `auth.setSession('GERANT', () => keycloak.token ?? null)` ; le rôle doit venir du token/session et non d'une valeur codée en dur. Le portail doit actualiser le token et adapter les guards si les identités possèdent plusieurs rôles.
- Router `/api/tournaments/**` vers le port du microservice (8085 par défaut) via l'API Gateway. Exemple de route Gateway, à adapter au projet :
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: tournament-service
          uri: http://localhost:8085
          predicates:
            - Path=/api/tournaments,/api/tournaments/**
```
  En environnement privé avec Eureka, remplacer l'URI statique par le service découvert après configuration du client Eureka du dépôt. L'enregistrement Eureka et RabbitMQ ne sont pas fournis : les flux locaux nécessaires au module sont synchrones REST.
- Ne **pas** copier les données de démonstration dans MySQL. Valider les contrats d'identité, de club et les versions du groupe. La configuration Keycloak/MySQL est fournie mais n'est pas testée contre les services réels du groupe.

## 5. API REST

Base : `/api/tournaments`. Toutes les mutations exigent une identité valide et les droits détaillés côté serveur. [Documentation des endpoints](docs/api.md).

## 6. Vérification

```bash
cd backend
mvn test
cd ../frontend
npm ci
npm run build
```

Neuf tests d'intégration Spring Boot exécutés sur H2 : création/publication, autorisations et périmètre, dates, doublons et capacité, concurrence, annulation et conservation, désinscription/fermeture, score et classement, acceptation du règlement. Résultat : **9 réussis, 0 échec**. La compilation du frontend Angular de production a réussi. Dans l'environnement d'exécution, le profil Maven optionnel `ecj` a été utilisé parce que seul un JRE était installé ; sur un JDK normal, utiliser `mvn test`.

Un scénario de bout en bout a aussi été exécuté dans Chromium avec l'API et le frontend actifs : navigation du catalogue, changement de profil, création et publication, inscription, Mes tournois, consultation du classement et des résultats, absence de débordement horizontal du catalogue sur une largeur de 390 px.
