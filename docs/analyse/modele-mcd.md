# Modèle Merise (MCD & MLD) — AgriPartage (complément)

> [!NOTE]
> Le livrable officiel de la partie 1 est le [diagramme de classes UML](modele-uml.md). Ce MCD / MLD décrit **le même modèle** en notation Merise, en complément (et pour une saisie éventuelle dans Looping, dont le format `.loo` est binaire et ne peut pas être généré automatiquement).

Source Mermaid : [modele-mcd.mmd](modele-mcd.mmd).

## 1. MCD

Entités avec identifiant `[ID]`, associations en ovale, cardinalités Merise, héritage en partition `XT` (exclusion + totalité). `CONSOMMER` est une association porteuse de données.

```mermaid
flowchart TB
    classDef entite fill:#f0f7ff,stroke:#1d4ed8,stroke-width:2px,color:#0f172a
    classDef assoc fill:#fefce8,stroke:#ca8a04,stroke-width:1.5px,color:#0f172a
    classDef heritage fill:#f3e8ff,stroke:#7e22ce,stroke-width:1.5px,color:#0f172a

    E_EXP["EXPLOITATION\n──────────\n[ID] id_exploitation\nsiret\nraison_sociale\nforme_juridique\nadresse\ndate_adhesion\nnb_parts_sociales"]:::entite

    E_AGR["AGRICULTEUR\n──────────\n[ID] id_agriculteur\nnom\nprenom\ntelephone\nemail"]:::entite

    E_MAT["MATERIEL\n──────────\n[ID] id_materiel\nnumero_inventaire\ndesignation\nmarque\nmodele\ndate_achat\nprix_achat\netat"]:::entite

    H_XT{"XT - Partition"}:::heritage

    E_AUT["AUTOMOTEUR\n──────────\npuissance_ch\ncompteur_horaire\nimmatriculation"]:::entite

    E_OUT["OUTIL_ATTELE\n──────────\nlargeur_travail\npuissance_min_tracteur"]:::entite

    E_CAT["CATEGORIE\n──────────\n[ID] id_categorie\nlibelle\nunite_facturation\navec_chauffeur_possible"]:::entite

    E_TAR["TARIF\n──────────\n[ID] id_tarif\nannee\ntarif_ht"]:::entite

    E_RES["RESERVATION\n──────────\n[ID] id_reservation\nnumero\ndate_debut\ndate_fin\ndate_demande\nstatut"]:::entite

    E_BON["BON_DE_TRAVAIL\n──────────\n[ID] id_bon\nnumero\ndate_utilisation\nquantite_realisee\ncommune\nobservations\ncompteur_depart\ncompteur_retour\nheures_chauffeur\ntaux_horaire_chauffeur"]:::entite

    E_SAL["SALARIE\n──────────\n[ID] id_salarie\nmatricule\nnom\nprenom\ndate_embauche\nposte\ntaux_horaire_facturation"]:::entite

    E_INT["INTERVENTION\n──────────\n[ID] id_intervention\nnumero\ndate_intervention\ntype_intervention\nduree_heures\ndescription\nmontant_franchise"]:::entite

    E_PIE["PIECE\n──────────\n[ID] id_piece\nreference_fournisseur\nlibelle\nprix_unitaire\nquantite_stock"]:::entite

    E_FAC["FACTURE\n──────────\n[ID] id_facture\nnumero\nannee\nmois\ndate_emission\nstatut\ndate_paiement"]:::entite

    A_APP(["APPARTENIR"]):::assoc
    A_REP(["REPRESENTER"]):::assoc
    A_SUP(["SUPERVISER"]):::assoc
    A_CAT(["CATEGORISER"]):::assoc
    A_TAR(["APPLIQUER"]):::assoc
    A_CMAT(["CONCERNER"]):::assoc
    A_DEM(["DEMANDER"]):::assoc
    A_CONC(["CONCRETISER"]):::assoc
    A_UMAT(["UTILISER"]):::assoc
    A_REM(["REMPLIR"]):::assoc
    A_COND(["CONDUIRE"]):::assoc
    A_FBON(["FACTURER"]):::assoc
    A_ADR(["ADRESSER"]):::assoc
    A_SUB(["SUBIR"]):::assoc
    A_EFF(["EFFECTUER"]):::assoc
    A_CAS(["PROVOQUER_CASSE"]):::assoc
    A_FRA(["IMPUTER_FRANCHISE"]):::assoc
    A_CONS(["CONSOMMER\n──────────\nquantite_utilisee\nprix_unitaire_applique"]):::assoc

    E_EXP ---|"1,n"| A_APP ---|"1,1"| E_AGR
    E_EXP ---|"1,1"| A_REP ---|"0,1"| E_AGR

    E_AGR ---|"0,n"| A_SUP ---|"1,1"| E_MAT
    E_CAT ---|"0,n"| A_CAT ---|"1,1"| E_MAT
    E_CAT ---|"0,n"| A_TAR ---|"1,1"| E_TAR

    E_MAT --- H_XT
    H_XT --> E_AUT
    H_XT --> E_OUT

    E_MAT ---|"0,n"| A_CMAT ---|"1,1"| E_RES
    E_AGR ---|"0,n"| A_DEM ---|"1,1"| E_RES

    E_RES ---|"0,n"| A_CONC ---|"0,1"| E_BON
    E_MAT ---|"0,n"| A_UMAT ---|"1,1"| E_BON
    E_AGR ---|"0,n"| A_REM ---|"1,1"| E_BON
    E_SAL ---|"0,n"| A_COND ---|"0,1"| E_BON

    E_FAC ---|"0,n"| A_FBON ---|"0,1"| E_BON
    E_EXP ---|"0,n"| A_ADR ---|"1,1"| E_FAC

    E_MAT ---|"0,n"| A_SUB ---|"1,1"| E_INT
    E_SAL ---|"0,n"| A_EFF ---|"1,1"| E_INT
    E_BON ---|"0,n"| A_CAS ---|"0,1"| E_INT
    E_FAC ---|"0,n"| A_FRA ---|"0,1"| E_INT

    E_INT ---|"0,n"| A_CONS ---|"0,n"| E_PIE
```

**11 entités** si l'on compte la hiérarchie `MATERIEL` / `AUTOMOTEUR` / `OUTIL_ATTELE` comme un seul concept (voir le décompte dans [modele-uml.md](modele-uml.md)). Il n'y a pas d'association directe `EXPLOITATION`–`RESERVATION` ni `EXPLOITATION`–`BON_DE_TRAVAIL` : l'exploitation se déduit de l'agriculteur (cardinalité `1,1` dans `APPARTENIR`).

## 2. MLD (notation relationnelle)

Clés primaires <u>soulignées</u>, clés étrangères précédées de `#`. L'héritage est traduit par une table mère et une table par fille, qui partagent la clé `id_materiel`.

- **EXPLOITATION** (<u>id_exploitation</u>, siret, raison_sociale, forme_juridique, adresse, date_adhesion, nb_parts_sociales, #id_representant)
- **AGRICULTEUR** (<u>id_agriculteur</u>, nom, prenom, telephone, email, #id_exploitation)
- **CATEGORIE** (<u>id_categorie</u>, libelle, unite_facturation, avec_chauffeur_possible)
- **TARIF** (<u>id_tarif</u>, annee, tarif_ht, #id_categorie)
- **MATERIEL** (<u>id_materiel</u>, numero_inventaire, designation, marque, modele, date_achat, prix_achat, etat, #id_categorie, #id_responsable)
- **AUTOMOTEUR** (<u>#id_materiel</u>, puissance_ch, compteur_horaire, immatriculation)
- **OUTIL_ATTELE** (<u>#id_materiel</u>, largeur_travail, puissance_min_tracteur)
- **RESERVATION** (<u>id_reservation</u>, numero, date_debut, date_fin, date_demande, statut, #id_materiel, #id_demandeur)
- **SALARIE** (<u>id_salarie</u>, matricule, nom, prenom, date_embauche, poste, taux_horaire_facturation)
- **FACTURE** (<u>id_facture</u>, numero, annee, mois, date_emission, statut, date_paiement, #id_exploitation)
- **BON_DE_TRAVAIL** (<u>id_bon</u>, numero, date_utilisation, quantite_realisee, commune, observations, compteur_depart, compteur_retour, heures_chauffeur, taux_horaire_chauffeur, #id_materiel, #id_utilisateur, #id_reservation, #id_chauffeur, #id_facture)
- **INTERVENTION** (<u>id_intervention</u>, numero, date_intervention, type_intervention, duree_heures, description, montant_franchise, #id_materiel, #id_mecanicien, #id_bon_origine, #id_facture)
- **PIECE** (<u>id_piece</u>, reference_fournisseur, libelle, prix_unitaire, quantite_stock)
- **CONSOMMER** (<u>#id_intervention</u>, <u>#id_piece</u>, quantite_utilisee, prix_unitaire_applique)

Contraintes d'unicité complémentaires : `siret`, `email`, `numero_inventaire`, `immatriculation`, `libelle` (catégorie), (`id_categorie`, `annee`) dans TARIF, `numero` de réservation, de bon, d'intervention et de facture, `matricule`, `reference_fournisseur`, (`id_exploitation`, `annee`, `mois`) dans FACTURE.
