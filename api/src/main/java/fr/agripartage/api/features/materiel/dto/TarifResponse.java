package fr.agripartage.api.features.materiel.dto;

import java.math.BigDecimal;

/**
 * Représentation d'un tarif annuel applicable à une catégorie.
 *
 * @param categorieId identifiant de la catégorie
 * @param libelle     libellé de la catégorie
 * @param annee       année civile d'application
 * @param tarifHT     tarif unitaire hors taxes
 */
public record TarifResponse(
        Long categorieId,
        String libelle,
        int annee,
        BigDecimal tarifHT
) {
}
