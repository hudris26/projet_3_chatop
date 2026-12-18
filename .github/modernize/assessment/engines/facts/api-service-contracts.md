# API et contrats de communication entre services

L’application expose neuf endpoints REST synchrones sous `/api`, utilisés par le client Angular. Les requêtes sont traitées par une API Spring Boot et les données sont enregistrées dans MySQL ; les images des locations sont stockées sur le système de fichiers local.

## Catalogue des services

| Service | Port | Catégorie | Rôle |
|---|---:|---|---|
| Client Angular | 4200 | Client | Interface web pour l’authentification et les locations |
| Backend ChaTop | 8080 | Couche API / Métier | Authentification, locations, messages et recherche d’utilisateurs |
| MySQL | 3306 | Infrastructure | Stockage relationnel des données de l’application |

Le README Angular mentionne Mockoon comme serveur fictif de développement, mais le fichier d’environnement indiqué n’a pas été trouvé dans les dossiers du front-end examinés.

## Inventaire des endpoints de l’API

Tous les chemins ci-dessous incluent le chemin de contexte du servlet `/api`. Sauf indication contraire, les réponses réussies des contrôleurs renvoient le code HTTP 200.

| Service | Méthode | Chemin | Type de requête | Type de réponse |
|---|---|---|---|---|
| Backend ChaTop | POST | `/api/auth/register` | JSON `RegisterRequest` | `AuthResponse` (200) ; adresse e-mail déjà utilisée (400) |
| Backend ChaTop | POST | `/api/auth/login` | JSON `LoginRequest` | `AuthResponse` (200) ; identifiants invalides (401) |
| Backend ChaTop | GET | `/api/auth/me` | JWT Bearer | `UserResponse` (200) ; non authentifié (401) |
| Backend ChaTop | GET | `/api/rentals` | JWT Bearer | `RentalsResponse` (200) ; non authentifié (401) |
| Backend ChaTop | POST | `/api/rentals` | JWT Bearer ; champs multipart `name`, `surface`, `price`, `description`, `picture` | `RentalCreationResponse` (200) ; image invalide (400) ; non authentifié (401) |
| Backend ChaTop | GET | `/api/rentals/{id}` | Paramètre de chemin `id` ; JWT Bearer | `RentalResponse` (200) ; location introuvable (404) ; non authentifié (401) |
| Backend ChaTop | PUT | `/api/rentals/{id}` | Paramètre de chemin `id` ; JWT Bearer ; champs de formulaire `name`, `surface`, `price`, `description` | `RentalUpdateResponse` (200) ; utilisateur non propriétaire (403) ; location introuvable (404) ; non authentifié (401) |
| Backend ChaTop | POST | `/api/messages` | JWT Bearer ; JSON `MessageRequest` | `MessageResponse` (200) ; utilisateur différent (403) ; location/utilisateur introuvable (404) ; non authentifié (401) |
| Backend ChaTop | GET | `/api/user/{id}` | Paramètre de chemin `id` ; JWT Bearer | `UserResponse` (200) ; utilisateur introuvable (404) ; non authentifié (401) |

L’API ne comporte ni segment ni en-tête de version explicite.

## Endpoints de gestion et d'observabilité

| Service | Endpoint | Métriques personnalisées |
|---|---|---|
| Backend ChaTop | `/api/swagger-ui/index.html` | Interface Swagger UI ; aucune métrique personnalisée détectée |
| Backend ChaTop | `/api/v3/api-docs` | Spécification OpenAPI JSON générée par Springdoc ; aucune métrique personnalisée détectée |
| Backend ChaTop | Aucun endpoint Actuator configuré | Aucune métrique personnalisée détectée |

## DTO et contrats

L’API utilise des DTO de requête et de réponse plutôt que d’exposer directement les entités de persistance. `RegisterRequest` et `LoginRequest` sont des JavaBeans modifiables ; `AuthResponse` l’est également. `MessageRequest`, `MessageResponse`, `RentalCreationResponse`, `RentalUpdateResponse`, `RentalResponse`, `RentalsResponse` et `UserResponse` sont des records Java immuables. Jackson sérialise les DTO ; `@JsonProperty` définit les noms du contrat pour certains champs au format snake_case. Springdoc génère la spécification OpenAPI et les annotations `@Schema` documentent notamment les DTO de requête d’inscription, de connexion, de message et de modification d’une location. Il n’y a pas de DTO d’agrégation entre plusieurs services.

## Modes de communication

- Le client Angular communique de façon synchrone avec le backend en HTTP. Son proxy `/api/**` cible `http://localhost:8080`.
- Les contrôleurs délèguent les traitements aux services de façon synchrone ; les services utilisent les repositories Spring Data JPA pour accéder à MySQL.
- Les images des locations sont enregistrées sur le disque local et servies comme ressources statiques. Elles ne sont pas stockées dans MySQL.
- Le code examiné ne contient ni broker de messages, ni flux asynchrones, ni mécanisme de nouvelle tentative ou de coupe-circuit, ni découverte de services, passerelle API ou équilibrage de charge côté client.
- L’authentification utilise des JWT Bearer. L’inscription et la connexion sont publiques ; `/auth/me` et les routes de location, de message et d’utilisateur nécessitent une authentification. `/uploads/**` et les chemins Swagger/OpenAPI sont également publics.
- TLS n’est pas configuré dans l’environnement local examiné.

## Matrice technologique des services

| Service | Web | Accès aux données | Découverte | Passerelle | Actuator | Cache | Métriques |
|---|---|---|---|---|---|---|---|
| Client Angular | Angular | Aucun | Aucune | Aucune | Aucun | Aucun détecté | Aucune détectée |
| Backend ChaTop | Spring MVC, Springdoc OpenAPI | Spring Data JPA / MySQL | Aucune | Aucune | Aucun | Aucun détecté | Aucune détectée |
| MySQL | Serveur de base de données | Base de données relationnelle | Aucune | Aucune | Sans objet | Sans objet | Sans objet |

## Séquence de communication entre services

<!-- mermaid-checked: every participant uses `participant Id as "Label"`, no \n in aliases/messages/notes, every alt/opt/loop closed by end, no `:` inside any alias -->
```mermaid
sequenceDiagram
    participant Client as "Client Angular"
    participant JwtFilter as "Filtre JWT"
    participant Security as "Spring Security"
    participant UserRepo as "Repository utilisateur"
    participant RentalController as "Contrôleur des locations"
    participant RentalService as "Service des locations"
    participant ImageStorage as "Stockage local des images"
    participant RentalRepo as "Repository des locations"
    participant DB as "MySQL"

    Client->>JwtFilter: POST /api/rentals avec un jeton Bearer
    JwtFilter->>UserRepo: Trouver l’utilisateur depuis le sujet JWT
    UserRepo->>DB: Rechercher l’utilisateur par e-mail
    DB-->>UserRepo: Enregistrement utilisateur
    UserRepo-->>JwtFilter: Utilisateur authentifié
    alt JWT valide
        JwtFilter->>Security: Continuer avec l’authentification
        Security->>RentalController: Autoriser la requête
        RentalController->>RentalService: Créer la location avec les champs et l’image
        RentalService->>ImageStorage: Enregistrer l’image
        ImageStorage-->>RentalService: URL publique de l’image
        RentalService->>RentalRepo: Enregistrer la location
        RentalRepo->>DB: Insérer la location
        DB-->>RentalRepo: Location enregistrée
        RentalRepo-->>RentalService: Entité enregistrée
        RentalService-->>RentalController: RentalCreationResponse
        RentalController-->>Client: 200 RentalCreationResponse
    else JWT manquant ou invalide
        JwtFilter->>Security: Continuer sans authentification
        Security-->>Client: 401 Non autorisé
    end
```
