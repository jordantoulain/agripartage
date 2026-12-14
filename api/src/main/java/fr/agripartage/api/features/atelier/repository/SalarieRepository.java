package fr.agripartage.api.features.atelier.repository;

import fr.agripartage.api.features.atelier.model.Salarie;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux données des salariés de la CUMA.
 */
public interface SalarieRepository extends JpaRepository<Salarie, Long> {

    /**
     * Vérifie si un matricule salarié est déjà utilisé.
     *
     * @param matricule matricule recherché
     * @return vrai si un salarié porte déjà ce matricule
     */
    boolean existsByMatricule(String matricule);

    /**
     * Vérifie si un autre salarié utilise déjà ce matricule.
     *
     * @param matricule matricule recherché
     * @param id        identifiant du salarié exclu
     * @return vrai si un autre salarié porte déjà ce matricule
     */
    boolean existsByMatriculeAndIdNot(String matricule, Long id);
}
