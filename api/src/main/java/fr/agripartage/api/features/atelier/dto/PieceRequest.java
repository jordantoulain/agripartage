package fr.agripartage.api.features.atelier.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Requête de création ou de mise à jour d'une pièce détachée en stock (RG23).
 *
 * @param referenceFournisseur référence catalogue unique du fournisseur
 * @param libelle              désignation de la pièce
 * @param prixUnitaire         prix unitaire HT (>= 0)
 * @param quantiteStock        quantité disponible en stock (>= 0)
 */
public record PieceRequest(
        @NotBlank @Size(max = 50) String referenceFournisseur,
        @NotBlank @Size(max = 150) String libelle,
        @NotNull @DecimalMin("0.00") BigDecimal prixUnitaire,
        @Min(0) int quantiteStock
) {
}
