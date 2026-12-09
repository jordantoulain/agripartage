package fr.agripartage.api.features.materiel.dto;

import fr.agripartage.api.model.enums.UniteFacturation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Requête de création ou de mise à jour d'une catégorie de matériel.
 *
 * @param libelle               nom unique de la catégorie
 * @param uniteFacturation      unité de facturation associée
 * @param avecChauffeurPossible indique si la catégorie accepte un chauffeur salarié
 */
public record CategorieRequest(
        @NotBlank @Size(max = 100) String libelle,
        @NotNull UniteFacturation uniteFacturation,
        boolean avecChauffeurPossible
) {
}
