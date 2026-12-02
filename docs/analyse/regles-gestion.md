# Règles de gestion — AgriPartage (CUMA du Haut-Limousin)

Chaque règle tient en une phrase et se vérifie sur le [modèle UML](modele-uml.md) : classe, attribut, énumération, multiplicité, héritage ou méthode métier.

---

## Adhérents (exploitations et agriculteurs)

1. **RG1** : Une exploitation adhérente est identifiée par un numéro SIRET unique, relève d'une forme juridique (individuelle, GAEC, EARL ou SCEA) et souscrit au moins une part sociale à sa date d'adhésion.
2. **RG2** : Chaque agriculteur (personne physique) travaille pour une et une seule exploitation et possède une adresse électronique unique.
3. **RG3** : Chaque exploitation compte au moins un agriculteur et désigne exactement un de ses membres comme représentant auprès de la CUMA, qui reçoit les factures.

## Matériel, catégories et tarifs

4. **RG4** : Tout matériel est identifié par un numéro d'inventaire unique, possède un état (disponible, en panne, en révision ou réformé) et est obligatoirement soit un automoteur, soit un outil attelé.
5. **RG5** : Un automoteur possède obligatoirement une puissance en chevaux et un compteur horaire, et éventuellement un numéro d'immatriculation unique.
6. **RG6** : Un outil attelé possède obligatoirement une largeur de travail en mètres et une puissance minimale de tracteur en chevaux.
7. **RG7** : Chaque matériel a un et un seul agriculteur responsable bénévole, et un même agriculteur peut être responsable de plusieurs matériels.
8. **RG8** : Chaque matériel appartient à une et une seule catégorie, qui fixe l'unité de facturation (heure, hectare ou jour) commune à tous ses matériels.
9. **RG9** : Une catégorie a au plus un tarif hors taxes par année, voté en assemblée générale et conservé d'une année sur l'autre.
10. **RG10** : Une catégorie indique si son matériel peut être proposé avec chauffeur, ce qui n'est le cas que pour l'ensilage et la moisson.

## Réservations

11. **RG11** : Une réservation porte sur un seul matériel, est demandée par un agriculteur (l'exploitation concernée est celle de ce demandeur), conserve sa date de demande et a une date et heure de fin strictement postérieure à sa date et heure de début.
12. **RG12** : Une réservation est créée au statut « demandée » et ne peut être confirmée que si son matériel est disponible.
13. **RG13** : Deux réservations confirmées d'un même matériel ne doivent jamais avoir des périodes qui se chevauchent.
14. **RG14** : Une réservation ne peut être annulée ni si elle est déjà annulée, ni si elle a donné lieu à un bon de travail.

## Utilisation et bons de travail

15. **RG15** : Un bon de travail constate l'utilisation réelle d'un matériel par un agriculteur, dans une commune, pour une quantité strictement positive exprimée dans l'unité de la catégorie du matériel.
16. **RG16** : L'exploitation à qui l'on impute un bon de travail est l'exploitation de l'agriculteur qui l'a rempli.
17. **RG17** : Un bon de travail découle d'au plus une réservation (zéro en cas de dépannage sans réservation), et une réservation peut donner zéro, un ou plusieurs bons.
18. **RG18** : Un bon de travail sur un automoteur renseigne obligatoirement les compteurs de départ et de retour, le compteur de retour étant supérieur ou égal au compteur de départ.
19. **RG19** : Un bon de travail a au plus un chauffeur salarié, qui n'est possible que si la catégorie du matériel autorise la prestation avec chauffeur, et dont les heures sont facturées au taux horaire du salarié figé à la date du bon.

## Salariés et atelier

20. **RG20** : Chaque salarié est identifié par un matricule unique, occupe un poste (chauffeur-mécanicien ou mécanicien d'atelier) et a un taux horaire de facturation.
21. **RG21** : Une intervention d'atelier (entretien préventif, réparation de panne ou réparation après casse) porte sur un seul matériel et est réalisée par un seul salarié.
22. **RG22** : Une réparation après casse est obligatoirement rattachée au bon de travail pendant lequel la casse a eu lieu et peut porter une franchise à la charge de l'exploitation de ce bon.
23. **RG23** : Une intervention peut consommer plusieurs pièces détachées (chacune identifiée par une référence fournisseur unique), avec pour chacune la quantité utilisée et le prix unitaire figé au jour de l'intervention.

## Facturation

24. **RG24** : Une facture a un numéro unique au format `AAAA-NNNN` et concerne une seule exploitation pour un mois donné, avec au plus une facture par exploitation et par mois.
25. **RG25** : L'échéance d'une facture est fixée à trente jours après sa date d'émission, et une facture émise non payée passe au statut « en retard » une fois l'échéance dépassée.
26. **RG26** : Un bon de travail n'est facturé qu'une seule fois, sur la facture de l'exploitation de son utilisateur et du mois de sa date d'utilisation.
27. **RG27** : Une franchise de casse n'est facturée qu'une seule fois, sur une facture de l'exploitation du bon à l'origine de la casse.
28. **RG28** : Le total hors taxes d'une facture est la somme des montants de ses bons (quantité × tarif de la catégorie pour l'année du bon, plus heures du chauffeur × taux figé) et de ses franchises, et le total TTC y ajoute une TVA de 20 % arrondie au centime.
