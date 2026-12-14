package fr.agripartage.api.features.atelier.dto;

import fr.agripartage.api.features.atelier.model.UtilisationPiece;

import java.math.BigDecimal;

/**
 * Représentation API d'une consommation de pièce sur une intervention.
 *
 * @param id                   identifiant de la ligne
 * @param pieceId              identifiant de la pièce
 * @param referenceFournisseur référence catalogue fournisseur
 * @param libelle              désignation de la pièce
 * @param quantiteUtilisee     quantité consommée
 * @param prixUnitaireApplique prix unitaire figé au jour de l'intervention
 * @param cout                 coût total de la ligne
 */
public record ConsommationPieceResponse(
        Long id,
        Long pieceId,
        String referenceFournisseur,
        String libelle,
        int quantiteUtilisee,
        BigDecimal prixUnitaireApplique,
        BigDecimal cout
) {

    /**
     * Construit le DTO à partir d'une entité {@link UtilisationPiece}.
     *
     * @param u consommation de pièce
     * @return DTO correspondant
     */
    public static ConsommationPieceResponse from(UtilisationPiece u) {
        return new ConsommationPieceResponse(
                u.getId(),
                u.getPiece().getId(),
                u.getPiece().getReferenceFournisseur(),
                u.getPiece().getLibelle(),
                u.getQuantiteUtilisee(),
                u.getPrixUnitaireApplique(),
                u.cout()
        );
    }
}
