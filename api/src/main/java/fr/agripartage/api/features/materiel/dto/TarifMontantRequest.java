package fr.agripartage.api.features.materiel.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Requête de mise à jour du montant HT d'un tarif annuel.
 *
 * @param tarifHT prix unitaire hors taxes strictement positif
 */
public record TarifMontantRequest(
        @NotNull @DecimalMin("0.01") BigDecimal tarifHT
) {
}
