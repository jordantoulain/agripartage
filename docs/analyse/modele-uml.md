# Modèle conceptuel UML — AgriPartage (CUMA du Haut-Limousin)

> [!IMPORTANT]
> **Formalisation retenue : UML (diagramme de classes).** C'est le livrable officiel de la partie 1, car il se traduit directement dans la couche modèle Java de la partie 3. Le [MCD / MLD Merise](modele-mcd.md) n'est fourni qu'en complément, il décrit le même modèle.

Source Mermaid : [modele-uml.mmd](modele-uml.mmd).

## Diagramme de classes

```mermaid
classDiagram
    direction TB

    class Exploitation {
        -siret : String
        -raisonSociale : String
        -formeJuridique : FormeJuridique
        -adresse : String
        -dateAdhesion : LocalDate
        -nbPartsSociales : int
        +ajouterMembre(agriculteur : Agriculteur) void
        +definirRepresentant(agriculteur : Agriculteur) void
    }

    class Agriculteur {
        -nom : String
        -prenom : String
        -telephone : String
        -email : String
    }

    class Materiel {
        <<abstract>>
        -numeroInventaire : String
        -designation : String
        -marque : String
        -modele : String
        -dateAchat : LocalDate
        -prixAchat : BigDecimal
        -etat : EtatMateriel
        +coutEntretien(annee : int) BigDecimal
    }

    class Automoteur {
        -puissanceCh : int
        -compteurHoraire : BigDecimal
        -immatriculation : String
    }

    class OutilAttele {
        -largeurTravail : BigDecimal
        -puissanceMinTracteur : int
    }

    class Categorie {
        -libelle : String
        -uniteFacturation : UniteFacturation
        -avecChauffeurPossible : boolean
        +tarifPourAnnee(annee : int) BigDecimal
    }

    class Tarif {
        -annee : int
        -tarifHT : BigDecimal
    }

    class Reservation {
        -numero : String
        -dateDebut : LocalDateTime
        -dateFin : LocalDateTime
        -dateDemande : LocalDateTime
        -statut : StatutReservation
        +chevauche(autre : Reservation) boolean
        +confirmer() void
        +annuler() void
    }

    class BonDeTravail {
        -numero : String
        -dateUtilisation : LocalDate
        -quantiteRealisee : BigDecimal
        -commune : String
        -observations : String
        -compteurDepart : BigDecimal
        -compteurRetour : BigDecimal
        -heuresChauffeur : BigDecimal
        -tauxHoraireChauffeur : BigDecimal
        +getExploitation() Exploitation
        +montantHT() BigDecimal
    }

    class Salarie {
        -matricule : String
        -nom : String
        -prenom : String
        -dateEmbauche : LocalDate
        -poste : PosteSalarie
        -tauxHoraireFacturation : BigDecimal
    }

    class Intervention {
        -numero : String
        -dateIntervention : LocalDate
        -type : TypeIntervention
        -dureeHeures : BigDecimal
        -description : String
        -montantFranchise : BigDecimal
        +ajouterPiece(piece : Piece, quantite : int) void
        +coutPieces() BigDecimal
    }

    class Piece {
        -referenceFournisseur : String
        -libelle : String
        -prixUnitaire : BigDecimal
        -quantiteStock : int
    }

    class UtilisationPiece {
        <<association>>
        -quantiteUtilisee : int
        -prixUnitaireApplique : BigDecimal
        +cout() BigDecimal
    }

    class Facture {
        -numero : String
        -annee : int
        -mois : int
        -dateEmission : LocalDate
        -statut : StatutFacture
        -datePaiement : LocalDate
        +dateEcheance() LocalDate
        +ajouterBon(bon : BonDeTravail) void
        +ajouterFranchise(intervention : Intervention) void
        +totalHT() BigDecimal
        +totalTTC() BigDecimal
    }

    class FormeJuridique {
        <<enumeration>>
        INDIVIDUELLE
        GAEC
        EARL
        SCEA
    }

    class EtatMateriel {
        <<enumeration>>
        DISPONIBLE
        EN_PANNE
        EN_REVISION
        REFORME
    }

    class UniteFacturation {
        <<enumeration>>
        HEURE
        HECTARE
        JOUR
    }

    class StatutReservation {
        <<enumeration>>
        DEMANDEE
        CONFIRMEE
        ANNULEE
    }

    class PosteSalarie {
        <<enumeration>>
        CHAUFFEUR_MECANICIEN
        MECANICIEN_ATELIER
    }

    class TypeIntervention {
        <<enumeration>>
        ENTRETIEN_PREVENTIF
        REPARATION_PANNE
        REPARATION_CASSE
    }

    class StatutFacture {
        <<enumeration>>
        EMISE
        PAYEE
        EN_RETARD
    }

    Materiel <|-- Automoteur
    Materiel <|-- OutilAttele

    Exploitation "1" -- "1..*" Agriculteur : +exploitation / +membres
    Exploitation "0..1" --> "1" Agriculteur : +representant

    Materiel "0..*" --> "1" Agriculteur : +responsable
    Materiel "0..*" --> "1" Categorie : +categorie
    Categorie "1" *-- "0..*" Tarif : +categorie / +tarifs

    Reservation "0..*" --> "1" Materiel : +materiel
    Reservation "0..*" --> "1" Agriculteur : +demandeur
    Reservation "0..1" -- "0..*" BonDeTravail : +reservation / +bons

    BonDeTravail "0..*" --> "1" Materiel : +materiel
    BonDeTravail "0..*" --> "1" Agriculteur : +utilisateur
    BonDeTravail "0..*" --> "0..1" Salarie : +chauffeur

    Materiel "1" -- "0..*" Intervention : +materiel / +interventions
    Intervention "0..*" --> "1" Salarie : +mecanicien
    Intervention "0..*" --> "0..1" BonDeTravail : +bonOrigine
    Intervention "1" *-- "0..*" UtilisationPiece : +intervention / +consommations
    UtilisationPiece "0..*" --> "1" Piece : +piece

    Facture "0..*" --> "1" Exploitation : +exploitation
    Facture "0..1" -- "0..*" BonDeTravail : +facture / +bons
    Facture "0..1" -- "0..*" Intervention : +facture / +franchises

    note for UtilisationPiece "Classe d association entre Intervention et Piece : quantite et prix fige"
    note for BonDeTravail "Exploitation facturee = exploitation de l utilisateur (derivee)"
```

## Décompte des classes (exigence : 8 à 11)

| # | Classe métier | Remarque |
| :-- | :--- | :--- |
| 1 | `Exploitation` | Adhérent de la CUMA |
| 2 | `Agriculteur` | Personne physique membre d'une exploitation |
| 3 | `Materiel` (abstraite) → `Automoteur`, `OutilAttele` | **Une seule famille** : la hiérarchie est imposée par le sujet (partie 3.2) et ne représente qu'un concept, le matériel |
| 4 | `Categorie` | Porte l'unité de facturation |
| 5 | `Tarif` | Tarif d'une catégorie pour une année (historique) |
| 6 | `Reservation` | |
| 7 | `BonDeTravail` | |
| 8 | `Salarie` | |
| 9 | `Intervention` | Fiche d'atelier |
| 10 | `Piece` | |
| 11 | `Facture` | |

**Total : 11 classes métier.** `UtilisationPiece` n'est pas une classe métier de plus : c'est la **classe d'association** de la relation `Intervention * — * Piece`, qui porte la quantité utilisée et le prix figé. Les 7 énumérations sont des types de valeurs, pas des classes métier.

## Choix structurels

- **Héritage** : `Materiel` est abstraite et se spécialise en `Automoteur` et `OutilAttele` (partition complète et disjointe).
- **Pas d'association redondante** : `Reservation` et `BonDeTravail` ne sont pas reliés directement à `Exploitation`. Une personne ne travaille que pour une seule exploitation, donc l'exploitation se déduit du `demandeur` ou de l'`utilisateur` (`bon.getExploitation()` = `utilisateur.getExploitation()`).
- **Valeurs figées pour l'historique** : `BonDeTravail.tauxHoraireChauffeur` et `UtilisationPiece.prixUnitaireApplique` recopient le taux et le prix au moment de l'opération. Ainsi, une facture recalculée ou un coût d'entretien d'une année passée ne changent pas quand le taux d'un salarié ou le prix d'une pièce évoluent. Les tarifs de catégorie, eux, sont historisés par année dans `Tarif`.
- **Navigabilité** : les flèches `-->` sont unidirectionnelles. Les traits `--` avec un rôle à chaque bout sont bidirectionnels, entretenus des deux côtés par des méthodes dédiées. Les compositions `*--` lient le cycle de vie des `Tarif` à leur `Categorie` et des `UtilisationPiece` à leur `Intervention`.
- **Visibilités** : attributs privés (`-`), méthodes métier publiques (`+`).
