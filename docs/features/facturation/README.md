# Feature `facturation` — Facturation mensuelle

Documentation technique de la feature `features/facturation/` (issue **#20**).

## Règles de gestion couvertes (`RG24`–`RG28`)

- **RG24** : Une `Facture` possède un `numero` unique au format `AAAA-NNNN` et concerne une seule `Exploitation` pour un couple `(annee, mois)` unique (`@UniqueConstraint(columnNames = {"id_exploitation", "annee", "mois"})`).
- **RG25** : La date d'échéance est calculée à `dateEmission + 30 jours` (`dateEcheance()`). Toute facture `EMISE` non réglée dont la date d'échéance est dépassée bascule automatiquement au statut `EN_RETARD` (`verifierRetard`, appliqué à la lecture et via `POST /api/factures/verifier-retards`).
- **RG26** : Un `BonDeTravail` n'est facturé qu'une seule fois (`BonDeTravail.facture`), uniquement pour l'exploitation de son utilisateur et pour la période `(annee, mois)` de sa `dateUtilisation`.
- **RG27** : Une franchise de réparation après casse (`Intervention` de type `REPARATION_CASSE` avec `montantFranchise != null`) n'est facturée qu'une seule fois (`Intervention.facture`), sur une facture de l'exploitation du `bonOrigine`.
- **RG28** : `totalHT()` additionne les `montantHT()` des bons et les `montantFranchise` des casses ; `montantTVA()` applique une TVA de 20 % arrondie au centime (`HALF_UP`) ; `totalTTC()` vaut `totalHT + montantTVA`.

## Endpoints REST (`/api/factures`)

Tous les endpoints nécessitent une authentification JWT valide.

| Méthode | URL | Rôles autorisés | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/factures` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Lister les factures (`?exploitationId=`, `?statut=` optionnels) |
| `GET` | `/api/factures/{id}` | `ADMIN`, `SALARIE`, `AGRICULTEUR` | Consulter une facture par identifiant |
| `POST` | `/api/factures` | `ADMIN` | Émettre une facture mensuelle (`201 Created`) |
| `PATCH` | `/api/factures/{id}/paiement` | `ADMIN` | Enregistrer la date de règlement (`PAYEE`) |
| `POST` | `/api/factures/verifier-retards` | `ADMIN`, `SALARIE` | Contrôler les échéances dépassées et basculer en `EN_RETARD` |
| `DELETE` | `/api/factures/{id}` | `ADMIN` | Supprimer une facture non réglée (`204 No Content`) |
