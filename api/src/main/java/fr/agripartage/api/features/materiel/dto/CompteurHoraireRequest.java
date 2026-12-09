package fr.agripartage.api.features.materiel.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Requête de mise à jour du compteur horaire d'un automoteur.
 *
 * @param compteurHoraire nouveau relevé du compteur horaire (>= 0)
 */
public record CompteurHoraireRequest(
        @NotNull @DecimalMin("0.0") BigDecimal compteurHoraire
) {
}
