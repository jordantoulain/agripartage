package fr.agripartage.api.features.atelier.dto;

import fr.agripartage.api.model.enums.TypeIntervention;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Requête de création ou de mise à jour d'une fiche d'intervention d'atelier (RG21-RG22).
 *
 * @param numero           numéro unique de la fiche d'atelier
 * @param dateIntervention date de l'intervention
 * @param type             nature de l'intervention
 * @param dureeHeures      durée passée en heures (> 0)
 * @param description      compte rendu des opérations
 * @param materielId       identifiant du matériel concerné
 * @param mecanicienId     identifiant du salarié mécanicien
 * @param bonOrigineId     identifiant du bon de travail d'origine (obligatoire si {@code REPARATION_CASSE})
 * @param montantFranchise montant de la franchise imputable (uniquement si {@code REPARATION_CASSE})
 */
public record InterventionRequest(
        @NotBlank @Size(max = 20) String numero,
        @NotNull LocalDate dateIntervention,
        @NotNull TypeIntervention type,
        @NotNull @DecimalMin("0.01") BigDecimal dureeHeures,
        @NotBlank @Size(max = 1000) String description,
        @NotNull Long materielId,
        @NotNull Long mecanicienId,
        Long bonOrigineId,
        @DecimalMin("0.00") BigDecimal montantFranchise
) {
}
