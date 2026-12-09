package fr.agripartage.api.features.materiel.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Requête d'ajout d'un tarif annuel voté pour une catégorie.
 *
 * @param annee   année civile d'application (2000–2100)
 * @param tarifHT prix unitaire hors taxes strictement positif
 */
public record TarifRequest(
        @Min(2000) @Max(2100) int annee,
        @NotNull @DecimalMin("0.01") BigDecimal tarifHT
) {
}
