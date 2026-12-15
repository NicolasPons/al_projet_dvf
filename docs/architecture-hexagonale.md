# L'architecture hexagonale appliquée au projet DVF

## 1. Le principe en une phrase

On place le **cœur métier** (domaine et cas d'utilisation) au centre, et on le rend **indépendant de toute technique** :
base de données, fichier CSV, HTTP, Spring, stockage S3… Le cœur définit ce dont il a besoin sous forme d'**interfaces (ports)**,
et la technique vient s'y brancher sous forme d'**implémentations (adaptateurs)**.

Ce modèle a été proposé par Alistair Cockburn sous le nom *Ports and Adapters*. L'hexagone n'a pas de sens
géométrique : il illustre seulement qu'une application a plusieurs « côtés » par lesquels on peut l'utiliser
ou par lesquels elle utilise le monde extérieur.

```
                    ┌──────────────────────── ADAPTATEURS ENTRANTS ────────────────────────┐
                    │  ImportScheduler (@Scheduled)    BienController (REST) PdfController │
                    └───────────────┬───────────────────────┬──────────────────────┬───────┘
                                    │ appelle               │ appelle              │
                         ┌──────────▼───────────────────────▼──────────────────────▼─────────┐
                         │                   PORTS ENTRANTS (use cases)                       │
                         │   ImporterBiensUseCase   RechercherBiensUseCase   DemanderPdfUseCase│
                         │                                                                    │
                         │                     SERVICES (application)                         │
                         │   ImporterBiensService   RechercherBiensService   DemanderPdfService│
                         │                                                                    │
                         │              DOMAINE : Bien, Mutation, Commune, DemandePdf          │
                         │                                                                    │
                         │                     PORTS SORTANTS (besoins)                        │
                         │   SourceBiensPort  BienRepositoryPort  FileAttentePort  ...         │
                         └──────────▲───────────────────────▲──────────────────────▲─────────┘
                                    │ implémente            │ implémente           │ implémente
                    ┌───────────────┴───────────────────────┴──────────────────────┴───────┐
                    │  CsvBienSource (fichier)   BienRepositoryAdapter (H2/JPA)   StockageS3 │
                    └──────────────────────── ADAPTATEURS SORTANTS ────────────────────────┘
```

## 2. Le vocabulaire

| Terme | Définition | Dans le projet |
|---|---|---|
| **Domaine** | Les objets métier. Aucune dépendance technique. | `Bien`, `Mutation`, `Commune`, `DemandePdf`, `StatutDemande` |
| **Port entrant** | Interface qui décrit **ce que l'application sait faire**. Elle est appelée par l'extérieur. | `ImporterBiensUseCase`, `RechercherBiensUseCase`, `DemanderPdfUseCase` |
| **Port sortant** | Interface qui décrit **ce dont l'application a besoin**. Elle est définie par le cœur et implémentée à l'extérieur. | `SourceBiensPort`, `BienRepositoryPort`, `FileAttentePort`, `GenerateurPdfPort`, `StockagePdfPort`, `DemandePdfRepositoryPort` |
| **Service** | Implémentation d'un port entrant. Contient la logique applicative et n'utilise que des ports. | `ImporterBiensService`, `RechercherBiensService`, `DemanderPdfService` |
| **Adaptateur entrant** (*driving*) | Traduit une sollicitation extérieure en appel d'un port entrant. | `BienController` (HTTP), `ImportScheduler` (horloge), `PdfController` (formulaire Thymeleaf) |
| **Adaptateur sortant** (*driven*) | Implémente un port sortant avec une technologie précise. | `CsvBienSource` (fichier gzip), `BienRepositoryAdapter` (JPA/H2), `StockageS3` (SeaweedFS), `GenerateurPdfOpenPdf` (OpenPDF), `FileAttenteMemoire`, `DemandePdfRepositoryMemoire` |
| **Configuration** | Assemble le tout : crée les services et leur donne les adaptateurs. | `BeanConfig` |

## 3. Organisation des packages

```
fr.esgi.dvf
├── domain                     le cœur métier, en Java pur
├── application
│   ├── port/in                les cas d'utilisation (interfaces)
│   ├── port/out               les besoins du cœur (interfaces)
│   └── service                l'implémentation des cas d'utilisation
├── adapter
│   ├── in
│   │   ├── scheduler          ImportScheduler
│   │   ├── rest               BienController, BienResponse
│   │   └── web                PdfController (formulaire, suivi, téléchargement)
│   └── out
│       ├── csv                CsvBienSource, ConvertisseurLigneDvf
│       ├── persistence        entités JPA, repositories Spring Data, BienRepositoryAdapter
│       ├── file               FileAttenteMemoire
│       ├── pdf                GenerateurPdfOpenPdf
│       ├── stockage           StockageS3
│       └── demande            DemandePdfRepositoryMemoire
└── config                     BeanConfig
```

### La règle de dépendance

```
adapter  ──►  application  ──►  domain
config   ──►  application + adapter
```

Les flèches ne vont **jamais** dans l'autre sens :
- le domaine ne connaît pas l'application ;
- l'application ne connaît pas les adaptateurs ;
- **ni le domaine ni l'application n'importent Spring, JPA ou Jakarta.** Une recherche sur les imports
  de `domain` et `application` le confirme : aucun import `org.springframework` ni `jakarta`.

## 4. Les points clés de notre mise en œuvre

### 4.1 L'inversion de dépendance (le cœur de l'hexagonal)

Dans une architecture en couches classique, le service dépend du repository :
`Service ──► Repository JPA`. Ici, c'est le **cœur qui définit l'interface** dont il a besoin :

```java
// application/port/out — défini par le cœur, en Java pur
public interface BienRepositoryPort {
    void enregistrer(List<Bien> biens);
    List<Bien> chercherDansZone(double latitudeMin, double latitudeMax,
                                double longitudeMin, double longitudeMax);
}
```

Et c'est la **technique qui s'y conforme** : `BienRepositoryAdapter` (dans `adapter/out/persistence`) implémente
ce port avec Spring Data JPA. La dépendance de code va donc de l'adaptateur vers le cœur, alors que l'appel
à l'exécution va du cœur vers l'adaptateur. C'est le principe d'inversion des dépendances (le D de SOLID).

### 4.2 Des services sans Spring, assemblés dans `BeanConfig`

Les services ne portent **aucune annotation** (`@Service`, `@Autowired`…). Ce sont de simples classes Java
qui reçoivent leurs ports par le constructeur :

```java
public class RechercherBiensService implements RechercherBiensUseCase {
    private final BienRepositoryPort repository;   // une interface, pas JPA
    ...
    public List<Bien> rechercher(double latitude, double longitude, int rayon) {
        double ecart = rayon / METRES_PAR_DEGRE;
        return repository.chercherDansZone(latitude - ecart, latitude + ecart,
                                           longitude - ecart, longitude + ecart);
    }
}
```

C'est `config/BeanConfig` qui les instancie avec `@Bean` et qui leur passe les adaptateurs trouvés par Spring.
**Spring reste donc à la périphérie** : il sert d'outil d'assemblage, il n'envahit pas le métier.

### 4.3 Le domaine séparé de la persistance

Le domaine (`Bien`, `Mutation`, `Commune`) est fait de **records immuables** sans annotation JPA.
La persistance a ses propres classes (`BienEntity`, `MutationEntity`, `CommuneEntity`) avec `@Entity`,
`@ManyToOne`, les index, etc. Chaque entité sait se convertir :
`BienEntity.depuis(bien)` et `entity.versDomaine()`.

Conséquence : les contraintes de JPA (constructeur vide, identifiant technique `Long id`, chargement LAZY,
champs mutables) **ne remontent pas** dans le modèle métier.

### 4.4 Le contrat d'API séparé du domaine

L'API ne renvoie jamais le domaine directement mais un DTO propre à l'adaptateur REST : le record
`BienResponse`. Il aplatit le modèle (adresse construite à partir du numéro et de la voie, nom de commune,
code postal…). On peut ainsi faire évoluer le domaine sans casser le JSON des clients, et inversement.

La validation des paramètres HTTP (`@DecimalMin`, `@Positive`, `@Max(5000)`) et la documentation Swagger
(`@Operation`, `@Parameter`) sont aussi dans l'adaptateur, car ce sont des préoccupations du protocole HTTP.

### 4.5 Trois adaptateurs entrants, trois façons de solliciter l'application

- `ImportScheduler` est piloté par **l'horloge** (`@Scheduled`, au démarrage puis toutes les 5 minutes).
- `BienController` est piloté par **un client HTTP** qui attend du JSON.
- `PdfController` est piloté par **un utilisateur dans son navigateur**.

Chacun ne connaît qu'un port entrant. Le service d'import ne sait pas qu'il est appelé par un
planificateur : il pourrait l'être par un bouton, une ligne de commande ou un test.

## 5. Déroulé des trois cas d'utilisation

### Import d'un lot

```
ImportScheduler ──► ImporterBiensUseCase.importerLotSuivant()
                        │  (ImporterBiensService)
                        ├──► SourceBiensPort.lire(position, 100 000)     → CsvBienSource
                        │        télécharge le .csv.gz si absent, saute les lignes déjà lues,
                        │        convertit chaque ligne en Bien (ConvertisseurLigneDvf)
                        ├──  position += 100 000
                        └──► BienRepositoryPort.enregistrer(biens)       → BienRepositoryAdapter
                                 réutilise les mutations et communes déjà connues, puis saveAll
```

Voir `docs/diagrammes/sequence-import.puml` et `activite-import.puml`.

### Recherche autour d'un point

```
GET /api/biens?latitude=…&longitude=…&rayon=…
BienController ──► RechercherBiensUseCase.rechercher(lat, lng, rayon)
                        │  (RechercherBiensService : calcule le carré, 1° ≈ 111 km)
                        └──► BienRepositoryPort.chercherDansZone(latMin, latMax, lngMin, lngMax)
                                 → BienRepositoryAdapter → BienJpaRepository (BETWEEN)
BienController ◄── List<Bien>  ──►  List<BienResponse>  ──►  JSON
```

### Génération d'un PDF

```
POST /pdf (latitude, longitude, rayon)
PdfController ──► DemanderPdfUseCase.demander(lat, lng, rayon)
                        │  (DemanderPdfService : valide les paramètres)
                        ├──► DemandePdfRepositoryPort.enregistrer(demande EN_ATTENTE)
                        └──► FileAttentePort.ajouter(tâche)              → FileAttenteMemoire
PdfController ◄── demande  ──►  redirection vers la page de suivi /pdf/{id}

Plus tard, dans l'unique thread de la file :
DemanderPdfService      ├──  demande EN_COURS
                        ├──► RechercherBiensUseCase.rechercher(…)        → même recherche que l'API
                        ├──► GenerateurPdfPort.generer(demande, biens)   → GenerateurPdfOpenPdf
                        ├──► StockagePdfPort.enregistrer(nom, pdf)       → StockageS3
                        └──  demande TERMINEE (ou ERREUR en cas d'exception)
```

**Un seul PDF à la fois** : `FileAttenteMemoire` utilise un `ExecutorService` à un seul thread. Les demandes
de tous les utilisateurs passent par cette file et sont traitées dans leur ordre d'arrivée. La page de suivi
se rafraîchit toutes les 3 secondes, puis propose le téléchargement.

Voir `docs/diagrammes/sequence-pdf.puml` et `etat-transition-demande-pdf.puml`.

## 6. L'intérêt de cette architecture, concrètement dans ce projet

### 6.1 Tester le métier sans rien démarrer

Les tests des services utilisent de **faux adaptateurs** écrits en quelques lignes :
- `FauxBienRepository` mémorise les biens enregistrés et la dernière zone demandée ;
- une fausse source renvoie 5 biens en mémoire.

Résultat : `ImporterBiensServiceTest` et `RechercherBiensServiceTest` tournent **sans Spring, sans base,
sans fichier, sans réseau**, en quelques millisecondes. On teste uniquement la logique (avancement de la
position, fin de fichier, calcul du carré). Sans les ports, il faudrait télécharger 50 Mo et démarrer H2
pour tester un compteur.

### 6.2 Changer de technologie sans toucher au métier

| Changement envisageable | Ce qu'on modifie | Ce qui ne bouge pas |
|---|---|---|
| H2 → PostgreSQL / PostGIS | la configuration, éventuellement `BienRepositoryAdapter` | domaine, services, contrôleur |
| Fichier CSV → API data.gouv | un nouvel adaptateur qui implémente `SourceBiensPort` | `ImporterBiensService`, persistance |
| Import planifié → bouton d'administration | un nouvel adaptateur entrant qui appelle `ImporterBiensUseCase` | tout le reste |
| REST → GraphQL ou CLI | un nouvel adaptateur entrant | tout le reste |
| Carré → vrai cercle (calcul de distance) | `RechercherBiensService` uniquement | adaptateurs, API |
| SeaweedFS → AWS S3 | la configuration `stockage.*`, éventuellement `StockageS3` | `DemanderPdfService` |


### 6.3 Réutiliser un cas d'utilisation

La recherche est écrite **une seule fois** dans `RechercherBiensService`, puis utilisée par deux adaptateurs
différents : l'API REST  et la génération du PDF (via `DemanderPdfService`). La logique
du carré ne peut donc pas diverger entre le JSON et le PDF.

### 6.4 Un code qui se lit comme le métier

En ouvrant `application/port/in`, on lit directement ce que fait l'application : importer des biens,
rechercher des biens, demander un PDF. En ouvrant `port/out`, on lit ce dont elle dépend : une source de
biens, un stockage, une file d'attente, un générateur de PDF. Le dossier `adapter` dit comment chaque
besoin est réalisé techniquement.

### 6.5 Des choix techniques repoussés et réversibles

Le choix de H2, du CSV gzip, de SeaweedFS ou d'OpenPDF est confiné dans un adaptateur. Ces décisions peuvent
être prises tard, et changées sans risque pour le cœur. Par exemple, la recherche par carré est une
approximation assumée : si elle ne suffit plus, on la remplace dans un seul service.

## 7. Les limites et le coût (à assumer en soutenance)

- **Plus de fichiers** : pour une même fonctionnalité, on écrit une interface, un service, un adaptateur,
  une entité et un DTO. Pour un projet de cette taille, une architecture en couches classique
  (contrôleur → service → repository) suffirait. **C'est un choix pédagogique, assumé comme tel.**
- **Du code de conversion** : domaine ↔ entité JPA ↔ DTO. Ce sont des méthodes `depuis` et `versDomaine`
  simples, mais il faut les maintenir.
- **Un domaine peu riche** : `Bien`, `Mutation` et `Commune` sont surtout des porteurs de données.
  Seule `DemandePdf` a un vrai comportement (`demarrer`, `terminer`, `echouer`). Dans un projet plus métier,
  l'hexagonal prend tout son sens quand le domaine contient beaucoup de règles.
- **Une discipline à tenir** : rien n'empêche techniquement d'importer une classe JPA dans un service.
  La règle repose sur la vigilance de l'équipe et la relecture. Un outil comme ArchUnit pourrait la
  vérifier automatiquement ; nous ne l'avons pas ajouté pour rester simples.
- **Un état en mémoire** : la file d'attente et les demandes de PDF sont perdues au redémarrage (les fichiers
  déjà stockés restent dans le S3). La position d'import est un compteur dans `ImporterBiensService`. C'est cohérent
  parce que H2 est en mémoire (tout repart de zéro au redémarrage), mais avec une base persistante il
  faudrait la stocker via un port.

## 8. Le déploiement

`docker-compose.yml` démarre deux conteneurs avec `docker compose up --build` :

| Conteneur | Rôle | Port |
|---|---|---|
| `app` | l'application Spring Boot, construite par le `Dockerfile` (compilation avec un JDK 25, exécution avec un JRE 25) | 8080 |
| `stockage` | SeaweedFS, un serveur compatible S3, gratuit et local. Ses fichiers sont gardés dans un volume Docker. | 8333 |

L'adresse et les identifiants du stockage sont passés à l'application par des variables d'environnement
(`STOCKAGE_ENDPOINT`, `STOCKAGE_BUCKET`…). `StockageS3` utilise la bibliothèque cliente MinIO, qui sait parler
à un serveur compatible S3. H2 n'a pas de conteneur : la base tourne en mémoire dans l'application.

## 9. Comparaison avec une architecture en couches classique

| | Couches classiques | Hexagonale (notre projet) |
|---|---|---|
| Sens des dépendances | Contrôleur → Service → Repository JPA | Adaptateurs → Ports ← Services ; tout pointe vers le cœur |
| Le service connaît | JPA, Spring | uniquement des interfaces Java |
| Modèle métier | souvent l'entité JPA elle-même | records du domaine, séparés des entités |
| Tests du service | souvent avec Spring et une base | avec de faux adaptateurs, en Java pur |
| Changer de base ou de source | touche le service | touche un adaptateur |
| Nombre de classes | faible | plus élevé |

## 10. Questions probables en soutenance

- **Où est le métier ?** Dans `domain` et `application/service`. Aucun import Spring ni JPA.
- **Pourquoi `BeanConfig` plutôt que `@Service` ?** Pour que les services restent indépendants de Spring :
  le framework assemble, il n'est pas dans le cœur.
- **Pourquoi une entité JPA séparée du domaine ?** Pour que les contraintes de JPA (constructeur vide, id
  technique, LAZY) ne polluent pas le modèle métier.
- **Pourquoi un DTO `BienResponse` ?** Pour découpler le contrat JSON de l'API du modèle interne.
- **Comment prouver que ça marche ?** Les tests des services tournent avec de faux adaptateurs, sans démarrer
  l'application.
- **Que faudrait-il pour passer à PostgreSQL ?** Changer la configuration (et au besoin
  `BienRepositoryAdapter`). Ni le domaine, ni les services, ni le contrôleur ne bougent.
- **N'est-ce pas trop pour ce projet ?** Si, et c'est volontaire : le but est d'apprendre le découpage.
  Le coût est visible (plus de classes, conversions), mais le bénéfice l'est aussi (tests, parallélisation
  du travail, remplacement des technologies).
