# Feature `reservations` — Planning & Réservations

Documentation technique de la feature `features/reservations/` (issue **#17**).

## Règles de gestion couvertes (`RG11`–`RG14`)

- **RG11** : Une `Reservation` porte sur un seul `Materiel`, est demandée par un `Agriculteur` (l'exploitation concernée est déduite via `demandeur.getExploitation()`), conserve sa `dateDemande` (ordre « premier arrivé, premier servi ») et impose `dateFin > dateDebut`.
- **RG12** : Créée au statut `DEMANDEE`, elle ne peut passer `CONFIRMEE` via `confirmer()` que si le matériel est à l'état `DISPONIBLE`.
- **RG13** : Deux réservations `CONFIRMEE` d'un même matériel ne peuvent jamais se chevaucher (`chevauche(Reservation)` vérifie le recouvrement strict `dateDebut < autre.dateFin && dateFin > autre.dateDebut`).
- **RG14** : `annuler(boolean possedeBonsDeTravail)` refuse l'annulation si la réservation est déjà `ANNULEE` ou si elle a donné lieu à au moins un `BonDeTravail`. *(Le contrôle via `bonDeTravailRepository.existsByReservationId(id)` sera branché dans l'issue #18 `bons`.)*

## Contrôles métier complémentaires

- **Alerte panne (anomalie #4)** : `GET /api/reservations/alertes-panne` signale les réservations confirmées à venir dont le matériel est passé à l'état `EN_PANNE`.
- **Réservations passées à contrôler (anomalie #7)** : `GET /api/reservations/a-verifier` liste les réservations confirmées dont la date de fin est dépassée *(le filtrage excluant celles déjà associées à un bon de travail sera branché dans l'issue #18)*.

## Endpoints REST (`/api/reservations`)

Tous les endpoints nécessitent une authentification JWT valide.

| Méthode | URL | Rôles autorisés | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/reservations` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Consulter le planning (filtres optionnels `?materielId=` et `?statut=`) |
| `GET` | `/api/reservations/{id}` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Consulter une réservation par identifiant |
| `GET` | `/api/reservations/alertes-panne` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Lister les réservations confirmées à venir sur matériel `EN_PANNE` |
| `GET` | `/api/reservations/a-verifier` | `ADMIN`, `SALARIE` | Lister les réservations confirmées passées à vérifier avant facturation |
| `POST` | `/api/reservations` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Créer une demande de réservation (`201 Created`, statut `DEMANDEE`) |
| `PUT` | `/api/reservations/{id}` | `ADMIN` | Modifier une réservation encore au statut `DEMANDEE` |
| `PATCH` | `/api/reservations/{id}/confirmer` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Confirmer une réservation (disponibilité + anti-chevauchement) |
| `PATCH` | `/api/reservations/{id}/annuler` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Annuler une réservation |
| `DELETE` | `/api/reservations/{id}` | `ADMIN` | Supprimer une réservation non confirmée (`204 No Content`) |
