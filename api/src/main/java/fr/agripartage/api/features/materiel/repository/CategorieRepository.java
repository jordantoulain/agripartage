package fr.agripartage.api.features.materiel.repository;

import fr.agripartage.api.features.materiel.model.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux données des catégories de matériel.
 */
public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    /**
     * Vérifie si une catégorie existe déjà avec ce libellé.
     *
     * @param libelle libellé recherché
     * @return vrai si une catégorie porte déjà ce libellé
     */
    boolean existsByLibelle(String libelle);

    /**
     * Vérifie si une autre catégorie porte déjà ce libellé.
     *
     * @param libelle libellé recherché
     * @param id      identifiant de la catégorie exclue
     * @return vrai si une autre catégorie utilise ce libellé
     */
    boolean existsByLibelleAndIdNot(String libelle, Long id);
}
