package fr.agripartage.api.features.materiel.dto;

import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Materiel;
import fr.agripartage.api.features.materiel.model.OutilAttele;
import fr.agripartage.api.model.enums.EtatMateriel;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Représentation unifiée d'un matériel du parc (automoteur ou outil attelé).
 *
 * @param id                   identifiant technique
 * @param type                 discriminant {@code AUTOMOTEUR} ou {@code OUTIL_ATTELE}
 * @param numeroInventaire     numéro d'inventaire unique
 * @param designation          désignation du matériel
 * @param marque               marque du constructeur
 * @param modele               modèle du constructeur
 * @param dateAchat            date d'acquisition
 * @param prixAchat            prix d'acquisition
 * @param etat                 état opérationnel courant
 * @param categorieId          identifiant de la catégorie
 * @param categorie            libellé de la catégorie
 * @param responsableId        identifiant de l'agriculteur responsable
 * @param puissanceCh          puissance en chevaux (automoteur uniquement)
 * @param compteurHoraire      compteur horaire (automoteur uniquement)
 * @param immatriculation      plaque d'immatriculation (automoteur uniquement)
 * @param largeurTravail       largeur de travail en mètres (outil attelé uniquement)
 * @param puissanceMinTracteur puissance minimale requise du tracteur (outil attelé uniquement)
 */
public record MaterielResponse(
        Long id,
        String type,
        String numeroInventaire,
        String designation,
        String marque,
        String modele,
        LocalDate dateAchat,
        BigDecimal prixAchat,
        EtatMateriel etat,
        Long categorieId,
        String categorie,
        Long responsableId,
        Integer puissanceCh,
        BigDecimal compteurHoraire,
        String immatriculation,
        BigDecimal largeurTravail,
        Integer puissanceMinTracteur
) {

    /**
     * Convertit une entité {@link Materiel} ({@link Automoteur} ou {@link OutilAttele}) en DTO.
     *
     * @param m entité matériel
     * @return DTO correspondant
     */
    public static MaterielResponse from(Materiel m) {
        if (m instanceof Automoteur a) {
            return new MaterielResponse(
                    a.getId(),
                    "AUTOMOTEUR",
                    a.getNumeroInventaire(),
                    a.getDesignation(),
                    a.getMarque(),
                    a.getModele(),
                    a.getDateAchat(),
                    a.getPrixAchat(),
                    a.getEtat(),
                    a.getCategorie().getId(),
                    a.getCategorie().getLibelle(),
                    a.getResponsable().getId(),
                    a.getPuissanceCh(),
                    a.getCompteurHoraire(),
                    a.getImmatriculation(),
                    null,
                    null
            );
        }
        OutilAttele o = (OutilAttele) m;
        return new MaterielResponse(
                o.getId(),
                "OUTIL_ATTELE",
                o.getNumeroInventaire(),
                o.getDesignation(),
                o.getMarque(),
                o.getModele(),
                o.getDateAchat(),
                o.getPrixAchat(),
                o.getEtat(),
                o.getCategorie().getId(),
                o.getCategorie().getLibelle(),
                o.getResponsable().getId(),
                null,
                null,
                null,
                o.getLargeurTravail(),
                o.getPuissanceMinTracteur()
        );
    }
}
