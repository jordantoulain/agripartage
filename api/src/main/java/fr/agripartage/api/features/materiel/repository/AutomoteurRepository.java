package fr.agripartage.api.features.materiel.repository;

import fr.agripartage.api.features.materiel.model.Automoteur;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux données spécifique aux matériels automoteurs.
 */
public interface AutomoteurRepository extends JpaRepository<Automoteur, Long> {

    /**
     * Vérifie si une plaque d'immatriculation est déjà enregistrée.
     *
     * @param immatriculation numéro d'immatriculation
     * @return vrai si un automoteur porte déjà cette immatriculation
     */
    boolean existsByImmatriculation(String immatriculation);

    /**
     * Vérifie si une plaque d'immatriculation est déjà utilisée par un autre automoteur.
     *
     * @param immatriculation numéro d'immatriculation
     * @param id              identifiant de l'automoteur exclu
     * @return vrai si un autre automoteur possède cette immatriculation
     */
    boolean existsByImmatriculationAndIdNot(String immatriculation, Long id);
}
