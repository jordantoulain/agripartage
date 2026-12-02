# Dictionnaire des données — AgriPartage (CUMA du Haut-Limousin)

Ce dictionnaire recense l'ensemble des données élémentaires issues des annexes 1 et 2 du sujet ainsi que des notes d'analyse. Conformément aux consignes, les **données calculées** et les **synonymes** ont été écartés du dictionnaire actif et sont explicitement signalés en fin de document.

---

## 1. Données élémentaires par concept

### Exploitation (Adhérent)

| Nom | Signification | Type | Taille / Format | Contraintes (obligatoire, unique, valeurs possibles) |
| :--- | :--- | :--- | :--- | :--- |
| `siret` | Numéro d'identification SIRET de l'exploitation agricole | Chaîne | 14 caractères (`NNNNNNNNNNNNNN`, ex. `81234567800019`) | Obligatoire, Unique |
| `raisonSociale` | Nom ou dénomination officielle de l'exploitation | Chaîne | Max 150 car. | Obligatoire |
| `formeJuridique` | Statut juridique de l'exploitation | Énumération (`FormeJuridique`) | — | Obligatoire ; valeurs : `INDIVIDUELLE`, `GAEC`, `EARL`, `SCEA` |
| `adresse` | Adresse postale du siège de l'exploitation | Chaîne | Max 255 car. | Obligatoire |
| `dateAdhesion` | Date d'adhésion de l'exploitation à la CUMA | Date (`LocalDate`) | `AAAA-MM-JJ` | Obligatoire |
| `nbPartsSociales` | Nombre de parts sociales souscrites à l'adhésion | Entier (`int`) | — | Obligatoire, `> 0` |

### Agriculteur (Personne / Associé / Membre)

| Nom | Signification | Type | Taille / Format | Contraintes (obligatoire, unique, valeurs possibles) |
| :--- | :--- | :--- | :--- | :--- |
| `nom` | Nom de famille de la personne | Chaîne | Max 80 car. | Obligatoire |
| `prenom` | Prénom de la personne | Chaîne | Max 80 car. | Obligatoire |
| `telephone` | Numéro de téléphone portable | Chaîne | 10 à 15 car. (ex. `06XXXXXXXX` ou format E.164) | Obligatoire |
| `email` | Adresse de messagerie électronique | Chaîne | Max 150 car. (format email RFC 5322) | Obligatoire, Unique |

### Matériel (Classe abstraite)

| Nom | Signification | Type | Taille / Format | Contraintes (obligatoire, unique, valeurs possibles) |
| :--- | :--- | :--- | :--- | :--- |
| `numeroInventaire` | Code d'inventaire interne attribué par la CUMA | Chaîne | Max 20 car. (ex. `MOI-01`, `TRA-03`) | Obligatoire, Unique |
| `designation` | Libellé descriptif du matériel | Chaîne | Max 150 car. | Obligatoire |
| `marque` | Marque du constructeur | Chaîne | Max 80 car. | Obligatoire |
| `modele` | Référence du modèle constructeur | Chaîne | Max 80 car. | Obligatoire |
| `dateAchat` | Date d'acquisition du matériel par la CUMA | Date (`LocalDate`) | `AAAA-MM-JJ` | Obligatoire |
| `prixAchat` | Montant d'acquisition du matériel en euros | Décimal (`BigDecimal`) | `10,2` (en €) | Obligatoire, `>= 0` |
| `etat` | État opérationnel courant du matériel | Énumération (`EtatMateriel`) | — | Obligatoire ; valeurs : `DISPONIBLE`, `EN_PANNE`, `EN_REVISION`, `REFORME` |

### Automoteur (Spécialisation de Matériel)

| Nom | Signification | Type | Taille / Format | Contraintes (obligatoire, unique, valeurs possibles) |
| :--- | :--- | :--- | :--- | :--- |
| `puissanceCh` | Puissance du moteur en chevaux | Entier (`int`) | — | Obligatoire (pour tout automoteur), `> 0` |
| `compteurHoraire` | Relevé courant du compteur d'heures moteur | Décimal (`BigDecimal`) | `8,1` (en heures, ex. `2323.0`) | Obligatoire (pour tout automoteur), `>= 0` |
| `immatriculation` | Numéro de plaque d'immatriculation routière | Chaîne | Max 15 car. (format SIV `AA-NNN-AA` ou FNI) | Facultatif (« pour la plupart »), Unique si renseigné |

### Outil attelé (Spécialisation de Matériel)

| Nom | Signification | Type | Taille / Format | Contraintes (obligatoire, unique, valeurs possibles) |
| :--- | :--- | :--- | :--- | :--- |
| `largeurTravail` | Largeur de travail de l'outil en mètres | Décimal (`BigDecimal`) | `5,2` (en m) | Obligatoire (pour tout outil attelé), `> 0` |
| `puissanceMinTracteur` | Puissance minimale du tracteur nécessaire pour tracter l'outil (en chevaux) | Entier (`int`) | — | Obligatoire (pour tout outil attelé), `> 0` |

### Catégorie et Tarif annuel

| Nom | Signification | Type | Taille / Format | Contraintes (obligatoire, unique, valeurs possibles) |
| :--- | :--- | :--- | :--- | :--- |
| `libelle` | Nom de la catégorie de matériel | Chaîne | Max 100 car. (ex. `Moissonneuse`, `Bétaillère`) | Obligatoire, Unique |
| `uniteFacturation` | Unité de mesure utilisée pour facturer la catégorie | Énumération (`UniteFacturation`) | — | Obligatoire ; valeurs : `HEURE`, `HECTARE`, `JOUR` |
| `avecChauffeurPossible` | Indique si la catégorie peut être proposée avec un chauffeur salarié (ensilage, moisson) | Booléen | `vrai` / `faux` | Obligatoire, `faux` par défaut |
| `annee` | Année civile d'application du tarif voté en AG (mars) | Entier (`int`) | 4 chiffres (`AAAA`, ex. `2026`) | Obligatoire ; couple `(categorie, annee)` unique |
| `tarifHT` | Prix unitaire hors taxes appliqué pour l'année et la catégorie | Décimal (`BigDecimal`) | `8,2` (en € HT) | Obligatoire, `> 0` |

### Réservation

| Nom | Signification | Type | Taille / Format | Contraintes (obligatoire, unique, valeurs possibles) |
| :--- | :--- | :--- | :--- | :--- |
| `numero` | Identifiant métier de la réservation | Chaîne | Max 20 car. (`R-NNNN`, ex. `R-0387`) | Obligatoire, Unique |
| `dateDebut` | Date et heure de début souhaitée pour la mise à disposition | DateHeure (`LocalDateTime`) | `AAAA-MM-JJ HH:MM` | Obligatoire |
| `dateFin` | Date et heure de fin prévue de la mise à disposition | DateHeure (`LocalDateTime`) | `AAAA-MM-JJ HH:MM` | Obligatoire, `> dateDebut` |
| `dateDemande` | Date et heure de dépôt de la demande de réservation | DateHeure (`LocalDateTime`) | `AAAA-MM-JJ HH:MM` | Obligatoire |
| `statut` | État d'avancement de la réservation | Énumération (`StatutReservation`) | — | Obligatoire ; valeurs : `DEMANDEE`, `CONFIRMEE`, `ANNULEE` |

### Bon de travail

| Nom | Signification | Type | Taille / Format | Contraintes (obligatoire, unique, valeurs possibles) |
| :--- | :--- | :--- | :--- | :--- |
| `numero` | Numéro du bon de travail | Chaîne | Max 20 car. (ex. `0412`) | Obligatoire, Unique |
| `dateUtilisation` | Date à laquelle l'utilisation réelle a eu lieu | Date (`LocalDate`) | `AAAA-MM-JJ` | Obligatoire |
| `quantiteRealisee` | Volume réalisé dans l'unité de facturation de la catégorie | Décimal (`BigDecimal`) | `8,2` (h, ha ou j) | Obligatoire, `> 0` |
| `commune` | Nom de la commune où le chantier a été réalisé | Chaîne | Max 100 car. | Obligatoire |
| `observations` | Commentaires saisis à la fin de l'utilisation | Chaîne | Max 500 car. | Facultatif |
| `compteurDepart` | Valeur du compteur horaire relevée au départ | Décimal (`BigDecimal`) | `8,1` (en h) | Facultatif (obligatoire si `Automoteur`, nul si `OutilAttele`), `>= 0` |
| `compteurRetour` | Valeur du compteur horaire relevée au retour | Décimal (`BigDecimal`) | `8,1` (en h) | Facultatif (obligatoire si `Automoteur`, nul si `OutilAttele`), `>= compteurDepart` |
| `heuresChauffeur` | Nombre d'heures de conduite facturées pour le chauffeur CUMA | Décimal (`BigDecimal`) | `5,2` (en h) | Facultatif (obligatoire et `> 0` uniquement si un chauffeur salarié est affecté) |
| `tauxHoraireChauffeur` | Taux horaire du chauffeur **figé à la date du bon** (copie du taux du salarié à ce moment-là), pour pouvoir recalculer la facture plus tard | Décimal (`BigDecimal`) | `6,2` (en €/h, ex. `31,00`) | Facultatif (obligatoire et `> 0` uniquement si un chauffeur est affecté) |

### Salarié

| Nom | Signification | Type | Taille / Format | Contraintes (obligatoire, unique, valeurs possibles) |
| :--- | :--- | :--- | :--- | :--- |
| `matricule` | Identifiant interne du salarié de la CUMA | Chaîne | Max 10 car. (ex. `S02`, `S03`) | Obligatoire, Unique |
| `nom` | Nom de famille du salarié | Chaîne | Max 80 car. | Obligatoire |
| `prenom` | Prénom du salarié | Chaîne | Max 80 car. | Obligatoire |
| `dateEmbauche` | Date d'entrée du salarié dans la CUMA | Date (`LocalDate`) | `AAAA-MM-JJ` | Obligatoire |
| `poste` | Fonction occupée par le salarié | Énumération (`PosteSalarie`) | — | Obligatoire ; valeurs : `CHAUFFEUR_MECANICIEN`, `MECANICIEN_ATELIER` |
| `tauxHoraireFacturation` | Tarif horaire HT facturé lors d'une prestation de chauffeur | Décimal (`BigDecimal`) | `6,2` (en €/h) | Obligatoire, `> 0` |

### Intervention (Fiche d'atelier)

| Nom | Signification | Type | Taille / Format | Contraintes (obligatoire, unique, valeurs possibles) |
| :--- | :--- | :--- | :--- | :--- |
| `numero` | Numéro de la fiche d'atelier | Chaîne | Max 20 car. (`A-AAAA-NNN`, ex. `A-2026-087`) | Obligatoire, Unique |
| `dateIntervention` | Date de réalisation de l'intervention à l'atelier | Date (`LocalDate`) | `AAAA-MM-JJ` | Obligatoire |
| `type` | Nature de l'intervention réalisée | Énumération (`TypeIntervention`) | — | Obligatoire ; valeurs : `ENTRETIEN_PREVENTIF`, `REPARATION_PANNE`, `REPARATION_CASSE` |
| `dureeHeures` | Temps passé par le mécanicien sur l'intervention | Décimal (`BigDecimal`) | `5,2` (en h) | Obligatoire, `> 0` |
| `description` | Compte rendu détaillé des opérations effectuées | Chaîne | Max 1000 car. | Obligatoire |
| `montantFranchise` | Montant HT de la franchise imputée à l'exploitation après casse | Décimal (`BigDecimal`) | `8,2` (en € HT) | Facultatif (renseigné uniquement si `type = REPARATION_CASSE` et franchise applicable), `>= 0` |

### Pièce et Utilisation de pièce

| Nom | Signification | Type | Taille / Format | Contraintes (obligatoire, unique, valeurs possibles) |
| :--- | :--- | :--- | :--- | :--- |
| `referenceFournisseur` | Référence catalogue du fournisseur de la pièce | Chaîne | Max 50 car. (ex. `84455012`, `GR-400`) | Obligatoire, Unique |
| `libelle` | Désignation de la pièce détachée | Chaîne | Max 150 car. | Obligatoire |
| `prixUnitaire` | Prix unitaire HT de la pièce en euros | Décimal (`BigDecimal`) | `8,2` (en € HT) | Obligatoire, `>= 0` |
| `quantiteStock` | Nombre d'unités disponibles en stock à l'atelier | Entier (`int`) | — | Obligatoire, `>= 0` |
| `quantiteUtilisee` | Nombre d'unités de cette pièce consommées pour une intervention donnée | Entier (`int`) | — | Obligatoire, `> 0` ; couple `(intervention, piece)` unique |
| `prixUnitaireApplique` | Prix unitaire HT de la pièce **figé au moment de l'intervention** (le prix catalogue de la pièce peut évoluer ensuite) | Décimal (`BigDecimal`) | `8,2` (en € HT, ex. `186,40`) | Obligatoire, `>= 0` ; toujours un prix **unitaire**, jamais un total de ligne |

### Facture

| Nom | Signification | Type | Taille / Format | Contraintes (obligatoire, unique, valeurs possibles) |
| :--- | :--- | :--- | :--- | :--- |
| `numero` | Numéro séquentiel annuel unique de la facture | Chaîne | 9 car. (`AAAA-NNNN`, ex. `2026-0214`) | Obligatoire, Unique |
| `annee` | Année de la période d'utilisation facturée | Entier (`int`) | 4 chiffres (`AAAA`, ex. `2026`) | Obligatoire ; triplet `(exploitation, annee, mois)` unique |
| `mois` | Mois de la période d'utilisation facturée | Entier (`int`) | `1` à `12` | Obligatoire ; triplet `(exploitation, annee, mois)` unique |
| `dateEmission` | Date d'émission de la facture (généralement au début du mois suivant) | Date (`LocalDate`) | `AAAA-MM-JJ` | Obligatoire |
| `statut` | Statut comptable de la facture | Énumération (`StatutFacture`) | — | Obligatoire ; valeurs : `EMISE`, `PAYEE`, `EN_RETARD` (voir remarque §2) |
| `datePaiement` | Date effective du règlement par l'exploitation | Date (`LocalDate`) | `AAAA-MM-JJ` | Facultatif (renseignée lorsque `statut = PAYEE`) |

---

## 2. Données calculées éliminées (non stockées)

Ces données apparaissent dans l'entretien ou dans les documents de l'annexe 2, mais elles se **calculent** (ou se déduisent) à partir des données élémentaires. Les stocker créerait une redondance et un risque d'incohérence.

1. **`dateEcheance` (Facture)** : toujours égale à `dateEmission + 30 jours` (annexe 1, document E).
2. **`montantHT` d'une ligne d'utilisation (document E)** : `quantiteRealisee × tarifHT` (tarif de la catégorie pour l'année de `dateUtilisation`).
3. **`Prix unitaire HT` d'une ligne de facture (document E)** : c'est le `tarifHT` de la catégorie pour l'année du bon (ou le `tauxHoraireChauffeur` du bon pour une ligne chauffeur), il n'est pas ressaisi sur la facture.
4. **`montantHT` du chauffeur sur un bon (document E)** : `heuresChauffeur × tauxHoraireChauffeur`.
5. **`totalHT` d'une facture (document E)** : somme des montants HT des bons rattachés et des franchises de casse rattachées.
6. **`montantTVA` d'une facture (document E)** : `totalHT × 20 %`, arrondi au centime.
7. **`totalTTC` d'une facture (document E)** : `totalHT + montantTVA`, arrondi au centime.
8. **Durée au compteur d'un automoteur (document C)** : `compteurRetour - compteurDepart` (ex. `2 323,0 - 2 314,5 = 8,5 h`).
9. **`coutPieces` d'une intervention (annexe 1)** : somme des `quantiteUtilisee × prixUnitaireApplique` des pièces consommées.
10. **`coutEntretien` annuel d'un matériel (annexe 1)** : somme des `coutPieces` des interventions de ce matériel dans l'année.
11. **Exploitation d'une réservation ou d'un bon (documents B et C)** : c'est l'exploitation du `demandeur` ou de l'`utilisateur`, puisqu'une personne ne travaille que pour une seule exploitation.
12. **Destinataire de la facture, « à l'attention de » (document E)** : c'est le `representant` de l'exploitation facturée.
13. **Désignation d'une ligne de facture (document E)** : elle se lit sur le matériel du bon (`designation`, `numeroInventaire`) ou sur la fiche d'atelier pour une franchise.

> [!NOTE]
> **Cas du statut `EN_RETARD`.** On peut le déduire (date du jour > `dateEcheance` et facture non payée). Il est quand même **conservé** dans l'attribut `statut`, car le sujet impose une énumération `StatutFacture` à trois valeurs (parties 1 et 3.2). Le passage de `EMISE` à `EN_RETARD` sera fait par une règle codée (traitement quotidien ou contrôle à la lecture), jamais par une saisie libre.

> [!NOTE]
> **Valeurs figées (ce ne sont pas des doublons).** `tauxHoraireChauffeur` (bon) et `prixUnitaireApplique` (utilisation de pièce) recopient une valeur **au moment de l'opération**. Ce ne sont pas des synonymes de `Salarie.tauxHoraireFacturation` ou de `Piece.prixUnitaire`, qui représentent la valeur **actuelle** et peuvent changer. Sans cette copie, recalculer une facture de l'an dernier ou le coût d'entretien d'une année passée donnerait un résultat faux.

---

## 3. Synonymes identifiés et unifiés

| Terme(s) rencontré(s) dans les annexes / notes | Terme retenu dans le modèle | Explication |
| :--- | :--- | :--- |
| *Adhérent* (au sens structure) / *Exploitation* | `Exploitation` | « Nos adhérents, ce sont des exploitations, pas des personnes » (annexe 1). |
| *Adhérent bénévole* / *Personne* / *Associé* / *Membre* / *Demandé par* (doc. B) / *Rempli par* (doc. C) | `Agriculteur` (avec un rôle) | Toujours une personne physique rattachée à une exploitation. Ses fonctions sont des rôles d'association : `membres`, `representant`, `responsable`, `demandeur`, `utilisateur`. |
| *Représentant* / *Destinataire, à l'attention de* (doc. E) | rôle `representant` | La personne qui reçoit les factures. |
| *Chauffeur CUMA* (doc. C, E) / *Mécanicien* (doc. D) / *Chauffeur-mécanicien* / *Mécanicien d'atelier* | `Salarie` (rôles `chauffeur`, `mecanicien`) | Ce sont des salariés de la CUMA, que l'on distingue par l'attribut `poste`. |
| *Moteur horaire* (prise de notes) / *Compteur* (doc. C) | `compteurHoraire` | Compteur d'heures des automoteurs. |
| *Fiche d'atelier* (doc. D) | `Intervention` | Le document D représente une intervention de l'atelier. |
| *Taux horaire du salarié* / *Taux horaire de facturation* | `tauxHoraireFacturation` | Taux horaire facturé quand le salarié conduit. |
| *Tarif 2025* / *Tarif 2026* (doc. A, une colonne par année) | `Tarif` (`annee`, `tarifHT`) | Une seule donnée « tarif » qualifiée par l'année, et non une colonne par année. |
| *Unité* (doc. A) / *Quantité … (heures, hectares ou jours)* | `uniteFacturation` | L'unité de la quantité réalisée est celle de la catégorie. |
| *Famille de matériel* | Spécialisation `Automoteur` / `OutilAttele` | Deux sous-classes de la classe abstraite `Materiel`. |
| *Référence* / *n°* (bon, réservation, fiche, facture) | `numero` | Identifiant métier (`0412`, `R-0387`, `A-2026-087`, `2026-0214`). |
