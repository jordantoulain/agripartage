package fr.agripartage.api.features.adherents.repository;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository Spring Data JPA pour les agriculteurs.
 */
public interface AgriculteurRepository extends JpaRepository<Agriculteur, Long> {
    boolean existsByEmail(String email);
    List<Agriculteur> findByExploitationId(Long exploitationId);
}
