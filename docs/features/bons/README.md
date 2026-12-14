# Feature `bons` — Bons de travail

Documentation technique de la feature `features/bons/` (issue **#18**).

## Règles de gestion couvertes (`RG15`–`RG19`)

- **RG15** : Un `BonDeTravail` constate l'utilisation réelle d'un `Materiel` par un `Agriculteur` (`utilisateur`), dans une `commune`, pour une `quantiteRealisee > 0` dans l'unité de facturation de la catégorie.
- **RG16** : L'exploitation facturée est toujours dérivée de l'utilisateur (`getExploitation()` = `utilisateur.getExploitation()`).
- **RG17** : Un bon peut être rattaché à `0..1` `Reservation` (les bons sans réservation sont autorisés pour les dépannages). Un bon rattaché interdit l'annulation de la réservation (`RG14` branchée dans `ReservationService`) et retire celle-ci de `/api/reservations/a-verifier` (anomalie #7).
- **RG18** : Pour un `Automoteur`, `compteurDepart` (`>= 0`) et `compteurRetour` (`>= compteurDepart`) sont obligatoires ; pour un `OutilAttele`, ils sont ignorés (`null`). À l'enregistrement ou modification d'un bon, si `compteurRetour` dépasse le relevé courant de l'automoteur, celui-ci est mis à jour automatiquement.
- **RG19** : Un chauffeur `Salarie` (`0..1`, prérequis introduit dans `features/atelier/`) n'est accepté que si `materiel.getCategorie().isAvecChauffeurPossible()` est vrai, avec `heuresChauffeur > 0` et `tauxHoraireChauffeur` figé au moment de la création du bon.
- **Calcul (`montantHT()`)** : `quantiteRealisee × tarifPourAnnee(dateUtilisation.getYear())` + `heuresChauffeur × tauxHoraireChauffeur`, arrondi au centime (`HALF_UP`).

## Endpoints REST (`/api/bons`)

Tous les endpoints nécessitent une authentification JWT valide.

| Méthode | URL | Rôles autorisés | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/bons` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Lister et filtrer les bons (`?exploitationId=`, `?annee=&mois=`, `?materielId=`) |
| `GET` | `/api/bons/{id}` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Consulter un bon de travail par identifiant |
| `POST` | `/api/bons` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Enregistrer un bon de travail (`201 Created`) |
| `PUT` | `/api/bons/{id}` | `ADMIN` | Modifier un bon de travail existant |
| `DELETE` | `/api/bons/{id}` | `ADMIN` | Supprimer un bon de travail (`204 No Content`) |
