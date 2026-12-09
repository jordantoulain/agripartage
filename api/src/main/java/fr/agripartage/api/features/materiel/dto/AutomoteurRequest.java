package fr.agripartage.api.features.materiel.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Requête de création ou de mise à jour d'un matériel automoteur.
 *
 * @param numeroInventaire code d'inventaire unique CUMA
 * @param designation      libellé descriptif
 * @param marque           marque du constructeur
 * @param modele           modèle du constructeur
 * @param dateAchat        date d'acquisition
 * @param prixAchat        montant d'acquisition (>= 0)
 * @param categorieId      identifiant de la catégorie
 * @param responsableId    identifiant de l'agriculteur responsable
 * @param puissanceCh      puissance moteur en chevaux (> 0)
 * @param compteurHoraire  relevé du compteur horaire (>= 0)
 * @param immatriculation  plaque d'immatriculation routière (facultative, unique si renseignée)
 */
public record AutomoteurRequest(
        @NotBlank @Size(max = 20) String numeroInventaire,
        @NotBlank @Size(max = 150) String designation,
        @NotBlank @Size(max = 80) String marque,
        @NotBlank @Size(max = 80) String modele,
        @NotNull LocalDate dateAchat,
        @NotNull @DecimalMin("0.00") BigDecimal prixAchat,
        @NotNull Long categorieId,
        @NotNull Long responsableId,
        @Min(1) int puissanceCh,
        @NotNull @DecimalMin("0.0") BigDecimal compteurHoraire,
        @Size(max = 15) String immatriculation
) {
}
