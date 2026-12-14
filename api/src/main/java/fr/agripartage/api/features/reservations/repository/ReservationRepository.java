package fr.agripartage.api.features.reservations.repository;

import fr.agripartage.api.features.reservations.model.Reservation;
import fr.agripartage.api.model.enums.EtatMateriel;
import fr.agripartage.api.model.enums.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Accès aux données des réservations de matériel.
 */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * Vérifie si un numéro de réservation est déjà attribué.
     *
     * @param numero numéro de réservation
     * @return vrai si ce numéro existe déjà
     */
    boolean existsByNumero(String numero);

    /**
     * Vérifie si une autre réservation utilise déjà ce numéro.
     *
     * @param numero numéro recherché
     * @param id     identifiant de la réservation exclue
     * @return vrai si une autre réservation porte ce numéro
     */
    boolean existsByNumeroAndIdNot(String numero, Long id);

    /**
     * Liste les réservations d'un matériel selon leur statut.
     *
     * @param materielId identifiant du matériel
     * @param statut     statut recherché
     * @return liste des réservations correspondantes
     */
    List<Reservation> findByMaterielIdAndStatut(Long materielId, StatutReservation statut);

    /**
     * Liste les réservations d'un matériel ordonnées chronologiquement.
     *
     * @param materielId identifiant du matériel
     * @return planning des réservations de ce matériel
     */
    List<Reservation> findByMaterielIdOrderByDateDebutAsc(Long materielId);

    /**
     * Liste les réservations selon un statut donné, ordonnées par date de début.
     *
     * @param statut statut recherché
     * @return réservations correspondantes
     */
    List<Reservation> findByStatutOrderByDateDebutAsc(StatutReservation statut);

    /**
     * Liste les réservations d'un matériel ayant un statut donné et se terminant après une date donnée.
     *
     * @param materielId identifiant du matériel
     * @param statut     statut recherché
     * @param date       date de référence
     * @return réservations à venir ou en cours
     */
    List<Reservation> findByMaterielIdAndStatutAndDateFinAfter(
            Long materielId, StatutReservation statut, LocalDateTime date
    );

    /**
     * Détecte les réservations confirmées à venir sur des matériels dans un état donné (ex. {@code EN_PANNE}).
     *
     * @param etatMateriel état du matériel
     * @param statut       statut de réservation
     * @param date         date de référence
     * @return réservations confirmées impactées
     */
    List<Reservation> findByMaterielEtatAndStatutAndDateFinAfterOrderByDateDebutAsc(
            EtatMateriel etatMateriel, StatutReservation statut, LocalDateTime date
    );

    /**
     * Liste les réservations confirmées dont la période de fin est déjà dépassée (anomalie #7).
     *
     * @param statut statut recherché
     * @param date   date de référence
     * @return réservations confirmées passées
     */
    List<Reservation> findByStatutAndDateFinBeforeOrderByDateDebutAsc(
            StatutReservation statut, LocalDateTime date
    );
}
