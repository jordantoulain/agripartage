# Contrôle sur les données réelles — AgriPartage (annexe 2)

En croisant les documents A à E (tarifs, planning du hangar, bon n° 0412, fiche d'atelier A-2026-087, facture 2026-0214), on relève les anomalies suivantes. Pour chacune, on indique si **le modèle seul** l'empêche ou si **une règle doit être codée** (contrainte, méthode métier, déclencheur).

| # | Anomalie | Documents | Traitement |
| :-- | :--- | :--- | :--- |
| 1 | Deux réservations confirmées qui se chevauchent sur MOI-01 | B | Règle codée |
| 2 | Réservation BET-01 sans heures, fin = début | B | Modèle + règle codée |
| 3 | Planning sans date de demande, sans année, sans numéro | B, C | Modèle seul |
| 4 | Réservation confirmée sur un matériel cassé | B, C, D | Règle codée |
| 5 | Exploitations et personnes saisies en texte libre ambigu | B, C | Modèle seul |
| 6 | Prix de la graisse ambigu (unitaire ou total ?) | D | Modèle seul |
| 7 | Réservation de deux jours mais un seul bon facturé | B, C, E | Règle codée (détection) |

---

## 1. Chevauchement de deux réservations confirmées sur MOI-01

- **Constat** : deux réservations **confirmées** de la moissonneuse `MOI-01` se recouvrent le 14/08 de 14:00 à 20:00 :
  - GAEC des Trois Chênes (J. Peyrat) : du 13/08 07:00 au 14/08 20:00 ;
  - EARL Mazaud (P. Mazaud) : du 14/08 14:00 au 15/08 20:00.
- **Traitement : règle codée.** Le modèle autorise plusieurs réservations (`0..*`) sur un même matériel. `Reservation.chevauche(autre)` détecte le recouvrement et `Reservation.confirmer()` refuse la confirmation (`IllegalStateException`) si une autre réservation confirmée du même matériel la chevauche (RG13).

## 2. Réservation BET-01 sans heures et de durée nulle

- **Constat** : la réservation de la bétaillère `BET-01` (SCEA du Puy Moëlle, C. Vergne, annulée) indique « 16/08 » en début et en fin, sans heure. La période est ambiguë, voire de durée nulle.
- **Traitement : modèle + règle codée.** Le modèle impose des `LocalDateTime` obligatoires pour `dateDebut` et `dateFin` (date **et** heure). Le constructeur de `Reservation` refuse une fin antérieure ou égale au début (RG11).

## 3. Informations absentes du planning papier

- **Constat** : le planning ne conserve ni la date de demande (pourtant nécessaire pour la règle du « premier arrivé, premier servi »), ni l'année des créneaux (« 13/08 »), ni le numéro de réservation, alors que le bon 0412 cite `R-0387`.
- **Traitement : modèle seul.** `numero` (unique), `dateDemande`, `dateDebut` et `dateFin` sont obligatoires (`nullable = false`) et exigés par le constructeur métier : une réservation incomplète ne peut pas être créée.

## 4. Réservation confirmée sur un matériel endommagé

- **Constat** : sur le bon 0412 du 14/08, J. Peyrat signale « Bruit au batteur en fin de journée, courroie abîmée ». La réparation après casse n'a lieu que le 16/08 (fiche A-2026-087), alors que l'EARL Mazaud avait une réservation confirmée jusqu'au 15/08 20:00.
- **Traitement : règle codée.** Le modèle stocke `Materiel.etat`, mais c'est `Reservation.confirmer()` qui doit refuser la confirmation si l'état n'est pas `DISPONIBLE` (RG12). Quand un matériel passe `EN_PANNE`, l'application doit aussi signaler les réservations confirmées à venir.

## 5. Exploitations et personnes en texte libre

- **Constat** : le planning désigne les personnes par une initiale (« J. Peyrat », « A. Peyrat » au sein du même GAEC). « Ferme Lascaux » n'a ni SIRET ni forme juridique, et l'exploitation est recopiée à la main à côté du nom de la personne, au risque d'incohérences.
- **Traitement : modèle seul.** Le texte libre est remplacé par une association obligatoire vers un `Agriculteur` identifié (nom, prénom, email unique), lui-même rattaché à une seule `Exploitation` (SIRET unique, forme juridique obligatoire). L'exploitation d'une réservation ou d'un bon n'est plus saisie : elle se **déduit** de la personne (RG11, RG16), donc elle ne peut plus contredire la personne.

## 6. Prix ambigu des cartouches de graisse

- **Constat** : la fiche A-2026-087 indique « 2 × cartouche de graisse réf. GR-400 (9,80 €) ». On ne sait pas si 9,80 € est le prix unitaire (total 19,60 €) ou le total de la ligne (4,90 € l'unité). La courroie, elle, est « 1 × … (186,40 €) », où les deux lectures coïncident.
- **Traitement : modèle seul.** `UtilisationPiece` stocke séparément `quantiteUtilisee` et `prixUnitaireApplique` (toujours unitaire). Le coût de la ligne n'est jamais saisi, il est calculé par `coutPieces()`. L'ambiguïté devra être levée auprès de l'atelier lors de la reprise des données.

## 7. Réservation de deux jours, un seul bon facturé

- **Constat** : la réservation confirmée du GAEC sur MOI-01 couvre le 13/08 (dès 07:00) et le 14/08, mais la facture 2026-0214 ne contient que le bon 0412 du 14/08. Soit le bon du 13/08 a été perdu (perte de chiffre d'affaires), soit le matériel n'a pas servi ce jour-là, sans que ce soit tracé.
- **Traitement : règle codée (détection).** Le modèle autorise une réservation sans bon (`0..*`), ce qui est légitime. Une méthode de contrôle doit lister les réservations confirmées dont la période est passée et qui n'ont pas de bon pour chaque jour réservé, afin que le responsable du matériel les vérifie avant la facturation du mois.

---

## Points vérifiés et cohérents

- **Compteurs du bon 0412** : de 2 314,5 h à 2 323,0 h, soit 8,5 h, ce qui correspond aux 8,5 h du chauffeur T. Brousse. Le constructeur de `BonDeTravail` impose compteur de retour ≥ compteur de départ pour un automoteur (RG18).
- **Facture 2026-0214** : 138,00 + 2 553,00 + 263,50 + 150,00 = 3 104,50 € HT, TVA 620,90 €, TTC 3 725,40 €. L'échéance tombe bien 30 jours après l'émission (05/09 → 05/10). Les deux bons sont d'août 2026 et du GAEC. `Facture.ajouterBon()` refuse un bon déjà facturé, d'une autre exploitation ou d'un autre mois (RG26).
- **Tracteur + charrue de la Ferme Lascaux** : deux réservations distinctes (TRA-03 et CHA-01) sur la même période. C'est conforme à l'entretien (« ça fait deux réservations »), donc ce n'est pas une anomalie.
