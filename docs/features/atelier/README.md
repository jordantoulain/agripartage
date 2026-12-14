# Feature `atelier` — Salariés, Interventions et Pièces

Documentation technique de la feature `features/atelier/` (issue **#19**).

## Règles de gestion couvertes (`RG20`–`RG23`)

- **RG20** : `Salarie` (`matricule` unique, `poste` `CHAUFFEUR_MECANICIEN` ou `MECANICIEN_ATELIER`, `tauxHoraireFacturation > 0`).
- **RG21** : Une `Intervention` porte sur un seul `Materiel` et est réalisée par un seul `Salarie` (`mecanicien`).
- **RG22** : Une intervention de type `REPARATION_CASSE` exige obligatoirement un `bonOrigine` (`BonDeTravail`) et peut porter un `montantFranchise >= 0` (refusé sur les autres types d'intervention).
- **RG23** : La classe d'association `UtilisationPiece` (couple unique `(id_intervention, id_piece)`) décrémente `Piece.quantiteStock` et fige `prixUnitaireApplique` au prix courant du jour de l'intervention.
- **Calculs (`coutPieces()`, `Materiel.coutEntretien(int annee)`)** : somme des `quantiteUtilisee × prixUnitaireApplique` pour une intervention, puis somme des coûts de pièces d'un matériel sur une année civile donnée.

## Endpoints REST

Tous les endpoints nécessitent une authentification JWT valide.

### Salariés (`/api/salaries`)

| Méthode | URL | Rôles autorisés | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/salaries` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Lister les salariés |
| `GET` | `/api/salaries/{id}` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Consulter un salarié |
| `POST` | `/api/salaries` | `ADMIN` | Créer un salarié (`201 Created`) |
| `PUT` | `/api/salaries/{id}` | `ADMIN` | Modifier un salarié |
| `DELETE` | `/api/salaries/{id}` | `ADMIN` | Supprimer un salarié inutilisé (`204 No Content`) |

### Pièces détachées (`/api/pieces`)

| Méthode | URL | Rôles autorisés | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/pieces` | `ADMIN`, `SALARIE` | Lister le stock des pièces |
| `GET` | `/api/pieces/{id}` | `ADMIN`, `SALARIE` | Consulter une pièce |
| `POST` | `/api/pieces` | `ADMIN`, `SALARIE` | Ajouter une pièce (`201 Created`) |
| `PUT` | `/api/pieces/{id}` | `ADMIN`, `SALARIE` | Modifier une pièce et son stock |
| `DELETE` | `/api/pieces/{id}` | `ADMIN` | Supprimer une pièce jamais consommée (`204 No Content`) |

### Fiches d'intervention (`/api/interventions`)

| Méthode | URL | Rôles autorisés | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/interventions` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Lister les interventions (`?materielId=` optionnel) |
| `GET` | `/api/interventions/{id}` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Consulter une intervention et ses consommations |
| `POST` | `/api/interventions` | `ADMIN`, `SALARIE` | Créer une fiche d'intervention (`201 Created`) |
| `PUT` | `/api/interventions/{id}` | `ADMIN`, `SALARIE` | Modifier une fiche d'intervention |
| `POST` | `/api/interventions/{id}/pieces` | `ADMIN`, `SALARIE` | Consommer une pièce sur l'intervention |
| `DELETE` | `/api/interventions/{id}` | `ADMIN` | Supprimer une fiche d'intervention (`204 No Content`) |
