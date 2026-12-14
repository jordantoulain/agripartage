package fr.agripartage.api.features.bons.repository;

import fr.agripartage.api.features.bons.model.BonDeTravail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Accès aux données des bons de travail.
 */
public interface BonDeTravailRepository extends JpaRepository<BonDeTravail, Long> {

    /**
     * Vérifie si un numéro de bon est déjà attribué.
     *
     * @param numero numéro du bon
     * @return vrai si un bon porte déjà ce numéro
     */
    boolean existsByNumero(String numero);

    /**
     * Vérifie si un autre bon utilise déjà ce numéro.
     *
     * @param numero numéro recherché
     * @param id     identifiant du bon exclu
     * @return vrai si un autre bon porte ce numéro
     */
    boolean existsByNumeroAndIdNot(String numero, Long id);

    /**
     * Indique si au moins un bon de travail découle d'une réservation donnée (RG14).
     *
     * @param reservationId identifiant de la réservation
     * @return vrai si au moins un bon est rattaché à cette réservation
     */
    boolean existsByReservationId(Long reservationId);

    /**
     * Liste les bons imputés à une exploitation (via son utilisateur).
     *
     * @param exploitationId identifiant de l'exploitation
     * @return bons de l'exploitation triés par date décroissante
     */
    List<BonDeTravail> findByUtilisateurExploitationIdOrderByDateUtilisationDesc(Long exploitationId);

    /**
     * Liste les bons d'une période donnée (par exemple un mois civil).
     *
     * @param debut date de début incluse
     * @param fin   date de fin incluse
     * @return bons de la période triés par date décroissante
     */
    List<BonDeTravail> findByDateUtilisationBetweenOrderByDateUtilisationDesc(LocalDate debut, LocalDate fin);

    /**
     * Liste les bons d'une exploitation pour une période donnée (mois/année).
     *
     * @param exploitationId identifiant de l'exploitation
     * @param debut          date de début incluse
     * @param fin            date de fin incluse
     * @return bons correspondants triés par date décroissante
     */
    List<BonDeTravail> findByUtilisateurExploitationIdAndDateUtilisationBetweenOrderByDateUtilisationDesc(
            Long exploitationId, LocalDate debut, LocalDate fin
    );

    /**
     * Liste les bons réalisés sur un matériel donné.
     *
     * @param materielId identifiant du matériel
     * @return bons du matériel triés par date décroissante
     */
    List<BonDeTravail> findByMaterielIdOrderByDateUtilisationDesc(Long materielId);

    /**
     * Vérifie si un salarié est référencé comme chauffeur d'au moins un bon de travail.
     *
     * @param chauffeurId identifiant du salarié
     * @return vrai si au moins un bon référence ce chauffeur
     */
    boolean existsByChauffeurId(Long chauffeurId);
}
