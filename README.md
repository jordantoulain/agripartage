# AgriPartage — CUMA du Haut-Limousin

Application de gestion pour la **CUMA du Haut-Limousin** (Saint-Yrieix-la-Perche), réalisée dans le cadre du BTS SIO SLAM 2 (Lycée Suzanne Valadon, Limoges) pour **Limousin Numérique Services (LNS)**.

Le projet remplace les outils papier et tableurs existants par une gestion centralisée des adhérents, du matériel, des réservations, des bons de travail, de l'atelier et de la facturation mensuelle.

- **Auteurs** : `@jordantoulain` · `@bastien-borie`
- **Dépôt** : [github.com/jordantoulain/agripartage](https://github.com/jordantoulain/agripartage)

---

## Prérequis

- **Java** : JDK 21
- **Maven** : 3.9+
- **Base de données** : H2 en mémoire (tests) / PostgreSQL (cible production)
- **Git**

---

## Compilation et tests

### Backend (`api/`)

```bash
cd api
mvn -B verify
```

Pour démarrer l'API avec PostgreSQL (Docker Compose) et le jeu de données de démonstration (`dev`) :

```bash
docker compose up -d
cd api
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Pour lancer uniquement les tests unitaires :

```bash
cd api
mvn test
```

### Frontend (`web/`)

Le frontend Next.js / Tailwind CSS se trouve dans le dossier `web/` et communique avec l'API Spring Boot via JWT (`NEXT_PUBLIC_API_URL`, par défaut `http://localhost:8080`).

```bash
cd web
npm install
npm run dev
```

---

## Modèle de données

L'analyse complète des données est disponible dans le dossier [`docs/analyse/`](docs/analyse/) :

- **Diagramme de classes UML** *(livrable officiel)* : [modele-uml.md](docs/analyse/modele-uml.md) · [modele-uml.mmd](docs/analyse/modele-uml.mmd)
- **Modèle Merise (MCD / MLD)** *(complément)* : [modele-mcd.md](docs/analyse/modele-mcd.md) · [modele-mcd.mmd](docs/analyse/modele-mcd.mmd)
- **Dictionnaire des données** : [dictionnaire-donnees.md](docs/analyse/dictionnaire-donnees.md)
- **Règles de gestion (`RG1`–`RG28`)** : [regles-gestion.md](docs/analyse/regles-gestion.md)
- **Justification des points délicats** : [justification-points-delicats.md](docs/analyse/justification-points-delicats.md)
- **Contrôle sur les données réelles** : [controle-donnees-reelles.md](docs/analyse/controle-donnees-reelles.md)

### Synthèse des choix de modélisation et stratégie d'héritage JPA

Le modèle s'articule autour de **11 classes métier** (`Exploitation`, `Agriculteur`, hiérarchie `Materiel`, `Categorie`, `Tarif`, `Reservation`, `BonDeTravail`, `Salarie`, `Intervention`, `Piece`, `Facture`), complétées par la classe d'association `UtilisationPiece` et 7 énumérations.

Pour l'héritage `Materiel` (classe abstraite) → `Automoteur` / `OutilAttele`, la stratégie retenue pour JPA est **`@Inheritance(strategy = InheritanceType.JOINED)`** :
- aucune colonne `NULL` artificielle pour les attributs spécifiques à une famille ;
- contraintes `NOT NULL` respectées sur les champs propres à chaque sous-classe (`puissance_ch`, `compteur_horaire`, `largeur_travail`, `puissance_min_tracteur`) ;
- requêtes polymorphiques propres sur `Materiel` via jointure sur `id_materiel`.

---

## Structure du dépôt

```text
agripartage/
├── .github/
│   ├── CODEOWNERS          # Propriété du modèle (api/src/main/java/**/model/)
│   ├── dependabot.yml      # Surveillance hebdomadaire Maven (/api) et GitHub Actions
│   └── workflows/
│       └── ci.yml          # CI Maven (mvn -B verify) sur PR vers main
├── api/                    # Application backend Java 21 / Spring Boot 3
│   └── pom.xml
├── web/                    # Application frontend Next.js / Tailwind CSS
│   └── package.json
├── docs/
│   └── analyse/            # Dictionnaire, règles de gestion, UML, MCD/MLD, justifications, anomalies
├── docker-compose.yml      # PostgreSQL + pgAdmin
├── .env.example
├── README.md
└── SECURITY.md             # Procédure de signalement privé des vulnérabilités
```

---

## Sécurité

Pour signaler une faille de sécurité, consultez [SECURITY.md](SECURITY.md). Aucun identifiant ni secret ne doit être commité dans le dépôt.
