# SantéPlus – TP Architecture de microservices

Plateforme de gestion des rendez-vous médicaux en **microservices** : Spring Boot 4, Spring Cloud (Eureka, Gateway), RabbitMQ, Firebase Cloud Messaging et un front Angular. **Toutes les données sont fictives.**

L'arborescence suit celle du TP « Spring Cloud Netflix et Angular » (un dossier par projet Maven indépendant + `frontend-angular`), adaptée à SantéPlus.

```
tp-santeplus/
├── discovery-service      Eureka                         :8761
├── gateway-service        API Gateway (JWT, 429, CORS)   :8080
├── patient-service        Patients                       :8081  patient_db
├── praticien-service      Praticiens et créneaux         :8082  praticien_db
├── rdv-service            Rendez-vous (409, événements)  :8083  rdv_db
├── notification-service   RabbitMQ + courriel + FCM      :8084  notification_db
├── composite-service      Tableau de bord patient        :8085
├── frontend-angular       Angular 16                     :4200
├── docker-compose.yml     MySQL + RabbitMQ
└── docs/                  Dossier de conception (partie 1) + schéma
```

Technologies (comme le TP) : Java 17, Maven, Spring Boot **4.0.5**, Spring Cloud **2025.1.1**, `spring-cloud-starter-netflix-eureka-server/client`, `spring-cloud-starter-gateway-server-webmvc`, Angular **16** (NgModule).

> Remarque : le TP parle de « Zuul » mais son `pom.xml` utilise en réalité **Spring Cloud Gateway Server MVC** (`GatewayRoutesConfig` avec `lb(...)`). Ce projet fait de même.

## Prérequis

- JDK 17 ou plus, Maven 3.9+
- Node.js 18 ou 20 et npm (Angular 16)
- Docker (pour MySQL et RabbitMQ) – ou MySQL 8+/RabbitMQ installés localement
- Postman (pour envoyer à la main les requêtes des scénarios)

## Démarrage

### 1. Infrastructure

```bash
docker compose up -d        # MySQL (4 bases logiques) + RabbitMQ
```

- RabbitMQ : AMQP `5672`, interface http://localhost:15672 (`guest` / `guest`)
- MySQL 8.4 : `localhost:3307`, utilisateur et mot de passe `santeplus` (root : `root`) ; les 4 bases (`patient_db`, `praticien_db`, `rdv_db`, `notification_db`) sont créées par `docker/mysql/init.sql`

*Sans MySQL :* un profil `h2` optionnel (bases fichiers, pour un essai rapide) est disponible (voir plus bas). RabbitMQ reste nécessaire pour les événements.

### 2. Services (ordre : Eureka d'abord)

Un terminal par service :

```bash
cd discovery-service    && mvn spring-boot:run     # 1. attendre http://localhost:8761
cd patient-service      && mvn spring-boot:run
cd praticien-service    && mvn spring-boot:run
cd rdv-service          && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
cd composite-service    && mvn spring-boot:run
cd gateway-service      && mvn spring-boot:run     # en dernier
```

Vérifiez dans Eureka (http://localhost:8761) que les 6 services sont enregistrés. Pour tout arrêter : Ctrl+C dans chaque terminal, puis `docker compose down`.

**Profil H2 (optionnel, sans MySQL)** : ajoutez `-Dspring-boot.run.profiles=h2` à chaque commande. Les bases sont des fichiers `./data/*` ; `AUTO_SERVER=TRUE` permet à plusieurs instances d'un même service de partager la même base.

### 3. Front Angular

```bash
cd frontend-angular
npm install
npm start                   # http://localhost:4200
```

Comptes de démonstration :

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| `secretariat` | `secret123` | Secrétariat : tout voir et gérer |
| `patient1` | `patient123` | Patient 1 (Alice Martin) : ne voit que ses données |
| `patient2` | `patient123` | Patient 2 (Bruno Lefevre) |

Le front n'appelle **que la passerelle** (`http://localhost:8080`).

### Comptes patients et praticiens

Depuis l'espace Secrétariat, la création d'un patient ou d'un praticien comprend maintenant
un identifiant et un mot de passe de connexion (8 à 72 caractères). Les mots de passe sont
hachés avec BCrypt et enregistrés par le service propriétaire du compte : Patients dans
`patient_db`, Praticiens dans `praticien_db`. Ils ne sont jamais renvoyés dans les réponses API.
Les identifiants sont normalisés en minuscules et doivent être uniques dans leur domaine.

À la connexion, choisir le type de compte correspondant (Patient, Praticien ou Secrétariat).
Les comptes patients/praticiens créés par le secrétariat peuvent ensuite se connecter avec
leurs identifiants. Le compte secrétariat et les deux comptes patients initiaux restent des
comptes de démonstration configurés dans la passerelle.

Le nouvel espace Praticien permet de consulter son profil, ses rendez-vous, ses créneaux
et leur disponibilité, puis d'ajouter un créneau. L'agenda est disponible via
`GET /rendez-vous/praticien/{id}`. Le jeton JWT contient l'identifiant du praticien ;
la passerelle et le service Rendez-vous limitent les consultations à ses propres rendez-vous.
La page « Mon profil » affiche les informations du compte connecté.

## Jeu de données

Chargé automatiquement au premier démarrage : 2 patients, 2 praticiens, 3 créneaux (ids 1, 2, 3), dates calculées à partir de demain. Pour repartir de zéro : `docker compose down -v` (MySQL) ou supprimer les dossiers `data/` (H2), puis redémarrer.

## Paramètres FCM de test

Par défaut (`FCM_ENABLED=false`), le push est **simulé** : il est écrit dans les logs de `notification-service` (`[PUSH FCM SIMULÉ]`). Le courriel est toujours simulé (`[COURRIEL SIMULÉ]`).

Pour un **vrai envoi** vers un appareil de test :

1. Console Firebase → créer un projet → *Paramètres du projet* → *Comptes de service* → *Générer une nouvelle clé privée* (fichier JSON).
2. Obtenir le *registration token* d'un appareil ou navigateur de test enregistré dans ce projet.
3. Lancer Notifications avec :

```bash
export FCM_ENABLED=true
export FCM_CREDENTIALS_FILE=/chemin/vers/compte-de-service.json
export FCM_TEST_DEVICE_TOKEN=le_token_de_l_appareil
cd notification-service && mvn spring-boot:run
```

Ne versionnez jamais le fichier JSON de clé privée. Le message poussé est générique : « Votre rendez-vous a été mis à jour. Ouvrez votre espace patient pour le consulter. »

## Scénarios de démonstration

Avec la pile démarrée et les créneaux 1, 2 et 3 libres, envoyez les requêtes à la main dans Postman, vers la passerelle `http://localhost:8080` :

1. Connexion : `POST /auth/login` avec le corps JSON `{"username": "patient1", "password": "patient123", "role": "PATIENT"}` ; copiez le champ `token` de la réponse. Utilisez `PATIENT`, `PRATICIEN` ou `SECRETARIAT` selon le compte.
2. Pour chaque requête suivante : onglet *Authorization* → *Bearer Token* → collez le jeton de l'utilisateur concerné.

| Étape | Requête | Jeton | Corps JSON | Résultat attendu |
|---|---|---|---|---|
| A1 | `POST /rendez-vous` | patient1 | `{"patientId": 1, "creneauId": 1}` | 201 |
| A2 | `GET /dashboard/1` | patient1 | | le rendez-vous apparaît |
| A3 | `GET /notifications` | secretariat | | courriel et push journalisés |
| B1 | `POST /rendez-vous` | patient1 | `{"patientId": 1, "creneauId": 2}` | 201 (noter l'`id`) |
| B2 | `POST /rendez-vous` | patient2 | `{"patientId": 2, "creneauId": 2}` | **409** |
| B3 | `POST /rendez-vous/{id}/annulation` | patient1 | | 200 |
| B4 | `POST /rendez-vous` | patient2 | `{"patientId": 2, "creneauId": 2}` | 201 |
| C1 | `POST /rendez-vous` (notification-service arrêté) | patient1 | `{"patientId": 1, "creneauId": 3}` | 201 |
| C2 | `GET /notifications` (après redémarrage) | secretariat | | la notification apparaît |

- **Création de comptes** : dans l'interface, se connecter comme secrétariat, créer un patient ou un praticien avec son identifiant et son mot de passe, puis se déconnecter et ouvrir la session avec le type de compte et les identifiants créés.
- **Espace praticien** : après connexion, consulter ses rendez-vous et ajouter une disponibilité. Les routes de créneau et d'agenda sont limitées à l'identifiant praticien inclus dans le JWT.

- **A** : `POST /rendez-vous` (201) → `GET /dashboard/1` (le rendez-vous apparaît) → `GET /notifications` (courriel + push). Logs de `notification-service` : `[COURRIEL SIMULÉ]`, `[PUSH FCM ...]`.
- **B** : deux `POST /rendez-vous` simultanés sur le créneau 2 → un **201** et un **409** ; `POST /rendez-vous/{id}/annulation` → 200 ; nouvelle réservation → 201.
- **C** : arrêter `notification-service` (Ctrl+C) ; réserver le créneau 3 (201) ; dans http://localhost:15672 → *Queues* → `notifications.rendezvous.queue` : **Ready = 1** ; redémarrer `notification-service` : le message est consommé (Ready = 0) et `GET /notifications` montre la notification.

### Démontrer le 409 avec plusieurs instances

Lancez une **seconde instance** de Rendez-vous, sur la même base :

```bash
cd rdv-service
SERVER_PORT=8093 mvn spring-boot:run                              # MySQL (même base rdv_db)
SERVER_PORT=8093 mvn spring-boot:run -Dspring-boot.run.profiles=h2  # ou H2 partagé (AUTO_SERVER)
```

Eureka affiche deux instances de `RDV-SERVICE` et la passerelle répartit les requêtes entre elles (round-robin). Relancez le scénario B : le 409 est produit par la contrainte `UNIQUE (creneau_actif_id)` de la base, donc quelle que soit l'instance qui reçoit chaque requête. Les logs montrent que les deux requêtes ont pu arriver sur des instances différentes.

## Sécurité en bref

- `POST /auth/login` → JWT (HS256). Toutes les autres routes de la passerelle exigent `Authorization: Bearer <jeton>` (401 sinon).
- Les rôles `PATIENT`, `PRATICIEN` et `SECRETARIAT` ont des espaces séparés. Patients et praticiens ne peuvent consulter que leurs propres données (403 sinon) ; `/notifications` est réservé au secrétariat.
- Les comptes patients et praticiens utilisent BCrypt pour le stockage du mot de passe. Le service métier vérifie les identifiants via une route interne non exposée par le routage public de la passerelle.
- `POST /rendez-vous` est limité à 10 requêtes/minute/utilisateur (429 + `Retry-After`) : `RATE_LIMIT_MAX` et `RATE_LIMIT_WINDOW_SECONDS` pour l'ajuster (mettez une valeur plus haute pour des tests répétés).
- Clé de signature : variable `JWT_SECRET` (32 caractères minimum) ; valeur de développement par défaut dans `gateway-service/src/main/resources/application.properties`.

## Variables d'environnement utiles

| Variable | Défaut | Usage |
|---|---|---|
| `SERVER_PORT` | port du service | lancer plusieurs instances |
| `EUREKA_URL` | `http://localhost:8761/eureka/` | adresse d'Eureka |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | `jdbc:mysql://localhost:3307/<base>?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`, `santeplus` | base du service |
| `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USER`, `RABBITMQ_PASSWORD` | `localhost`, `5672`, `guest`, `guest` | RabbitMQ |
| `FCM_ENABLED`, `FCM_CREDENTIALS_FILE`, `FCM_TEST_DEVICE_TOKEN` | `false`, vide, vide | Firebase |
| `JWT_SECRET`, `RATE_LIMIT_MAX`, `RATE_LIMIT_WINDOW_SECONDS` | voir ci-dessus | passerelle |

## Tests unitaires

```bash
cd patient-service && mvn test            # compte, hachage BCrypt et authentification
cd praticien-service && mvn test          # compte, hachage BCrypt et authentification
cd rdv-service && mvn test            # règles de réservation (409, 422, 404, 403)
cd notification-service && mvn test   # idempotence (même événement reçu deux fois)
cd gateway-service && mvn test        # JWT, autorisations, limite de débit
```

## Documentation

- `docs/dossier-conception.md` : dossier de conception (architecture, modèles, contrats d'API, événements, pannes) ; `docs/dossier-conception.docx` : même contenu en Word ; `docs/architecture.svg` : schéma.
