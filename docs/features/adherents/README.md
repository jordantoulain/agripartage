# Feature `adherents` — Exploitations & Agriculteurs

Documentation technique de la feature `features/adherents/` (issue **#15**).

## Règles de gestion couvertes (`RG1`–`RG3`)

- **RG1** : Une `Exploitation` possède un `siret` unique de 14 chiffres, une `raisonSociale`, une `formeJuridique` (`INDIVIDUELLE`, `GAEC`, `EARL`, `SCEA`), une `adresse`, une `dateAdhesion` et un nombre de parts sociales strictement positif (`nbPartsSociales > 0`).
- **RG2** : Un `Agriculteur` est rattaché à une seule `Exploitation` (`@ManyToOne(optional = false)`) et dispose d'un `email` unique.
- **RG3** : Chaque `Exploitation` est créée avec un représentant initial et ne peut désigner comme `representant` qu'un `Agriculteur` appartenant à sa liste `membres` (`ajouterMembre` / `definirRepresentant`).

## Endpoints REST (`/api/exploitations`)

Tous les endpoints nécessitent une authentification JWT valide.

| Méthode | URL | Description |
|---|---|---|
| `GET` | `/api/exploitations` | Lister toutes les exploitations adhérentes |
| `GET` | `/api/exploitations/{id}` | Consulter une exploitation et ses membres |
| `POST` | `/api/exploitations` | Créer une exploitation avec son représentant initial (`201 Created`) |
| `POST` | `/api/exploitations/{id}/membres` | Ajouter un agriculteur membre à une exploitation (`201 Created`) |
| `PATCH` | `/api/exploitations/{id}/representant/{agriculteurId}` | Changer le représentant de l'exploitation |
