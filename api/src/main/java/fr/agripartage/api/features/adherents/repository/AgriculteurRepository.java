package fr.agripartage.api.features.adherents.repository;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository Spring Data JPA pour les agriculteurs.
 */
public interface AgriculteurRepository extends JpaRepository<Agriculteur, Long> {

    /**
     * Vérifie si un agriculteur utilise déjà cette adresse email.
     *
     * @param email adresse email recherchée
     * @return vrai si un agriculteur possède déjà cet email
     */
    boolean existsByEmail(String email);

    /**
     * Vérifie si un autre agriculteur utilise déjà cette adresse email.
     *
     * @param email adresse email recherchée
     * @param id    identifiant de l'agriculteur exclu
     * @return vrai si un autre agriculteur possède déjà cet email
     */
    boolean existsByEmailAndIdNot(String email, Long id);

    /**
     * Liste les membres rattachés à une exploitation donnée.
     *
     * @param exploitationId identifiant de l'exploitation
     * @return liste des agriculteurs membres
     */
    List<Agriculteur> findByExploitationId(Long exploitationId);
}
