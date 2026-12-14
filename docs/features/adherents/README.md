# Feature `adherents` — Exploitations & Agriculteurs

Documentation technique de la feature `features/adherents/` (issue **#15**).

## Règles de gestion couvertes (`RG1`–`RG3`)

- **RG1** : Une `Exploitation` possède un `siret` unique de 14 chiffres, une `raisonSociale`, une `formeJuridique` (`INDIVIDUELLE`, `GAEC`, `EARL`, `SCEA`), une `adresse`, une `dateAdhesion` et un nombre de parts sociales strictement positif (`nbPartsSociales > 0`).
- **RG2** : Un `Agriculteur` est rattaché à une seule `Exploitation` (`@ManyToOne(optional = false)`) et dispose d'un `email` unique.
- **RG3** : Chaque `Exploitation` est créée avec un représentant initial et ne peut désigner comme `representant` qu'un `Agriculteur` appartenant à sa liste `membres` (`ajouterMembre` / `definirRepresentant`). La suppression du représentant courant ou du dernier membre est refusée (`409 Conflict`), ainsi que la suppression d'un agriculteur (ou d'une exploitation) responsable d'un matériel.

## Endpoints REST (`/api/exploitations`)

Tous les endpoints nécessitent une authentification JWT valide.

| Méthode | URL | Rôles autorisés | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/exploitations` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Lister toutes les exploitations adhérentes |
| `GET` | `/api/exploitations/{id}` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Consulter une exploitation et ses membres |
| `POST` | `/api/exploitations` | `ADMIN` | Créer une exploitation avec son représentant initial (`201 Created`) |
| `PUT` | `/api/exploitations/{id}` | `ADMIN` | Modifier une exploitation adhérente |
| `DELETE` | `/api/exploitations/{id}` | `ADMIN` | Supprimer une exploitation sans matériel sous responsabilité (`204 No Content`) |
| `GET` | `/api/exploitations/{id}/membres` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Lister les membres d'une exploitation |
| `POST` | `/api/exploitations/{id}/membres` | `ADMIN` | Ajouter un agriculteur membre à une exploitation (`201 Created`) |
| `PUT` | `/api/exploitations/{id}/membres/{agriculteurId}` | `ADMIN` | Modifier les coordonnées d'un membre |
| `DELETE` | `/api/exploitations/{id}/membres/{agriculteurId}` | `ADMIN` | Retirer un membre non représentant (`204 No Content`) |
| `PATCH` | `/api/exploitations/{id}/representant/{agriculteurId}` | `ADMIN` | Changer le représentant de l'exploitation |
