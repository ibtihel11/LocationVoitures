# API de location de voitures (Spring Boot 3 / Java 17)

API REST de gestion d'une agence de location : agences, catégories, véhicules, clients, réservations,
contrats (remise / retour), paiements, maintenance, tarifs saisonniers, statistiques.
Sécurité JWT (accès court + rafraîchissement), rôles ADMIN / AGENT / GESTIONNAIRE_FLOTTE / CLIENT.

## Démarrage rapide

Prérequis : JDK 17+ (Maven est téléchargé automatiquement par le wrapper `mvnw`), MySQL 8 (ou `docker compose up -d`, qui lance aussi MailHog).

```bash
docker compose up -d          # MySQL :3306 + MailHog (SMTP :1025, interface http://localhost:8025)
./mvnw spring-boot:run     # Windows : mvnw.cmd spring-boot:run
```

* Swagger UI : http://localhost:8080/swagger-ui.html (bouton **Authorize** : coller le jeton d'accès)
* Compte administrateur créé au premier lancement : `admin` / `Admin@12345` (**à changer**, voir `app.admin.*`)
* Données de démonstration (2 agences, 4 catégories, 5 véhicules, options, tarifs) : `app.seed-demo=true`
* Tests : `./mvnw test` (Windows : `mvnw.cmd test`) (profil `test`, base H2 en mémoire, aucun MySQL requis)

Toute la configuration est dans `src/main/resources/application.properties` (base de données, secret JWT,
durées des jetons, origines CORS, frais de transfert, seuil de révision, SMTP, cron des rappels).
**Changer `app.jwt.secret` en production** (32 caractères minimum).

## Architecture

```
com.agence.location
├── entities        entités JPA + enums (relations 1..1, 1..N, N..N, chargement LAZY)
├── dao             interfaces Spring Data (@EntityGraph, Specifications)
├── dto             request/ (CreateReservationRequest...) et response/ (ReservationResponse...), validation/ (contraintes)
├── mapper          mappers MapStruct
├── service         interfaces/ et impl/ (règles de gestion R1 à R10)
├── controller      contrôleurs REST /api/v1/...
├── security        JWT, filtre OncePerRequestFilter, expressions @PreAuthorize (bean "ownership")
├── exception       exceptions métier + @RestControllerAdvice
└── config          CORS, OpenAPI, initialisation des données
```

Les entités ne sont jamais exposées : requêtes et réponses utilisent des DTO distincts (records) convertis par MapStruct.
Le problème N+1 est évité par des `@EntityGraph` sur les lectures (réservation avec ses options, recherches paginées,
historique), les associations étant en `LAZY`.

## Règles de gestion : où elles sont implémentées

| Règle | Implémentation |
|---|---|
| R1 chevauchement / maintenance | `ReservationServiceImpl.verifierDisponibilite`, requêtes `existeChevauchement` ; revérifié à la confirmation (`PaiementServiceImpl`) |
| R2 âge 21 ans, permis > 2 ans (> 3 ans SUV/UTILITAIRE) | `ReservationServiceImpl.verifierConducteur` |
| R3 durée 1 à 30 jours, pas de passé | `TarificationServiceImpl.validerPeriode` (+ `@Future`, `@PeriodeValide` sur le DTO) |
| R4 tarification | `TarificationServiceImpl.calculer` (coefficient saisonnier jour par jour, options, remises 10 % / 15 %) |
| R5 cycle de vie | `PaiementServiceImpl` (acompte → CONFIRMEE), `ContratServiceImpl` (EN_COURS, TERMINEE), `TransitionInvalideException` (422) |
| R6 annulation | `ReservationServiceImpl.annuler` (> 72 h : 100 %, 72–24 h : 50 %, < 24 h : 0 %, remboursement enregistré) |
| R7 retour : retard, km | `ContratServiceImpl.retournerVehicule` (1,5 × tarif par jour entamé ; 0,20 €/km au-delà de 200 km/jour ; km retour ≥ km départ) |
| R8 retour : statut, km, révision | idem : véhicule DISPONIBLE, km mis à jour, passage en MAINTENANCE (+ fiche de maintenance) à chaque multiple de 15 000 km franchi |
| R9 transfert d'agence | idem : le véhicule change d'agence, frais `app.metier.frais-transfert` |
| R10 suppression logique | colonne `supprime` sur clients et véhicules, aucune suppression physique |

E-mails : confirmation à la création de la réservation, rappels la veille du départ et la veille du retour
(`RappelScheduler`, `@Scheduled`, tous les jours à 9 h, configurable). Les messages partent après validation de la
transaction et un échec d'envoi n'annule jamais l'opération métier.

## Endpoints principaux

| Méthode | URI | Description |
|---|---|---|
| POST | `/api/auth/register` `/login` `/refresh` | inscription client, connexion, nouveau jeton |
| GET | `/api/v1/vehicules/disponibles?agenceId=1&debut=2025-07-01&fin=2025-07-08&categorie=SUV` | véhicules disponibles + prix |
| POST | `/api/v1/reservations/simulation` | prix sans enregistrement |
| POST | `/api/v1/reservations` | création (EN_ATTENTE) |
| GET | `/api/v1/reservations?clientId=&statut=&du=&au=&page=0&size=10&sort=dateDebut,desc` | recherche paginée |
| POST | `/api/v1/paiements` | enregistrer un paiement (acompte 30 % ⇒ CONFIRMEE) |
| PATCH | `/api/v1/reservations/{id}/annulation` | annulation |
| POST | `/api/v1/reservations/{id}/contrat` | remise du véhicule (EN_COURS) |
| POST | `/api/v1/contrats/{id}/retour` | retour du véhicule (TERMINEE) |
| GET | `/api/v1/clients/{id}/historique` | historique de location d'un client |
| GET | `/api/v1/vehicules/{id}/maintenances` | historique de maintenance |
| GET | `/api/v1/statistiques` | statistiques (ADMIN : tout, GESTIONNAIRE_FLOTTE : flotte) |

Autres ressources : `/utilisateurs`, `/agences`, `/categories`, `/options`, `/tarifs`, `/clients`, `/vehicules`
(CRUD) et `PATCH /vehicules/maintenances/{id}/fin`. Le détail complet est dans Swagger UI.

### Scénario type

1. `POST /api/auth/register` (client) puis `GET /api/v1/vehicules/disponibles?...`
2. `POST /api/v1/reservations/simulation` puis `POST /api/v1/reservations`
3. Un agent (créé par l'ADMIN via `POST /api/v1/utilisateurs`, rôle AGENT + `agenceId`) enregistre l'acompte
   `POST /api/v1/paiements` ⇒ la réservation passe à CONFIRMEE
4. Le jour J : `POST /api/v1/reservations/{id}/contrat`, puis au retour `POST /api/v1/contrats/{id}/retour`

## Droits (@PreAuthorize)

Appliqués selon la matrice du sujet. Un client n'accède jamais aux données d'un autre client et un agent n'agit que sur
les réservations de son agence (départ ou retour) : voir le bean `ownership` (`security/OwnershipSecurity`), utilisé
par exemple dans `@PreAuthorize("@ownership.canReadReservation(#id)")`.
API sans état (`SessionCreationPolicy.STATELESS`), CSRF désactivé, CORS ouvert aux origines `app.cors.allowed-origins`
(par défaut `http://localhost:4200`, Angular).

## Choix d'interprétation (points que le sujet laisse ouverts)

* **Jours facturés** : toute tranche de 24 h entamée compte ; la remise de durée s'applique au sous-total (base + options).
* **Permis « plus de N ans »** : comparaison stricte (un permis de exactement 2 ans est refusé).
* **Acompte** : les versements d'acompte se cumulent ; la réservation passe à CONFIRMEE dès que 30 % du montant est atteint.
  Au moment de la confirmation, la disponibilité (R1) est revérifiée : seules les réservations CONFIRMEE/EN_COURS bloquent un véhicule.
* **Contrats** : conformément à la matrice, seul l'AGENT de l'agence crée la remise et le retour ; l'ADMIN et le
  GESTIONNAIRE_FLOTTE sont en lecture.
* **Lecture des référentiels** : `GET /agences`, `/categories`, `/options` sont ouverts à tout utilisateur connecté
  (un client doit connaître les agences pour chercher un véhicule) ; leur modification reste réservée à l'ADMIN.
* **Caution** : elle est enregistrée comme paiement (type CAUTION) mais sa restitution n'est pas automatisée.
* **Rafraîchissement** : jetons sans état, donc pas de révocation côté serveur avant expiration.

## État de la vérification

Ce projet a été écrit dans un environnement sans accès aux dépôts Maven : **il n'a pas pu être compilé ni testé
là-bas** (seule une vérification syntaxique `javac` a été faite). Au premier `mvnw test` chez vous, une correction
mineure (import, nom de propriété) reste possible ; les tests unitaires couvrent R3, R4, R6, R7, R8 et les validateurs,
et `LocationVoituresApplicationTests` démarre le contexte complet sur H2.
