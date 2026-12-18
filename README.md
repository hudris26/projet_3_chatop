# ChaTop Backend

API REST du projet ChaTop, développée avec Java et Spring Boot. Elle gère l’authentification, les utilisateurs, les locations et l’envoi de messages.

## Prérequis

- Java 21
- MySQL Server en fonctionnement
- Le client MySQL ou MySQL Workbench pour initialiser la base
- Windows PowerShell (les commandes ci-dessous utilisent le wrapper Maven Windows)

Le projet inclut le wrapper Maven : il n’est pas nécessaire d’installer Maven séparément.

## Installation de la base de données

La configuration attend une base MySQL locale nommée `chatop_db`, accessible sur le port `3306`, et un utilisateur applicatif `chatop_app`.

Le script de création du schéma se trouve dans le dépôt Angular compagnon. S’il n’est pas déjà présent à côté de ce dépôt, récupérez-le depuis la racine du backend :

```powershell
git clone https://github.com/OpenClassrooms-Student-Center/P3-Full-Stack-portail-locataire ..\Mod-lisez-et-impl-mentez-le-back-end-en-utilisant-du-code-Java-maintenable
```

1. Dans MySQL Workbench ou un client MySQL connecté avec un compte administrateur, créez la base et l’utilisateur. Remplacez le mot de passe d’exemple par un mot de passe local robuste :

   ```sql
   CREATE DATABASE chatop_db;
   CREATE USER 'chatop_app'@'localhost' IDENTIFIED BY 'remplacer-par-un-mot-de-passe-local';
   ```

2. Créez les tables en exécutant le script fourni dans le projet Angular compagnon :

   `..\Mod-lisez-et-impl-mentez-le-back-end-en-utilisant-du-code-Java-maintenable\ressources\sql\script.sql`

   Dans MySQL Workbench, sélectionnez d’abord `chatop_db` comme schéma par défaut, puis ouvrez et exécutez ce script.

3. Accordez à l’utilisateur applicatif uniquement les droits nécessaires à l’exécution de l’API :

   ```sql
   GRANT SELECT, INSERT, UPDATE, DELETE ON chatop_db.* TO 'chatop_app'@'localhost';
   ```

Le compte administrateur sert uniquement à préparer la base. L’application se connecte avec `chatop_app`. Hibernate ne crée pas ni ne modifie les tables au démarrage.

## Configuration des variables d’environnement

L’application requiert deux variables d’environnement, qui ne doivent pas être ajoutées au dépôt Git :

| Variable | Contenu attendu |
|---|---|
| `CHATOP_DB_PASSWORD` | Le mot de passe attribué à `chatop_app` dans MySQL |
| `CHATOP_JWT_SECRET` | Une clé de signature JWT encodée en Base64, correspondant à au moins 32 octets aléatoires |

Configurez-les dans les variables d’environnement de votre compte Windows, puis ouvrez un nouveau terminal. Ne mettez pas leurs valeurs dans ce README ni dans `application.properties`.

Le secret JWT doit rester stable entre les démarrages du backend : le remplacer invalide les jetons déjà émis. Ne le partagez pas et ne le commitez pas.

Pour vérifier que le terminal courant reçoit bien les variables sans afficher leur contenu :

```powershell
"CHATOP_DB_PASSWORD configuré : $([bool]$env:CHATOP_DB_PASSWORD)"
"CHATOP_JWT_SECRET configuré : $([bool]$env:CHATOP_JWT_SECRET)"
```

Les deux lignes doivent afficher `True`.

## Lancement du backend

À la racine de ce dépôt, dans PowerShell :

```powershell
.\mvnw.cmd spring-boot:run
```

L’API écoute sur `http://localhost:8080` et utilise le chemin de contexte `/api`. Le démarrage nécessite que MySQL soit lancé, que la base et ses tables existent et que les deux variables d’environnement soient disponibles dans le terminal.

Pour exécuter les tests :

```powershell
.\mvnw.cmd test
```

## Documentation de l’API

Lorsque le backend est lancé, Swagger UI est accessible à l’adresse :

<http://localhost:8080/api/swagger-ui/index.html>

La spécification OpenAPI JSON est disponible à :

<http://localhost:8080/api/v3/api-docs>

Les routes d’inscription et de connexion sont publiques. Les autres routes de l’API nécessitent un jeton JWT Bearer. Dans Swagger, utilisez **Authorize** et collez le jeton obtenu avec `/api/auth/login` ou `/api/auth/register`, sans ajouter le préfixe `Bearer`.

Les images de locations sont enregistrées dans le dossier local `uploads/` et servies sous `/api/uploads/`. Ce dossier est ignoré par Git ; pensez à le sauvegarder si vous souhaitez conserver les fichiers téléversés.

## Configuration de l’application

Les paramètres de connexion à MySQL, le nom de l’utilisateur applicatif, le chemin de contexte et les variables secrètes sont définis ou référencés dans `src/main/resources/application.properties`. Adaptez la configuration locale si MySQL n’utilise pas `localhost:3306`.
