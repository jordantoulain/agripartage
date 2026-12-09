package fr.agripartage.api.features.materiel.repository;

import fr.agripartage.api.features.materiel.model.Tarif;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Accès aux données des tarifs annuels par catégorie.
 */
public interface TarifRepository extends JpaRepository<Tarif, Long> {

    /**
     * Recherche le tarif d'une catégorie pour une année civile donnée.
     *
     * @param categorieId identifiant de la catégorie
     * @param annee       année civile
     * @return tarif correspondant s'il existe
     */
    Optional<Tarif> findByCategorieIdAndAnnee(Long categorieId, int annee);
}
