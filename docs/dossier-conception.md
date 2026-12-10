# SantéPlus – Dossier de conception (Partie 1)

*TP Architecture de microservices dans la santé – données fictives uniquement.*

## 1. Contexte et objectifs

Le centre médical SantéPlus utilise une application monolithique : à l'ouverture des créneaux, la réservation ralentit tout le système, et l'ajout de rappels mobiles oblige à redéployer le même livrable. La migration vers des microservices vise à :

- faire monter en charge la **réservation** indépendamment des autres fonctions (plusieurs instances du service Rendez-vous) ;
- **limiter l'impact des pannes** (une panne de Notifications ne bloque plus la prise de rendez-vous) ;
- **ouvrir le système à plusieurs canaux** (Web secrétariat, Web patient, notification mobile FCM).

La première version couvre la gestion administrative des rendez-vous.

## 2. Architecture

![Architecture SantéPlus](architecture.svg)

| Composant | Rôle | Port | Base logique |
|---|---|---|---|
| `discovery-service` | Serveur Eureka : enregistrement et découverte | 8761 | – |
| `gateway-service` | API Gateway : routage, authentification JWT, limite de débit, CORS | 8080 | – |
| `patient-service` | Fiches administratives des patients | 8081 | `patient_db` |
| `praticien-service` | Praticiens et créneaux proposés | 8082 | `praticien_db` |
| `rdv-service` | Réservation, annulation, historique, état de réservation | 8083 | `rdv_db` |
| `notification-service` | Consommateur RabbitMQ, courriel simulé, push FCM | 8084 | `notification_db` |
| `composite-service` | Tableau de bord patient, historique, disponibilités | 8085 | – (aucune) |
| `frontend-angular` | Interfaces Web secrétariat et patient | 4200 | – |
| RabbitMQ | Bus d'événements | 5672 / 15672 | – |
| Firebase Cloud Messaging | Notification mobile (service externe) | – | – |

**Système de gestion de bases de données** : **MySQL 8** (moteur InnoDB, jeu de caractères utf8mb4). Une seule instance MySQL héberge les quatre **bases logiques** `patient_db`, `praticien_db`, `rdv_db` et `notification_db` ; chaque service se connecte uniquement à la sienne (identifiants `santeplus`) et aucune requête ne traverse deux bases. Pour une mise en production, chaque base pourrait être déplacée sur un serveur distinct sans modifier le code (seule l'URL JDBC change).

### 2.1 Flux synchrones (REST)

| De | Vers | Pourquoi |
|---|---|---|
| Angular | Passerelle | Point d'entrée unique de tous les clients |
| Passerelle | Tous les services métier et composite | Routage par nom Eureka (`lb://nom-du-service`) |
| Rendez-vous | Patients (`GET /patients/{id}`) | Vérifier que le patient existe et est actif |
| Rendez-vous | Praticiens (`GET /creneaux/{id}`) | Vérifier que le créneau existe, récupérer praticien et horaire |
| Composite | Patients, Praticiens, Rendez-vous | Construire le tableau de bord, l'historique et les disponibilités |

### 2.2 Flux asynchrones (RabbitMQ)

| Producteur | Événement | Exchange / routing key | Consommateur |
|---|---|---|---|
| Rendez-vous | `RendezVousConfirme` | `rendezvous.events` / `rendezvous.confirme` | Notifications |
| Rendez-vous | `RendezVousAnnule` | `rendezvous.events` / `rendezvous.annule` | Notifications |

### 2.3 Découverte de services

Chaque service et la passerelle s'enregistrent dans Eureka au démarrage. Aucune adresse n'est codée en dur : les appels utilisent `http://patient-service/...` (RestClient `@LoadBalanced`) et la passerelle utilise `lb("rdv-service")`. Lancer une seconde instance de `rdv-service` suffit pour que la charge soit répartie.

## 3. Frontières des services et propriété des données

Principe : **chaque donnée a un seul propriétaire**, et aucun service ne lit la base d'un autre.

| Donnée | Propriétaire | Les autres y accèdent par |
|---|---|---|
| Fiche patient, statut actif/inactif | Patients | REST `GET /patients/{id}` |
| Praticien, créneau (date, heure, praticien) | Praticiens | REST `GET /creneaux/{id}`, `GET /praticiens/{id}` |
| **État de réservation d'un créneau**, rendez-vous, historique | **Rendez-vous** | REST `GET /rendez-vous`, événements |
| Journal des notifications, événements déjà traités | Notifications | REST `GET /notifications` (lecture) |

Conséquences de conception :

- Le service Praticiens **ne sait pas** si un créneau est réservé : il n'existe pas de booléen « réservé » chez lui. La disponibilité est calculée par le composite (créneaux Praticiens moins créneaux occupés Rendez-vous).
- Rendez-vous conserve une **copie figée** (nom du patient, courriel, nom du praticien, date, heure) au moment de la réservation. Il reste ainsi autonome pour annuler et publier l'événement, même si Patients ou Praticiens sont indisponibles.
- Les identifiants (`patientId`, `creneauId`) sont des références logiques, sans clé étrangère entre bases.

## 4. Règle métier : un seul rendez-vous confirmé par créneau (HTTP 409)

> Deux patients demandent simultanément le même créneau : une réservation réussit, l'autre reçoit **HTTP 409**, y compris quand le service Rendez-vous tourne sur plusieurs instances.

**Principe retenu** : la garantie est portée par la **base de données**, partagée par toutes les instances, et non par un verrou en mémoire (qui ne protégerait qu'une JVM).

- La table `rendez_vous` possède une colonne `creneau_actif_id`.
- À la création d'un rendez-vous confirmé : `creneau_actif_id = creneau_id`.
- À l'annulation : `statut = ANNULE` et `creneau_actif_id = NULL`.
- Contrainte **`UNIQUE (creneau_actif_id)`**. Les `NULL` multiples sont autorisés : l'historique des annulations d'un créneau n'est pas limité, mais deux rendez-vous confirmés sur le même créneau sont impossibles.

**Déroulement** pour deux requêtes simultanées sur le créneau 2 (instances A et B) :

1. Chacune vérifie patient (REST) et créneau (REST).
2. Chacune tente `INSERT ... creneau_actif_id = 2`.
3. La base accepte la première et rejette la seconde (violation d'unicité, `DataIntegrityViolationException`).
4. La seconde transaction est annulée ; le service répond **409 Conflict**. Aucun événement n'est publié pour elle (publication après commit uniquement).

**Spécificités MySQL (InnoDB)** :

- Un index `UNIQUE` autorise plusieurs valeurs `NULL` : l'astuce `creneau_actif_id = NULL` après annulation fonctionne donc sans index partiel (que MySQL ne propose pas, contrairement à d'autres SGBD).
- Quand deux transactions insèrent la même clé en même temps, la seconde **attend** la fin de la première, puis échoue sur la clé dupliquée (code d'erreur MySQL 1062) : c'est le cas nominal, traduit en **409**.
- Dans le cas rare où le moteur détecte un interblocage (code 1213, ou un délai d'attente de verrou) entre insertions simultanées du même créneau, Spring le remonte sous forme de `ConcurrencyFailureException` ; le service le traite également comme un **409** (« créneau déjà réservé ou en cours de réservation ») plutôt que de renvoyer une erreur 500.

Un contrôle préalable `existsByCreneauActifId` donne une réponse rapide dans le cas courant, mais **seule la contrainte** garantit la règle sous concurrence.

## 5. Modèles et contrats par service

Conventions : JSON, dates ISO (`2026-12-03`), heures `09:00:00`. Toute erreur a le même format :

```json
{
  "timestamp": "2026-12-02T10:15:30.123Z",
  "status": 404,
  "erreur": "Not Found",
  "message": "Patient introuvable : 99",
  "details": []
}
```

Les codes `400` (données invalides, avec `details` par champ) et `500` s'appliquent à tous les services. Les en-têtes `X-User-Role` et `X-Patient-Id` sont posés par la passerelle après vérification du JWT (voir §7).

### 5.1 Service Patients (`patient-service`)

**Architecture logique** : `PatientController` (REST) → `PatientService` (règles, transactions) → `PatientRepository` (Spring Data JPA) → base `patient_db`. Validation Bean Validation sur `PatientRequest`.

**Modèle de données** – table `patients`

| Colonne | Type | Contraintes |
|---|---|---|
| `id` | BIGINT | clé primaire, `AUTO_INCREMENT` |
| `nom`, `prenom` | VARCHAR(80) | non nul |
| `date_naissance` | DATE | non nul, dans le passé |
| `telephone` | VARCHAR(20) | non nul, format téléphone |
| `email` | VARCHAR(120) | non nul, format courriel |
| `statut` | VARCHAR(10) | `ACTIF` ou `INACTIF`, non nul |

**API**

| Méthode | Chemin | Entrées | Exemple de réponse | Erreurs |
|---|---|---|---|---|
| POST | `/patients` | corps `{nom, prenom, dateNaissance, telephone, email, statut?}` | `201` + `Location` : `{"id":3,"nom":"Durand","prenom":"Chloé","dateNaissance":"1995-06-21","telephone":"0600000003","email":"chloe.durand@example.test","statut":"ACTIF"}` | 400 |
| GET | `/patients` | – | `200` : liste triée par nom | – |
| GET | `/patients/{id}` | chemin `id` | `200` : fiche (même format) | 403 (patient sur la fiche d'un autre), 404 |
| PUT | `/patients/{id}` | corps complet (comme POST) | `200` : fiche mise à jour | 400, 404 |
| PATCH | `/patients/{id}/statut` | corps `{"statut":"INACTIF"}` | `200` : fiche mise à jour | 400, 404 |

### 5.2 Service Praticiens (`praticien-service`)

**Architecture logique** : `PraticienController` → `PraticienService` → `PraticienRepository`, `CreneauRepository` → base `praticien_db`.

**Modèle de données**

Table `praticiens` : `id` (PK), `nom`, `prenom`, `specialite`, `site` (tous non nuls).

Table `creneaux` : `id` (PK), `date_creneau` (DATE), `heure_creneau` (TIME), `praticien_id` (FK vers `praticiens`, même base). Contrainte unique `(praticien_id, date_creneau, heure_creneau)` : pas de doublon d'horaire pour un praticien.

**API**

| Méthode | Chemin | Entrées | Exemple de réponse | Erreurs |
|---|---|---|---|---|
| POST | `/praticiens` | `{nom, prenom, specialite, site}` | `201` : `{"id":3,"nom":"Roux","prenom":"Anne","specialite":"Pédiatrie","site":"Site Paris Centre"}` | 400 |
| GET | `/praticiens` | – | `200` : liste | – |
| GET | `/praticiens/{id}` | `id` | `200` : `{"id":1,"nom":"Dubois","prenom":"Claire","specialite":"Médecine générale","site":"Site Paris Centre"}` | 404 |
| PUT | `/praticiens/{id}` | corps complet | `200` : fiche mise à jour | 400, 404 |
| POST | `/praticiens/{id}/creneaux` | `{date, heure}` (date aujourd'hui ou future) | `201` : `{"id":4,"date":"2027-01-15","heure":"14:00:00","praticienId":1,"praticien":{...}}` | 400, 404 (praticien), 409 (créneau déjà proposé) |
| GET | `/praticiens/{id}/creneaux` | `id` | `200` : liste triée par date/heure | 404 |
| GET | `/creneaux` | `praticienId` (optionnel) | `200` : liste | 404 si `praticienId` inconnu |
| GET | `/creneaux/{id}` | `id` | `200` : `{"id":1,"date":"2026-12-03","heure":"09:00:00","praticienId":1,"praticien":{"id":1,"nom":"Dubois",...}}` | 404 |

### 5.3 Service Rendez-vous (`rdv-service`)

**Architecture logique** : `RendezVousController` → `RendezVousService` (orchestration : vérifications REST puis écriture) → `RendezVousWriter` (transactions, publication d'événement) → `RendezVousRepository` → base `rdv_db`. Les clients `PatientClient` et `PraticienClient` appellent les autres services par leur nom Eureka, avec délais maximum (2 s de connexion, 4 s de lecture). `RendezVousEventPublisher` publie sur RabbitMQ après le commit.

**Modèle de données** – table `rendez_vous`

| Colonne | Type | Rôle |
|---|---|---|
| `id` | BIGINT | clé primaire |
| `patient_id` | BIGINT | référence logique vers Patients |
| `creneau_id` | BIGINT | référence logique vers Praticiens |
| `praticien_id`, `praticien_nom` | BIGINT, VARCHAR | copie figée |
| `date_rdv`, `heure_rdv` | DATE, TIME(6) | copie figée de l'horaire |
| `patient_nom`, `patient_prenom`, `patient_email` | VARCHAR | copie figée (contenu des événements) |
| `statut` | VARCHAR(10) | `CONFIRME` ou `ANNULE` |
| `date_creation`, `date_annulation` | DATETIME(6) | historique (UTC) |
| `creneau_actif_id` | BIGINT, **UNIQUE** | id du créneau tant que `CONFIRME`, `NULL` sinon (voir §4) |

**API**

| Méthode | Chemin | Entrées | Exemple de réponse | Erreurs |
|---|---|---|---|---|
| POST | `/rendez-vous` | `{"patientId":1,"creneauId":1}` | `201` + `Location` : `{"id":1,"patientId":1,"patientNom":"Martin","patientPrenom":"Alice","creneauId":1,"praticienId":1,"praticienNom":"Dr Claire Dubois","date":"2026-12-03","heure":"09:00:00","statut":"CONFIRME","dateCreation":"2026-12-02T10:15:30Z","dateAnnulation":null}` | 400 ; 403 (patient pour un autre) ; 404 (patient ou créneau) ; **409** (créneau déjà réservé) ; 422 (patient inactif) ; 503 (Patients ou Praticiens indisponible) |
| POST | `/rendez-vous/{id}/annulation` | `id` | `200` : rendez-vous avec `"statut":"ANNULE"` et `dateAnnulation` renseignée | 403, 404, 409 (déjà annulé) |
| GET | `/rendez-vous/{id}` | `id` | `200` : rendez-vous | 403, 404 |
| GET | `/rendez-vous` | `patientId`, `statut` (`CONFIRME`/`ANNULE`), `du`, `au` (dates ISO sur la date du rendez-vous) – tous optionnels | `200` : liste triée du plus récent au plus ancien | 400, 403 |
| GET | `/rendez-vous/creneaux-occupes` | – | `200` : `[1,2]` | – |

### 5.4 Service Notifications (`notification-service`)

**Architecture logique** : `RendezVousEventConsumer` (`@RabbitListener`) → `NotificationService` (idempotence, envoi) → `CourrielSimuleSender` et `PushSender` (`FcmPushSender` ou `SimulatedPushSender`) → `NotificationRepository` → base `notification_db`.

**Modèle de données** – table `notifications` (journal et garde d'idempotence)

| Colonne | Type | Rôle |
|---|---|---|
| `id` | BIGINT | clé primaire |
| `event_id` | VARCHAR(64), **UNIQUE** | identifiant de l'événement : un même événement ne produit qu'une ligne |
| `type` | VARCHAR(40) | `RendezVousConfirme` / `RendezVousAnnule` |
| `rendez_vous_id`, `patient_id` | BIGINT | références logiques |
| `destinataire`, `objet`, `contenu` | VARCHAR | courriel simulé |
| `statut_courriel`, `statut_push`, `detail_push` | VARCHAR | résultat des envois (`ENVOYE`, `ECHEC`) |
| `cree_le` | DATETIME(6) | date de traitement (UTC) |

**API** (lecture seule, réservée au secrétariat)

| Méthode | Chemin | Entrées | Exemple de réponse | Erreurs |
|---|---|---|---|---|
| GET | `/notifications` | `rendezVousId` (optionnel) | `200` : `[{"id":1,"eventId":"6f1c…","type":"RendezVousConfirme","rendezVousId":1,"patientId":1,"destinataire":"alice.martin@example.test","objet":"SantéPlus – Rendez-vous confirmé","statutCourriel":"ENVOYE","statutPush":"ENVOYE","detailPush":"simulé","creeLe":"2026-12-02T10:15:31Z"}]` | – |

Le **message poussé** reste générique : « Votre rendez-vous a été mis à jour. Ouvrez votre espace patient pour le consulter. » Aucune donnée médicale ou nominative n'est placée dans la notification mobile.

### 5.5 Service composite (`composite-service`)

Sans base de données. Il appelle Patients, Praticiens et Rendez-vous par REST (RestClient équilibré via Eureka).

| Méthode | Chemin | Entrées | Exemple de réponse | Erreurs |
|---|---|---|---|---|
| GET | `/dashboard/{patientId}` | `patientId` | `200` : `{"patient":{...},"prochainsRendezVous":[{"rendezVous":{...},"praticien":{"id":1,"nom":"Dubois","specialite":"Médecine générale","site":"Site Paris Centre",...}}],"praticiens":[{...}],"avertissements":[],"genereLe":"2026-12-02T10:16:00Z"}` | 404 (patient), 503 (Patients ou Rendez-vous indisponible) |
| GET | `/dashboard/{patientId}/historique` | `du`, `au` (période, sur la date du rendez-vous), `statut` (`CONFIRME`/`ANNULE`) | `200` : `{"patientId":1,"du":"2026-01-01","au":"2030-12-31","statut":"ANNULE","total":1,"rendezVous":[...],"avertissements":[]}` | 400 (statut invalide, `au` avant `du`), 404, 503 |
| GET | `/disponibilites` | `praticienId` (optionnel) | `200` : `[{"creneauId":1,"date":"2026-12-03","heure":"09:00:00","praticienId":1,"praticien":{...},"disponible":true}]` | 503 |

**Dégradation gracieuse** : Patients et Rendez-vous sont indispensables au tableau de bord (503 si l'un est en panne). Praticiens est **facultatif** : s'il est injoignable, le tableau de bord est renvoyé quand même, sans les détails des praticiens, avec un message dans `avertissements`.

## 6. Événements, routage et file du consommateur

**Contenu commun** des deux événements (JSON, `Content-Type: application/json`, message persistant, `message-id` = `eventId`) :

```json
{
  "eventId": "6f1c2c1e-9a58-4d0b-8f4e-0d1f5d2a7b11",
  "type": "RendezVousConfirme",
  "occurredAt": "2026-12-02T10:15:30.123Z",
  "rendezVousId": 1,
  "patientId": 1,
  "patientNom": "Martin",
  "patientPrenom": "Alice",
  "patientEmail": "alice.martin@example.test",
  "creneauId": 1,
  "praticienId": 1,
  "praticienNom": "Dr Claire Dubois",
  "date": "2026-12-03",
  "heure": "09:00:00"
}
```

`type` vaut `RendezVousConfirme` ou `RendezVousAnnule`. Le contenu est suffisant pour que Notifications n'ait **aucun appel synchrone** à faire : le traitement reste indépendant.

**Topologie RabbitMQ**

| Élément | Valeur |
|---|---|
| Exchange | `rendezvous.events` (topic, durable) |
| Routing keys | `rendezvous.confirme`, `rendezvous.annule` |
| File du consommateur | `notifications.rendezvous.queue` (durable), liée par `rendezvous.*` |
| Dead-letter | exchange `rendezvous.events.dlx` → file `notifications.rendezvous.dlq` |
| Acquittement | automatique après succès du listener ; 3 tentatives (1 s) puis rejet vers la DLQ |

Le service Rendez-vous **et** le service Notifications déclarent la même topologie : la file existe dès que Rendez-vous démarre, donc les messages ne sont jamais perdus même si Notifications n'a pas encore démarré ou est arrêté (scénario C).

**Publication** : après le **commit** de la transaction (`@TransactionalEventListener(AFTER_COMMIT)`). Un rendez-vous refusé (409) ne produit donc aucun événement.

**Idempotence** (« éviter un second envoi si le même événement est reçu deux fois ») :

1. À la réception, Notifications cherche `eventId` dans `notifications`.
2. S'il existe, l'événement est ignoré (aucun courriel, aucun push).
3. Sinon, il insère la ligne (contrainte `UNIQUE (event_id)`) **avant** d'envoyer. Si deux instances reçoivent le même événement simultanément, la seconde échoue sur la contrainte et acquitte sans envoyer.
4. Le push est « au mieux » : son échec est journalisé (`statut_push = ECHEC`) sans rejouer le courriel déjà envoyé.

## 7. Passerelle API

**Routage** (`GatewayRoutesConfig`, Spring Cloud Gateway Server MVC, comme dans le TP) :

| Chemin | Service (nom Eureka) |
|---|---|
| `/patients/**` | `patient-service` |
| `/praticiens/**`, `/creneaux/**` | `praticien-service` |
| `/rendez-vous/**` | `rdv-service` |
| `/dashboard/**`, `/disponibilites/**` | `composite-service` |
| `/notifications/**` | `notification-service` |
| `/auth/login` | traité par la passerelle elle-même |

**Authentification** : `POST /auth/login` (`{"username","password"}`) renvoie un JWT HS256 signé (120 min) contenant `sub`, `role` (`SECRETARIAT` ou `PATIENT`) et `patientId`. Toutes les autres routes exigent `Authorization: Bearer <jeton>` (sinon 401). Comptes de démonstration : `secretariat/secret123`, `patient1/patient123` (patient 1), `patient2/patient123` (patient 2).

**Autorisation**

| Rôle | Droits |
|---|---|
| `SECRETARIAT` | Toutes les routes |
| `PATIENT` | Sa propre fiche (`GET /patients/{son id}`), son tableau de bord et son historique (`/dashboard/{son id}/...`), catalogue en lecture (`/praticiens`, `/creneaux`, `/disponibilites`), réservation et annulation ; **jamais** les données d'un autre patient ni `/notifications` (403) |

Après vérification du jeton, la passerelle **supprime** tout en-tête `X-User-*` envoyé par le client et pose `X-User-Name`, `X-User-Role`, `X-Patient-Id` (impossible d'usurper un autre patient). Le service Rendez-vous complète le contrôle : un patient ne peut réserver que pour lui-même, annuler ou consulter que ses propres rendez-vous, et sa liste est automatiquement filtrée sur son identifiant.

**Limite de débit** : `POST /rendez-vous` est limité à 10 requêtes par utilisateur et par minute (fenêtre fixe, configurable) ; au-delà : **429** avec en-tête `Retry-After`.

**CORS** : seule la passerelle répond aux pré-requêtes pour l'origine `http://localhost:4200`.

*Hypothèse de déploiement* : les services internes ne sont pas exposés aux clients (réseau privé) ; ils font confiance aux en-têtes posés par la passerelle.

## 8. Effet d'une panne

### 8.1 Sur un appel REST (synchrone)

L'appelant **attend** la réponse : la panne se voit immédiatement dans la requête.

| Panne | Effet | Comportement retenu |
|---|---|---|
| Patients ou Praticiens arrêté pendant une réservation | La vérification est impossible ; la réservation ne peut pas être acceptée sans elle | Délai maximum (2 s/4 s) puis **503** explicite ; rien n'est écrit en base |
| Aucune instance enregistrée dans Eureka | Le load balancer lève « No instances available » | **503** |
| Praticiens arrêté pendant le tableau de bord | Information facultative manquante | Réponse **200** dégradée avec `avertissements` |
| Patients ou Rendez-vous arrêté pendant le tableau de bord | Donnée indispensable manquante | **503** |
| Une instance de Rendez-vous arrêtée sur deux | Eureka retire l'instance après expiration du bail | Les autres instances continuent ; la contrainte en base garde la règle |

La panne se **propage** vers l'appelant (couplage temporel) : c'est le coût de la synchronisation, et la raison pour laquelle on la limite aux vérifications nécessaires.

### 8.2 Sur un traitement asynchrone (RabbitMQ)

Le producteur **n'attend pas** le consommateur : la panne est **absorbée par la file**.

| Panne | Effet | Comportement retenu |
|---|---|---|
| Notifications arrêté | La réservation réussit normalement (HTTP 201) ; le message reste `ready` dans `notifications.rendezvous.queue` | Au redémarrage, le message est livré et la notification envoyée (scénario C) |
| Message reçu deux fois (redélivrance) | Risque de double envoi | Ignoré grâce à `eventId` unique |
| Échec répété du traitement | Message empoisonné | 3 tentatives puis dead-letter queue |
| RabbitMQ arrêté au moment de la publication | L'événement n'est pas publié ; la réservation, déjà validée, reste valide | Erreur journalisée. **Limite connue** : événement perdu. Amélioration : patron *transactional outbox* |

En résumé : REST donne une **réponse immédiate mais dépendante** de la disponibilité de l'autre service ; l'asynchrone donne un **traitement différé mais découplé**, au prix d'une cohérence à terme (la notification arrive plus tard).

## 9. Jeu de données et scénarios de démonstration

**Jeu de données** (chargé au premier démarrage) : 2 patients (Alice Martin id 1, Bruno Lefevre id 2), 2 praticiens (Dr Claire Dubois – médecine générale, Dr Karim Benali – cardiologie), 3 créneaux (1 et 2 chez Dr Dubois le lendemain à 9 h et 9 h 30 ; 3 chez Dr Benali le surlendemain à 10 h). Les dates sont calculées à partir du jour de démarrage.

| Scénario | Étapes | Résultat attendu |
|---|---|---|
| **A. Réserver puis consulter** | Patient 1 réserve le créneau 1 via la passerelle ; consulte son tableau de bord ; secrétariat consulte les notifications | `201` ; le rendez-vous apparaît dans « prochains rendez-vous » ; courriel simulé et push (FCM ou simulé) journalisés |
| **B. Conflit puis annulation** | Patients 1 et 2 demandent le créneau 2 simultanément ; annulation du rendez-vous confirmé ; nouvelle réservation | Un `201` et un **`409`** ; annulation `200` ; nouvelle réservation `201` |
| **C. Interrompre Notifications** | Arrêt de Notifications ; confirmation d'un rendez-vous (créneau 3) ; contrôle de la file ; redémarrage | `201` malgré l'arrêt ; `messages_ready = 1` dans RabbitMQ ; après redémarrage, notification envoyée et `messages_ready = 0` |

Les requêtes sont envoyées à la main avec Postman vers la passerelle (`http://localhost:8080`), après connexion par `POST /auth/login` et avec le jeton obtenu dans l'en-tête `Authorization: Bearer`. Le détail des requêtes figure dans le README.

## 10. Limites et améliorations possibles

- Perte possible d'un événement si RabbitMQ tombe juste après le commit (→ *transactional outbox*).
- Authentification de démonstration : comptes en mémoire, mots de passe en clair dans la configuration (→ fournisseur d'identité, mots de passe hachés).
- Limiteur de débit en mémoire de la passerelle : par instance de passerelle (→ Redis pour un quota partagé).
- Pas de disjoncteur : seuls des délais maximum protègent les appels REST (→ Resilience4j : circuit breaker, retry).
- Une seule instance de passerelle, un seul Eureka et un seul serveur MySQL (→ redondance, réplication).
- Les copies figées dans Rendez-vous ne suivent pas les modifications ultérieures de la fiche patient ou praticien (choix assumé : historique fidèle à la date de réservation).
