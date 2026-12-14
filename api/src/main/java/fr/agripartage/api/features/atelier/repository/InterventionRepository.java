package fr.agripartage.api.features.atelier.repository;

import fr.agripartage.api.features.atelier.model.Intervention;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Accès aux données des fiches d'intervention d'atelier.
 */
public interface InterventionRepository extends JpaRepository<Intervention, Long> {

    /**
     * Vérifie si un numéro d'intervention existe déjà.
     *
     * @param numero numéro de la fiche d'atelier
     * @return vrai si ce numéro est déjà utilisé
     */
    boolean existsByNumero(String numero);

    /**
     * Vérifie si une autre intervention utilise déjà ce numéro.
     *
     * @param numero numéro de la fiche
     * @param id     identifiant de l'intervention exclue
     * @return vrai si une autre fiche porte ce numéro
     */
    boolean existsByNumeroAndIdNot(String numero, Long id);

    /**
     * Liste les interventions réalisées sur un matériel donné.
     *
     * @param materielId identifiant du matériel
     * @return interventions triées par date décroissante
     */
    List<Intervention> findByMaterielIdOrderByDateInterventionDesc(Long materielId);

    /**
     * Vérifie si un salarié est référencé comme mécanicien d'une intervention.
     *
     * @param mecanicienId identifiant du salarié
     * @return vrai si au moins une intervention est associée à ce salarié
     */
    boolean existsByMecanicienId(Long mecanicienId);

    /**
     * Vérifie si une pièce est déjà référencée dans des consommations d'interventions.
     *
     * @param pieceId identifiant de la pièce
     * @return vrai si la pièce a été consommée dans au moins une intervention
     */
    boolean existsByConsommationsPieceId(Long pieceId);
}
