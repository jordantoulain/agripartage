package fr.agripartage.api.features.materiel.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Requête de création ou de mise à jour d'un outil attelé.
 *
 * @param numeroInventaire     code d'inventaire unique CUMA
 * @param designation          libellé descriptif
 * @param marque               marque du constructeur
 * @param modele               modèle du constructeur
 * @param dateAchat            date d'acquisition
 * @param prixAchat            montant d'acquisition (>= 0)
 * @param categorieId          identifiant de la catégorie
 * @param responsableId        identifiant de l'agriculteur responsable
 * @param largeurTravail       largeur de travail en mètres (> 0)
 * @param puissanceMinTracteur puissance minimale requise du tracteur en chevaux (> 0)
 */
public record OutilAtteleRequest(
        @NotBlank @Size(max = 20) String numeroInventaire,
        @NotBlank @Size(max = 150) String designation,
        @NotBlank @Size(max = 80) String marque,
        @NotBlank @Size(max = 80) String modele,
        @NotNull LocalDate dateAchat,
        @NotNull @DecimalMin("0.00") BigDecimal prixAchat,
        @NotNull Long categorieId,
        @NotNull Long responsableId,
        @NotNull @DecimalMin("0.01") BigDecimal largeurTravail,
        @Min(1) int puissanceMinTracteur
) {
}
