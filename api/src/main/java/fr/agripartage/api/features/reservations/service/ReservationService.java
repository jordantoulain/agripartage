package fr.agripartage.api.features.reservations.service;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.repository.AgriculteurRepository;
import fr.agripartage.api.features.bons.repository.BonDeTravailRepository;
import fr.agripartage.api.features.materiel.model.Materiel;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.features.reservations.dto.ReservationRequest;
import fr.agripartage.api.features.reservations.dto.ReservationResponse;
import fr.agripartage.api.features.reservations.model.Reservation;
import fr.agripartage.api.features.reservations.repository.ReservationRepository;
import fr.agripartage.api.model.enums.EtatMateriel;
import fr.agripartage.api.model.enums.StatutReservation;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service applicatif gérant le planning, la création, la confirmation et l'annulation des réservations (RG11-RG14).
 */
@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final MaterielRepository materielRepository;
    private final AgriculteurRepository agriculteurRepository;
    private final BonDeTravailRepository bonDeTravailRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            MaterielRepository materielRepository,
            AgriculteurRepository agriculteurRepository,
            BonDeTravailRepository bonDeTravailRepository
    ) {
        this.reservationRepository = reservationRepository;
        this.materielRepository = materielRepository;
        this.agriculteurRepository = agriculteurRepository;
        this.bonDeTravailRepository = bonDeTravailRepository;
    }

    /**
     * Enregistre une nouvelle demande de réservation au statut {@code DEMANDEE} (RG11, RG12).
     *
     * @param req caractéristiques de la réservation
     * @return réservation créée
     */
    public ReservationResponse creer(ReservationRequest req) {
        String numero = req.numero().trim();
        if (reservationRepository.existsByNumero(numero)) {
            throw new IllegalArgumentException("Numéro de réservation déjà utilisé : " + numero);
        }
        Materiel materiel = chargerMateriel(req.materielId());
        Agriculteur demandeur = chargerDemandeur(req.demandeurId());

        Reservation reservation = new Reservation(
                numero, req.dateDebut(), req.dateFin(), LocalDateTime.now(), materiel, demandeur
        );
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    /**
     * Met à jour une demande de réservation encore au statut {@code DEMANDEE}.
     *
     * @param id  identifiant de la réservation
     * @param req nouvelles informations
     * @return réservation mise à jour
     */
    public ReservationResponse modifier(Long id, ReservationRequest req) {
        Reservation reservation = chargerReservation(id);
        String numero = req.numero().trim();
        if (reservationRepository.existsByNumeroAndIdNot(numero, id)) {
            throw new IllegalArgumentException("Numéro de réservation déjà utilisé : " + numero);
        }
        Materiel materiel = chargerMateriel(req.materielId());
        Agriculteur demandeur = chargerDemandeur(req.demandeurId());

        reservation.mettreAJour(numero, req.dateDebut(), req.dateFin(), materiel, demandeur);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    /**
     * Confirme une réservation après vérification de la disponibilité du matériel et de l'absence de chevauchement (RG12, RG13).
     *
     * @param id identifiant de la réservation
     * @return réservation confirmée
     */
    public ReservationResponse confirmer(Long id) {
        Reservation reservation = chargerReservation(id);
        List<Reservation> confirmees = reservationRepository.findByMaterielIdAndStatut(
                reservation.getMateriel().getId(), StatutReservation.CONFIRMEE
        );
        reservation.confirmer(confirmees);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    /**
     * Annule une réservation si elle n'est pas déjà annulée ni liée à un bon de travail (RG14).
     *
     * @param id identifiant de la réservation
     * @return réservation annulée
     */
    public ReservationResponse annuler(Long id) {
        Reservation reservation = chargerReservation(id);
        boolean possedeBons = bonDeTravailRepository.existsByReservationId(id);
        reservation.annuler(possedeBons);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    /**
     * Supprime une réservation (réservé à l'administration).
     *
     * @param id identifiant de la réservation
     */
    public void supprimer(Long id) {
        Reservation reservation = chargerReservation(id);
        if (reservation.getStatut() == StatutReservation.CONFIRMEE) {
            throw new IllegalStateException("Une réservation confirmée doit d'abord être annulée avant suppression.");
        }
        reservationRepository.delete(reservation);
    }

    /**
     * Consulte le planning des réservations avec filtres optionnels par matériel et statut.
     *
     * @param materielId filtre optionnel sur l'identifiant du matériel
     * @param statut     filtre optionnel sur le statut
     * @return liste des réservations ordonnées chronologiquement
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> lister(Long materielId, StatutReservation statut) {
        List<Reservation> reservations;
        if (materielId != null && statut != null) {
            reservations = reservationRepository.findByMaterielIdAndStatut(materielId, statut);
        } else if (materielId != null) {
            reservations = reservationRepository.findByMaterielIdOrderByDateDebutAsc(materielId);
        } else if (statut != null) {
            reservations = reservationRepository.findByStatutOrderByDateDebutAsc(statut);
        } else {
            reservations = reservationRepository.findAll(Sort.by(Sort.Direction.ASC, "dateDebut"));
        }
        return reservations.stream()
                .map(ReservationResponse::from)
                .toList();
    }

    /**
     * Consulte une réservation par son identifiant.
     *
     * @param id identifiant de la réservation
     * @return réservation trouvée
     */
    @Transactional(readOnly = true)
    public ReservationResponse trouver(Long id) {
        return ReservationResponse.from(chargerReservation(id));
    }

    /**
     * Signale les réservations confirmées à venir dont le matériel est passé {@code EN_PANNE} (anomalie #4).
     *
     * @param materielId filtre optionnel sur un matériel donné
     * @return réservations confirmées à venir impactées par une panne
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> listerAlertesPanne(Long materielId) {
        LocalDateTime maintenant = LocalDateTime.now();
        List<Reservation> impactees;
        if (materielId != null) {
            Materiel materiel = chargerMateriel(materielId);
            if (materiel.getEtat() != EtatMateriel.EN_PANNE) {
                return List.of();
            }
            impactees = reservationRepository.findByMaterielIdAndStatutAndDateFinAfter(
                    materielId, StatutReservation.CONFIRMEE, maintenant
            );
        } else {
            impactees = reservationRepository.findByMaterielEtatAndStatutAndDateFinAfterOrderByDateDebutAsc(
                    EtatMateriel.EN_PANNE, StatutReservation.CONFIRMEE, maintenant
            );
        }
        return impactees.stream()
                .map(ReservationResponse::from)
                .toList();
    }

    /**
     * Liste les réservations confirmées passées sans aucun bon de travail associé (anomalie #7).
     *
     * @return réservations confirmées passées sans bon de travail
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> listerReservationsPasseesAVerifier() {
        return reservationRepository
                .findByStatutAndDateFinBeforeOrderByDateDebutAsc(StatutReservation.CONFIRMEE, LocalDateTime.now())
                .stream()
                .filter(r -> !bonDeTravailRepository.existsByReservationId(r.getId()))
                .map(ReservationResponse::from)
                .toList();
    }

    private Reservation chargerReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Réservation introuvable : " + id));
    }

    private Materiel chargerMateriel(Long id) {
        return materielRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Matériel introuvable : " + id));
    }

    private Agriculteur chargerDemandeur(Long id) {
        return agriculteurRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agriculteur introuvable : " + id));
    }
}
