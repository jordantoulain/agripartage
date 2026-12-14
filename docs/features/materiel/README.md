# Feature `materiel` — Parc matériel, Catégories et Tarifs

Documentation technique de la feature `features/materiel/` (issue **#16**).

## Règles de gestion couvertes (`RG4`–`RG10`)

- **RG4** : `Materiel` est une classe abstraite identifiée par un `numeroInventaire` unique, un état opérationnel (`DISPONIBLE`, `EN_PANNE`, `EN_REVISION`, `REFORME`) et spécialisée en `Automoteur` ou `OutilAttele`.
- **RG5** : `Automoteur` ajoute `puissanceCh` (`> 0`), `compteurHoraire` (`>= 0`, monotone croissant via `mettreAJourCompteur`) et `immatriculation` (facultative, unique si renseignée).
- **RG6** : `OutilAttele` ajoute `largeurTravail` (`> 0`) et `puissanceMinTracteur` (`> 0`).
- **RG7** : Chaque `Materiel` est rattaché à un `Agriculteur` `responsable` bénévole (`@ManyToOne(optional = false)`).
- **RG8–RG10** : Chaque `Materiel` appartient à une `Categorie` (`libelle` unique, `uniteFacturation`, `avecChauffeurPossible`). Les tarifs annuels votés sont historisés dans `Tarif` avec unicité sur `(id_categorie, annee)` et consultation via `Categorie.tarifPourAnnee(int annee)`.

- **Coût d'entretien (`Materiel.coutEntretien(int annee)`)** : somme le coût des pièces consommées sur toutes les `Intervention` réalisées sur le matériel durant l'année civile.

## Choix JPA : `@Inheritance(strategy = InheritanceType.JOINED)`

La stratégie `InheritanceType.JOINED` crée une table mère `materiel` (portant les attributs communs, les clés étrangères `id_categorie` / `id_responsable` et l'unicité de `numero_inventaire`) et deux tables filles `automoteur` et `outil_attele` liées par `id_materiel` :

- **Aucune colonne nulle artificielle** (contrairement à `SINGLE_TABLE`), tout en conservant les contraintes `NOT NULL` et `UNIQUE` en base (`immatriculation` unique uniquement sur `automoteur`).
- **Polymorphisme direct** : les futures entités (`Reservation`, `BonDeTravail`, `Intervention`) référencent simplement `Materiel` sans duplication de clés étrangères.
- **Évolutivité** : l'ajout éventuel d'une troisième famille reste isolé dans sa propre table fille.

## Endpoints REST et contrôle d'accès par rôles

Tous les endpoints nécessitent une authentification JWT valide.

### Catégories & Tarifs (`/api/categories`)

| Méthode | URL | Rôles autorisés | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/categories` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Lister toutes les catégories et leurs tarifs |
| `GET` | `/api/categories/{id}` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Consulter une catégorie par identifiant |
| `GET` | `/api/categories/{id}/tarifs/{annee}` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Consulter le tarif HT d'une année (`409` si absent) |
| `POST` | `/api/categories` | `ADMIN` | Créer une catégorie (`201 Created`) |
| `PUT` | `/api/categories/{id}` | `ADMIN` | Modifier une catégorie |
| `DELETE` | `/api/categories/{id}` | `ADMIN` | Supprimer une catégorie inutilisée (`204 No Content`) |
| `POST` | `/api/categories/{id}/tarifs` | `ADMIN` | Ajouter un tarif annuel à une catégorie (`201 Created`) |

### Matériels (`/api/materiels`)

| Méthode | URL | Rôles autorisés | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/materiels` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Lister le parc matériel (filtre optionnel `?etat=`) |
| `GET` | `/api/materiels/{id}` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Consulter un matériel par identifiant |
| `GET` | `/api/materiels/{id}/cout-entretien?annee=` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Calculer le coût d'entretien annuel en pièces d'un matériel |
| `POST` | `/api/materiels/automoteurs` | `ADMIN` | Enregistrer un automoteur (`201 Created`) |
| `POST` | `/api/materiels/outils-atteles` | `ADMIN` | Enregistrer un outil attelé (`201 Created`) |
| `PUT` | `/api/materiels/automoteurs/{id}` | `ADMIN` | Modifier un automoteur |
| `PUT` | `/api/materiels/outils-atteles/{id}` | `ADMIN` | Modifier un outil attelé |
| `PATCH` | `/api/materiels/{id}/etat?etat=...` | `ADMIN`, `SALARIE` | Modifier l'état opérationnel d'un matériel |
| `PATCH` | `/api/materiels/automoteurs/{id}/compteur` | `ADMIN`, `SALARIE` | Mettre à jour le compteur horaire d'un automoteur |
| `DELETE` | `/api/materiels/{id}` | `ADMIN` | Supprimer un matériel (`204 No Content`) |
