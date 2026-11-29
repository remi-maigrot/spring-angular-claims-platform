# Plateforme de gestion des sinistres

[![CI](https://github.com/remi-maigrot/spring-angular-claims-platform/actions/workflows/ci.yml/badge.svg)](https://github.com/remi-maigrot/spring-angular-claims-platform/actions/workflows/ci.yml)

Application web où les assurés déclarent leurs sinistres auto et habitation, où les gestionnaires les instruisent jusqu'à l'indemnisation et où les administrateurs gèrent les comptes et suivent l'activité.

## Périmètre fonctionnel

**Assuré**
- Consulte ses contrats : objet assuré, période de couverture, plafond, franchise, état (en cours, échu, résilié).
- Déclare un sinistre sur un de ses contrats : date, nature, description, montant estimé, pièces jointes (PDF, JPEG, PNG, 10 Mo par fichier). La déclaration est refusée si le contrat est résilié, si la date est hors de la période de couverture ou dans le futur, ou si la nature du sinistre n'est pas couverte par ce type de contrat.
- Suit ses dossiers : statut, historique, pièces, montant de l'indemnité une fois l'acceptation définitive.
- Répond à une demande de pièces en ajoutant des documents puis en renvoyant le dossier au gestionnaire.

**Gestionnaire**
- Consulte la file des sinistres avec pagination, tri et filtres (référence, statuts, type de contrat, non attribués, mes dossiers).
- Prend en charge un dossier déclaré, ce qui le passe en instruction.
- Demande des pièces complémentaires, accepte en saisissant le montant des dommages retenu, refuse avec un motif, enregistre le versement, clôt le dossier.
- L'indemnité est calculée par le serveur : montant retenu moins la franchise, puis plafonné au plafond du contrat. Au-delà de 10 000 € (paramétrable), l'acceptation reste en attente jusqu'à la validation d'un second gestionnaire, différent de celui qui l'a proposée.
- Seul le gestionnaire en charge d'un dossier peut agir dessus, à l'exception de la validation en second regard.

**Administrateur**
- Crée des comptes avec un mot de passe initial, modifie le rôle, active ou désactive un compte. Il ne peut pas se retirer ses propres droits, et un titulaire de contrats garde le rôle d'assuré.
- Consulte les statistiques sur une période : volumes par statut, par type de contrat et par mois, délai moyen entre déclaration et décision, taux d'acceptation, indemnités versées.
- Lance à la demande le traitement de relance et consulte l'historique de ses exécutions.
- N'a pas accès au contenu des dossiers de sinistre.

**Traitement de nuit** : chaque nuit à 2 h (heure de Paris), les dossiers en attente de pièces depuis 15 jours font l'objet d'une relance, et ceux sans réponse depuis 30 jours sont clos automatiquement. Chaque exécution produit un rapport (dossiers examinés, clos, relancés, durée, erreurs).

| File des sinistres | Instruction avec validation en second regard | Tableau de bord administrateur |
|---|---|---|
| ![File des sinistres](docs/screenshots/file-des-sinistres.png) | ![Instruction d'un dossier](docs/screenshots/instruction-double-validation.png) | ![Tableau de bord](docs/screenshots/tableau-de-bord-admin.png) |

## Architecture

```mermaid
flowchart LR
    browser[Navigateur<br/>Angular 18]
    subgraph frontend [Conteneur frontend]
        nginx[nginx<br/>fichiers statiques + proxy /api]
    end
    subgraph backend [Conteneur backend]
        api[Spring Boot<br/>controller / service / repository / domain]
        batch[Spring Batch<br/>relance et clôture]
    end
    db[(PostgreSQL 16)]
    files[(Volume<br/>pièces jointes)]

    browser -->|HTTP, JWT Bearer| nginx
    nginx -->|/api| api
    api --> db
    batch --> db
    api --> files
```

Le backend est découpé par domaine (`claim`, `contract`, `user`, `followup`, `statistics`, `auth`) ; chaque domaine contient celles des couches `web`, `service`, `repository` et `domain` dont il a besoin, plus `storage` pour les pièces jointes et `batch` pour le traitement de nuit. Les paquets transverses sont `security` (JWT, résolution de l'utilisateur courant) et `common` (erreurs RFC 7807, pagination, configuration). Le frontend suit le même découpage : `core` (authentification, intercepteur, mise en page), `claims` (modèles, services et composants partagés autour du sinistre) et `features` (un dossier par rôle).

## Cycle de vie d'un sinistre

```mermaid
stateDiagram-v2
    [*] --> DECLARED : déclaration (assuré)
    DECLARED --> UNDER_REVIEW : prise en charge (gestionnaire)
    UNDER_REVIEW --> DOCUMENTS_REQUESTED : demande de pièces
    DOCUMENTS_REQUESTED --> UNDER_REVIEW : réponse de l'assuré
    DOCUMENTS_REQUESTED --> CLOSED : clôture automatique après 30 jours
    UNDER_REVIEW --> ACCEPTED : acceptation, validée en second regard au-delà du seuil
    UNDER_REVIEW --> REJECTED : refus
    ACCEPTED --> INDEMNIFIED : versement enregistré
    REJECTED --> CLOSED : clôture
    INDEMNIFIED --> CLOSED : clôture
    CLOSED --> [*]
```

Correspondance avec les statuts métier : `DECLARED` déclaré, `UNDER_REVIEW` en instruction, `DOCUMENTS_REQUESTED` pièces demandées, `ACCEPTED` accepté, `REJECTED` refusé, `INDEMNIFIED` indemnisé, `CLOSED` clos.

Les transitions autorisées sont définies dans `ClaimStatus` et vérifiées par l'agrégat `Claim` ; toute autre transition est refusée avec une erreur 409. La transition `DOCUMENTS_REQUESTED → CLOSED` n'est ouverte qu'au traitement de nuit. Chaque transition ajoute une ligne à l'historique : auteur (vide pour le traitement automatique), date, ancien et nouveau statut, commentaire. Une acceptation en attente de second regard ne change pas le statut : le dossier reste en instruction et la proposition est portée par le dossier.

## Choix techniques

- **Spring Boot 3.5 / Java 21.** Java 21 est la version LTS courante et Spring Boot 3.5 la dernière ligne 3.x. Les records servent pour les DTO, les commandes et la configuration typée.
- **Découpage par domaine puis par couche.** Chaque fonctionnalité reste dans un seul dossier, et les couches restent visibles à l'intérieur.
- **Spring Security en resource server JWT (HS256).** Le support OAuth2 de Spring émet et valide les tokens, sans filtre maison ni bibliothèque JWT supplémentaire. Le token dure une heure et la clé vient de la variable `JWT_SECRET`, refusée au démarrage si elle fait moins de 256 bits.
- **Contrôle d'accès dans les services.** `ClaimAccessService` est le seul point de chargement d'un sinistre pour un utilisateur. Un assuré qui demande le dossier d'un autre reçoit un 404, identique à celui d'un dossier inexistant, pour qu'on ne puisse pas deviner les références. Les filtres de liste ne peuvent pas élargir ce périmètre : le serveur force le titulaire pour un assuré.
- **Règles métier dans l'agrégat.** `Claim` porte les transitions, le calcul d'indemnité (`IndemnityCalculator`) et la double validation, ce qui permet de les tester sans Spring ni base. Les services orchestrent : chargement, droits, horloge, persistance.
- **Erreurs au format RFC 7807.** Toutes les erreurs, y compris 401 et 403 levées avant Spring MVC, renvoient un `ProblemDetail`. Les violations de règles métier portent un `code` stable (`CONTRACT_TERMINATED`, `SAME_HANDLER_APPROVAL`…) que le client peut exploiter, et les erreurs de validation listent les champs en cause.
- **Verrouillage optimiste.** Le `@Version` sur le sinistre transforme deux actions simultanées en un 409 explicite au lieu d'un écrasement silencieux.
- **Flyway pour tout le schéma.** Les tables métier et les tables de métadonnées Spring Batch sont versionnées. Les données de démonstration sont dans un emplacement séparé (`db/demo`), chargé par défaut dans docker compose et désactivable par variable d'environnement. Leurs dates sont relatives au premier démarrage pour rester cohérentes dans le temps.
- **MapStruct avec `unmappedTargetPolicy=ERROR`.** Un champ ajouté à un DTO sans mapping casse la compilation au lieu de partir à `null`.
- **Pièces jointes sur disque derrière une interface `DocumentStorage`.** Le type est contrôlé sur les premiers octets du fichier et non sur l'extension. Le nom de stockage est un UUID, et un fichier écrit est supprimé si la transaction échoue. Passer à un stockage objet ne touche qu'une classe.
- **Spring Batch pour la relance.** Les métadonnées d'exécution fournissent le rapport sans table supplémentaire. Chaque étape prend un instantané des identifiants éligibles au démarrage puis revérifie chaque dossier avant d'agir, ce qui évite de sauter des lignes en paginant sur un ensemble qui se réduit et couvre le cas d'un assuré qui répond pendant l'exécution.
- **Statistiques en SQL.** Les agrégations sont faites par PostgreSQL via `NamedParameterJdbcTemplate` ; charger les entités pour compter en Java n'apporterait rien.
- **Angular 18 en composants standalone, signals et formulaires réactifs typés.** L'état des écrans est porté par des signals, les appels HTTP restent en RxJS. Un intercepteur ajoute le token et renvoie vers la connexion sur un 401. Les guards de rôle ne servent qu'au confort de navigation : le serveur applique les mêmes règles.
- **Commandes autorisées calculées par le serveur.** Le détail d'un sinistre contient `allowedActions`, que le client utilise pour afficher les boutons. L'interface n'a pas à dupliquer les règles de droits et de statut.
- **nginx devant le frontend.** Il sert l'application et relaie `/api` vers le backend, donc une seule origine et pas de configuration CORS.
- **Testcontainers.** Les tests d'intégration tournent sur un vrai PostgreSQL 16, avec les migrations Flyway, et partagent un seul conteneur et un seul contexte Spring.

## Lancer le projet

Prérequis : Docker avec Docker Compose v2.

```bash
cp .env.example .env
docker compose up --build
```

L'application est servie sur http://localhost:4200, l'API et sa documentation OpenAPI sur http://localhost:8080/swagger-ui.html. Les ports se changent dans `.env` (`FRONTEND_PORT`, `BACKEND_PORT`, `POSTGRES_PORT`). Les valeurs de `.env.example` conviennent à un poste local ; pour tout environnement partagé, générer un nouveau `JWT_SECRET` (`openssl rand -base64 48`) et un nouveau mot de passe de base.

Comptes de démonstration, tous avec le mot de passe `Demo2026!` :

| Rôle | Email | Ce qu'on y trouve |
|---|---|---|
| Assuré | `claire.dubois@example.com` | deux contrats en cours, dossiers dans plusieurs statuts |
| Assuré | `thomas.girard@example.com` | un contrat résilié, une demande de pièces en cours |
| Gestionnaire | `julien.mercier@horizon-assurances.example` | auteur d'une acceptation en attente de second regard |
| Gestionnaire | `sophie.lambert@horizon-assurances.example` | peut valider l'acceptation proposée par Julien Mercier |
| Gestionnaire | `karim.benali@horizon-assurances.example` | dossiers en instruction, une demande de pièces récente |
| Administrateur | `nathalie.fournier@horizon-assurances.example` | statistiques, comptes, traitement de relance |

Le jeu de démonstration contient un dossier en attente de pièces depuis 17 jours et un autre depuis 32 jours : lancer le traitement depuis l'écran Traitements relance le premier et clôt le second.

Pour repartir d'une base sans données de démonstration, mettre `FLYWAY_LOCATIONS=classpath:db/migration` dans `.env` et supprimer les volumes (`docker compose down -v`). Aucun compte n'existe alors : le premier administrateur doit être inséré directement en base, avec un mot de passe haché en BCrypt (préfixe `{bcrypt}`).

## Lancer les tests

Backend (JDK 21 requis, Docker démarré pour Testcontainers) :

```bash
cd backend
./mvnw verify        # formatage Spotless, tests unitaires (Surefire) et d'intégration (Failsafe)
```

Frontend :

```bash
cd frontend
npm ci
npm run lint
npm run format:check
npm run test:ci      # Karma, Chrome headless
```

Tests end-to-end Playwright, sur la stack complète :

```bash
cp .env.example .env
docker compose up -d --build --wait
cd frontend
npx playwright install chromium
npm run e2e
```

Les scénarios créent leurs propres dossiers et peuvent être rejoués sur la même base. `E2E_BASE_URL` permet de viser une autre adresse que http://localhost:4200.

La CI GitHub Actions (`.github/workflows/ci.yml`) exécute ces trois niveaux à chaque push, puis construit les images et lance les tests end-to-end sur la stack. Le fichier `.gitlab-ci.yml` décrit le même pipeline avec Docker-in-Docker.

Couverture des tests de contrôle d'accès : `ClaimAccessControlIT` vérifie qu'un assuré ne peut ni lire, ni lister, ni télécharger, ni compléter le dossier d'un autre assuré, ni déclarer sur son contrat ; `AuthenticationIT` couvre les 401 et 403 ; `access-control.spec.ts` rejoue le cas depuis le navigateur.

## Limites connues et hors périmètre

- **Contrats** : ils ne viennent que des données de démonstration. La souscription, la modification et la résiliation de contrats ne sont pas traitées.
- **Session** : pas de refresh token. Le token d'accès est conservé en `sessionStorage`, exposé en cas de faille XSS ; un cookie HttpOnly l'éviterait mais imposerait une protection CSRF. Le rôle est lu dans le token : un compte désactivé ou dont le rôle change garde ses anciens droits jusqu'à l'expiration du token (une heure au plus).
- **Mots de passe** : pas de réinitialisation ni de changement par l'utilisateur, et pas d'obligation de changer le mot de passe initial.
- **Notifications** : la relance est journalisée par `LoggingPolicyholderNotifier` ; l'envoi d'emails ou de SMS n'est pas branché.
- **Planification** : le traitement de nuit suppose une seule instance du backend. Plusieurs instances demanderaient un verrou distribué (ShedLock par exemple). Le lancement manuel est synchrone, ce qui convient au volume de dossiers concernés.
- **Pièces jointes** : stockage sur un volume local, sans analyse antivirus ni suppression de pièce par l'assuré.
- **Documentation de l'API** : Swagger UI et `/v3/api-docs` sont publics, ce qui convient à un poste de développement mais pas à une exposition sur Internet.
- **Gestionnaires** : pas de réattribution d'un dossier d'un gestionnaire à un autre.
- **Interface** : en français uniquement, sans mécanisme d'internationalisation ; pas de mise à jour en temps réel quand un collègue modifie le dossier affiché (le serveur renvoie alors un 409).
- **Pipeline GitLab** : fourni pour parité mais pas exécuté, faute d'instance GitLab ; seul le pipeline GitHub Actions est vérifié.
