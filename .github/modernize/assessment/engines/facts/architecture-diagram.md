# Architecture Diagram

Ce schema montre l'architecture du backend ChaTop et le chemin des appels HTTP réalisés pendant l'exercice.

## Application Architecture

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
~~~mermaid
flowchart TD
    subgraph s1Client["Client"]
        Browser["Navigateur Angular"]
    end
    subgraph s1Application["Application Spring Boot"]
        Security["Spring Security et JWT"]
        Api["API REST Spring MVC"]
        Services["Services metier"]
        ImageStorage["Stockage des images"]
        StaticResources["Ressources statiques"]
    end
    subgraph s1Data["Donnees"]
        Jpa["Spring Data JPA"]
        MySql[("MySQL chatop_db")]
        Uploads[("Dossier local uploads")]
    end

    Browser -->|"requete REST avec token"| Security
    Security -->|"requete autorisee"| Api
    Api -->|"appelle"| Services
    Services -->|"accede aux donnees"| Jpa
    Jpa -->|"requete SQL"| MySql
    Services -->|"enregistre le fichier"| ImageStorage
    ImageStorage -->|"ecrit dans"| Uploads
    Browser -->|"demande une image"| StaticResources
    StaticResources -->|"lit le fichier"| Uploads
    Api -->|"reponse JSON"| Browser
~~~

### Technology Stack Summary

| Layer | Technology | Version | Purpose |
|---|---|---|---|
| Client | Angular | 14.1.3 | Interface web qui appelle l'API |
| Backend | Java | 21 | Langage de l'application |
| Backend | Spring Boot | 4.0.0 | Demarrage et configuration de l'application |
| API | Spring MVC | Version geree par Spring Boot | Routes HTTP et liaison des parametres |
| Security | Spring Security et JJWT | JJWT 0.13.0 | Protection des routes avec un token JWT |
| Persistence | Spring Data JPA | Version geree par Spring Boot | Acces aux donnees via les repositories |
| Database | MySQL | Version non precisee | Stockage des utilisateurs et locations |
| Files | Systeme de fichiers local | Sans version | Stockage des images dans `uploads` |

### Data Storage & External Services

Les utilisateurs et les locations sont stockes dans MySQL. Les images sont enregistrees localement dans le dossier `uploads`, puis exposees sous `/uploads/**` par une ressource statique Spring. Aucun service externe ou cache n'est declare dans la configuration inspectee.

### Key Architectural Decisions

- Les controllers recoivent les requetes HTTP et deleguent le traitement aux services.
- Les services utilisent les repositories Spring Data JPA pour acceder aux donnees.
- L'API est stateless et utilise JWT ; les routes REST necessitent un token, sauf inscription et connexion.
- Les images sont stockees sur disque local et servies comme ressources statiques.

## Component Relationships

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
~~~mermaid
flowchart LR
    subgraph s2Client["Client"]
        cAngular["Application Angular"]
    end
    subgraph s2Presentation["Presentation"]
        cRentalController["RentalController"]
        cAuthController["AuthController"]
        cRentalDto["DTO de location"]
    end
    subgraph s2Business["Logique metier"]
        cRentalService["RentalService"]
        cAuthService["AuthService"]
        cImageService["RentalImageStorageService"]
        cJwtService["JwtService"]
    end
    subgraph s2Data["Acces aux donnees"]
        cRentalRepository["RentalRepository"]
        cUserRepository["UserRepository"]
        cRentalEntity["Entite Rental"]
        cUserEntity["Entite User"]
        cMySql[("MySQL")]
    end
    subgraph s2Infrastructure["Infrastructure"]
        cSecurityConfig["SecurityConfig"]
        cJwtFilter["JwtAuthenticationFilter"]
        cUploadConfig["UploadResourceConfig"]
        cStaticResources["Handler de ressources statiques"]
        cUploadFiles[("Dossier uploads")]
    end

    cAngular -->|"appels REST"| cJwtFilter
    cJwtFilter -->|"requete authentifiee"| cRentalController
    cJwtFilter -->|"valide le token"| cJwtService
    cJwtFilter -->|"charge l'utilisateur"| cUserRepository
    cSecurityConfig -->|"configure"| cJwtFilter
    cRentalController -->|"delegue"| cRentalService
    cRentalController -->|"retourne"| cRentalDto
    cRentalService -->|"lit ou sauvegarde"| cRentalRepository
    cRentalRepository -->|"persiste"| cRentalEntity
    cRentalRepository -->|"utilise"| cMySql
    cRentalService -->|"stocke l'image"| cImageService
    cImageService -->|"ecrit le fichier"| cUploadFiles
    cUploadConfig -->|"configure"| cStaticResources
    cAngular -->|"demande une image"| cStaticResources
    cStaticResources -->|"lit le fichier"| cUploadFiles
    cAuthController -->|"delegue"| cAuthService
    cAuthService -->|"cherche l'utilisateur"| cUserRepository
    cAuthService -->|"genere le token"| cJwtService
    cUserRepository -->|"persiste"| cUserEntity
    cUserRepository -->|"utilise"| cMySql
~~~

### Component Inventory

| Component | Layer | Type | Responsibility |
|---|---|---|---|
| RentalController | Presentation | Controller | Expose la liste, le detail et la creation de locations |
| AuthController | Presentation | Controller | Expose inscription, connexion et profil courant |
| RentalService | Business | Service | Orchestre lecture et creation des locations |
| AuthService | Business | Service | Orchestre inscription, connexion et generation de JWT |
| RentalImageStorageService | Business | Service | Valide et stocke les images de location |
| RentalRepository | Data access | Repository | Accede aux locations via Spring Data JPA |
| UserRepository | Data access | Repository | Accede aux utilisateurs via Spring Data JPA |
| Rental et User | Data access | Entities | Representent les donnees persistantes |
| Rental DTOs | Presentation | DTOs | Definissent les reponses de l'API Rental |
| JwtAuthenticationFilter | Infrastructure | Filter | Lit le Bearer token et authentifie l'utilisateur |
| JwtService | Infrastructure | Service | Cree et lit les tokens JWT |
| SecurityConfig | Infrastructure | Configuration | Configure les routes publiques et protegees |
| UploadResourceConfig | Infrastructure | Configuration | Mappe `/uploads/**` vers le dossier local |
| Handler de ressources statiques | Infrastructure | Handler HTTP | Sert les fichiers d'image demandes sous `/uploads/**` |

### Parcours des appels testes

1. **GET `/api/rentals`** : client -> filtre JWT -> `RentalController` -> `RentalService` -> `RentalRepository` -> MySQL. Le resultat revient sous forme de JSON contenant la liste `rentals`.
2. **GET `/api/rentals/{id}`** : meme parcours, mais le service cherche une location par identifiant. Le test avec une location existante a repondu 200 ; le service renvoie 404 si elle n'existe pas.
3. **POST `/api/rentals`** : le client envoie les champs et l'image en multipart avec son token. Le controller fournit aussi l'utilisateur authentifie au service ; celui-ci stocke l'image, enregistre la location et renvoie le message de succes.
