package fr.agripartage.api.features.atelier.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Requête d'ajout d'une consommation de pièce sur une fiche d'intervention (RG23).
 *
 * @param pieceId  identifiant de la pièce détachée
 * @param quantite quantité consommée (> 0)
 */
public record ConsommationPieceRequest(
        @NotNull Long pieceId,
        @Min(1) int quantite
) {
}
