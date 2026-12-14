package fr.agripartage.api.features.atelier.dto;

import fr.agripartage.api.features.atelier.model.Piece;

import java.math.BigDecimal;

/**
 * Représentation API d'une pièce détachée du stock atelier.
 *
 * @param id                   identifiant technique
 * @param referenceFournisseur référence unique fournisseur
 * @param libelle              désignation de la pièce
 * @param prixUnitaire         prix catalogue courant HT
 * @param quantiteStock        quantité disponible en stock
 */
public record PieceResponse(
        Long id,
        String referenceFournisseur,
        String libelle,
        BigDecimal prixUnitaire,
        int quantiteStock
) {

    /**
     * Construit le DTO à partir d'une entité {@link Piece}.
     *
     * @param p entité pièce
     * @return DTO correspondant
     */
    public static PieceResponse from(Piece p) {
        return new PieceResponse(
                p.getId(),
                p.getReferenceFournisseur(),
                p.getLibelle(),
                p.getPrixUnitaire(),
                p.getQuantiteStock()
        );
    }
}
