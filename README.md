# HeroForge — architecture client / serveur

```
┌──────────────────────┐   HTTP / JSON    ┌───────────────────────────┐   JPA    ┌──────────────┐
│  heroforge-client    │ ───────────────► │  heroforge-backend        │ ───────► │ Base H2      │
│  JavaFX              │ ◄─────────────── │  Spring Boot (API REST)   │          │ ou MySQL     │
└──────────┬───────────┘                  └─────────────┬─────────────┘          └──────────────┘
           │            dépendent tous les deux de      │
           └──────────────►  heroforge-core  ◄──────────┘
                 modèle métier d'origine + DTO de l'API
```

| Module | Contenu |
|---|---|
| `heroforge-core` | Votre code d'origine (modèle, builder, fabriques, décorateurs, observateur, stratégies, simulateur), les **DTO** échangés en JSON (`com.heroforge.api`) et le mode console autonome |
| `heroforge-backend` | Serveur **Spring Boot** : contrôleurs REST, services, entités **JPA**, base **H2** par défaut ou **MySQL** |
| `heroforge-client` | Interface **JavaFX** qui appelle l'API avec `java.net.http.HttpClient` + Jackson |

## Prérequis

- JDK 17+ (testé avec 21)
- Maven 3.8+
- (facultatif) Docker, ou un serveur MySQL 8, pour le profil MySQL

## Démarrage

```bash
# 1. Compiler et installer les 3 modules (une fois, puis après chaque modification du core)
mvn clean install -DskipTests

# 2. Terminal 1 : démarrer le serveur (http://localhost:8080)
mvn -pl heroforge-backend spring-boot:run

# 3. Terminal 2 : lancer l'interface JavaFX
mvn -pl heroforge-client javafx:run
```

Dans l'interface, cliquez sur **Charger la démo** pour créer 4 personnages. Ils sont
enregistrés en base et restent disponibles quand vous relancez le serveur et le client.

**Depuis IntelliJ** : ouvrez le `pom.xml` racine (projet Maven), puis exécutez
`com.heroforge.backend.HeroForgeBackendApplication`, puis `com.heroforge.client.Main`.

Autres commandes :

```bash
mvn -pl heroforge-core exec:java        # mode console, sans serveur (données en mémoire)
mvn -pl heroforge-backend test           # tests de l'API (base H2 en mémoire)

# JAR exécutables (après mvn clean package)
java -jar heroforge-backend/target/heroforge-backend-1.0.0.jar
java -jar heroforge-client/target/heroforge-client-1.0.0.jar
java -Dheroforge.api=http://192.168.1.20:8080/api -jar heroforge-client/target/heroforge-client-1.0.0.jar
```

## Base de données

### H2 (par défaut, rien à installer)

Les données sont dans `./data/heroforge.mv.db`, dans le dossier depuis lequel le serveur est lancé.
Pour les consulter en SQL, ouvrez la console web **http://localhost:8080/h2-console** avec
l'URL JDBC `jdbc:h2:file:./data/heroforge`, l'utilisateur `sa` et un mot de passe vide.

### MySQL

```bash
docker compose up -d mysql   # uniquement MySQL 8 (base/utilisateur/mot de passe = heroforge)
mvn -pl heroforge-backend spring-boot:run -Dspring-boot.run.profiles=mysql
```

Sans Docker, créez un utilisateur `heroforge` / `heroforge` dans votre MySQL, ou modifiez
`heroforge-backend/src/main/resources/application-mysql.properties`. La base est créée
automatiquement (`createDatabaseIfNotExist=true`).

Hibernate crée les tables automatiquement (`spring.jpa.hibernate.ddl-auto=update`) :

| Table | Contenu |
|---|---|
| `personnage` | id, nom, classe, race, niveau, `stat_force`, `stat_agilite`, `stat_intelligence`, `stat_vitalite`, strategie |
| `personnage_equipement` | personnage_id, type_equipement (ARME/ARMURE), decorations (ex. `FEU,FEU`), ordre |
| `personnage_competence` | personnage_id, nom_competence, ordre |
| `evenement` | id, type, message, date_creation |
| `regles` | id, niveau_max, nb_tours_max |

### Stockage du modèle objet en base

- **Héritage** : les 4 sous-classes (`Guerrier`, `Mage`...) partagent la table `personnage`.
  Au chargement, `Fabriques.pour(classe)` recrée le bon objet.
- **Décorateurs** : on enregistre la liste des décorations (`EquipementCodec`). Au chargement,
  l'équipement de base est recréé par la fabrique, puis les décorateurs sont réappliqués.
- **Compétences / stratégie** : on stocke leur nom. Le catalogue et `Strategies.parNom()`
  retrouvent les objets.
- **Observateur** : `ObservateurBaseDeDonnees` est abonné au `SujetEvenements` et enregistre
  chaque événement dans la table `evenement`.
- **Singleton** `GameConfig` : les règles modifiées sont sauvegardées dans la table `regles`,
  puis rechargées au démarrage.
- Le serveur passe toujours par le métier : il charge l'entité, la convertit en objet
  métier (qui fait les validations), applique l'opération, puis réenregistre
  (`PersonnageMapper`).

## Docker

Le serveur et MySQL tournent dans des conteneurs. Le client JavaFX reste sur votre
machine : c'est une application de bureau, et l'afficher depuis un conteneur est compliqué.

```bash
docker compose up -d --build          # construit l'image du serveur et démarre MySQL + serveur
docker compose ps                     # état des conteneurs
docker compose logs -f backend        # journaux du serveur

mvn -pl heroforge-client javafx:run   # client sur votre machine -> http://localhost:8080/api
```

| Fichier | Rôle |
|---|---|
| `Dockerfile` | Image du serveur en 2 étapes : Maven compile le JAR, puis seule une JRE 21 est gardée (utilisateur non root) |
| `docker-compose.yml` | MySQL 8 + serveur. Le serveur attend que MySQL soit prêt et utilise le profil `mysql`. L'URL JDBC pointe vers le service `mysql` |
| `docker-compose.h2.yml` | Variante sans MySQL : serveur seul, base H2 dans un volume |
| `.dockerignore` | Exclut `target/`, `data/`... de l'image |

- Les données sont conservées dans le volume `heroforge-mysql`. `docker compose down` les garde,
  `docker compose down -v` les efface.
- Après une modification du code : `docker compose up -d --build backend`.
- MySQL reste accessible depuis votre machine (`localhost:3306`, `heroforge`/`heroforge`),
  par exemple avec MySQL Workbench ou DBeaver.
- Si le port 3306 est déjà pris par un MySQL local, remplacez `"3306:3306"` par `"3307:3306"`.
- Pour lancer le client vers un serveur distant :
  `java -Dheroforge.api=http://IP_DU_SERVEUR:8080/api -jar heroforge-client/target/heroforge-client-1.0.0.jar`.

## API REST

Toutes les routes commencent par `/api`. Les erreurs renvoient `{"statut": 400, "message": "..."}`.

| Méthode | Route | Corps | Rôle |
|---|---|---|---|
| GET | `/personnages` | | Liste |
| GET | `/personnages/{id}` | | Détail (404 si inconnu) |
| POST | `/personnages` | `{"nom","classe","race","niveau","strategie"}` | Créer (201) |
| POST | `/personnages/demo` | | Créer les 4 personnages de démonstration |
| POST | `/personnages/{id}/dupliquer` | | Dupliquer (Prototype) |
| DELETE | `/personnages/{id}` | | Supprimer (204) |
| PATCH | `/personnages/{id}/nom` | `{"valeur":"Nouveau nom"}` | Renommer |
| POST | `/personnages/{id}/niveau` | | Gagner un niveau |
| POST | `/personnages/{id}/bonus` | `{"force","agilite","intelligence","vitalite"}` | Bonus de statistiques |
| PUT | `/personnages/{id}/strategie` | `{"valeur":"Offensive"}` | Changer de stratégie |
| POST | `/personnages/{id}/equipements/{ARME\|ARMURE}` | | Équipement de départ |
| DELETE | `/personnages/{id}/equipements/{ARME\|ARMURE}` | | Retirer |
| POST | `/personnages/{id}/equipements/{ARME\|ARMURE}/amelioration` | | Enchanter (feu) ou renforcer |
| POST | `/personnages/{id}/competences` | `{"valeur":"Boule de feu"}` | Apprendre |
| DELETE | `/personnages/{id}/competences?nom=...` | | Oublier |
| GET / POST | `/actions` / `/actions/annuler` | | Historique / annuler la dernière action d'équipement |
| POST | `/combats` | `{"premierId":1,"secondId":2}` | Simuler un combat |
| GET / DELETE | `/evenements` | | Journal / le vider |
| GET / PUT | `/regles` | `{"niveauMax","nbToursMax",...}` | Lire / modifier les règles |
| POST | `/regles/reinitialiser` | | Valeurs par défaut |
| GET | `/referentiel/strategies` | | Noms des stratégies |
| GET | `/referentiel/competences/{classe}` | | Catalogue d'une classe |

Exemple avec curl :

```bash
curl -X POST http://localhost:8080/api/personnages -H "Content-Type: application/json" \
     -d '{"nom":"Aragorn","classe":"GUERRIER","race":"HUMAIN","niveau":3}'
curl http://localhost:8080/api/personnages
```

## Structure

```
heroforge/
├── pom.xml                      (parent multi-modules)
├── Dockerfile                   (image du serveur)
├── docker-compose.yml           (MySQL + serveur)
├── docker-compose.h2.yml        (serveur seul, H2)
├── heroforge-core/              com.heroforge.*            (code d'origine)
│   └── com/heroforge/api/       DTO : PersonnageDto, CombatDto, ...
├── heroforge-backend/
│   └── com/heroforge/backend/
│       ├── persistance/         entités JPA + repositories Spring Data
│       ├── service/             PersonnageService, CombatService, ReglesService, Mapper...
│       ├── web/                 PersonnageController, JeuController, GestionErreurs
│       └── config/              beans du core, observateur BD, chargement des règles
└── heroforge-client/
    └── com/heroforge/client/
        ├── ApiClient.java       HTTP + JSON
        └── ui/                  JavaFX (ContexteJeu = façade vers l'API, onglets...)
```

## Limites connues

- Les appels HTTP du client sont synchrones. En local, la latence est négligeable ; pour un
  serveur distant, on les passerait dans un `javafx.concurrent.Task`.
- L'historique d'annulation est gardé en mémoire par le serveur : il est partagé par tous
  les clients et se vide au redémarrage.
- Pas d'authentification (Spring Security serait l'étape suivante).
#   j a v a  
 