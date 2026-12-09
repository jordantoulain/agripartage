package fr.agripartage.api.features.materiel.dto;

import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.model.enums.UniteFacturation;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * Représentation d'une catégorie de matériel et de son historique de tarifs.
 *
 * @param id                    identifiant technique
 * @param libelle               libellé unique
 * @param uniteFacturation      unité de facturation
 * @param avecChauffeurPossible possibilité d'affecter un chauffeur
 * @param tarifs                tarifs annuels triés par année croissante
 */
public record CategorieResponse(
        Long id,
        String libelle,
        UniteFacturation uniteFacturation,
        boolean avecChauffeurPossible,
        List<TarifItem> tarifs
) {

    /**
     * Élément tarifaire annuel embarqué dans la réponse catégorie.
     *
     * @param annee   année civile
     * @param tarifHT tarif HT appliqué
     */
    public record TarifItem(int annee, BigDecimal tarifHT) {
    }

    /**
     * Construit le DTO à partir d'une entité {@link Categorie}.
     *
     * @param c entité catégorie
     * @return DTO correspondant
     */
    public static CategorieResponse from(Categorie c) {
        return new CategorieResponse(
                c.getId(),
                c.getLibelle(),
                c.getUniteFacturation(),
                c.isAvecChauffeurPossible(),
                c.getTarifs().stream()
                        .sorted(Comparator.comparingInt(t -> t.getAnnee()))
                        .map(t -> new TarifItem(t.getAnnee(), t.getTarifHT()))
                        .toList()
        );
    }
}
