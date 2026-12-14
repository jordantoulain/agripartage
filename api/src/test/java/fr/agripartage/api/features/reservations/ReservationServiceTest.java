package fr.agripartage.api.features.reservations;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.AgriculteurRepository;
import fr.agripartage.api.features.bons.repository.BonDeTravailRepository;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.features.reservations.dto.ReservationRequest;
import fr.agripartage.api.features.reservations.dto.ReservationResponse;
import fr.agripartage.api.features.reservations.model.Reservation;
import fr.agripartage.api.features.reservations.repository.ReservationRepository;
import fr.agripartage.api.features.reservations.service.ReservationService;
import fr.agripartage.api.model.enums.EtatMateriel;
import fr.agripartage.api.model.enums.FormeJuridique;
import fr.agripartage.api.model.enums.StatutReservation;
import fr.agripartage.api.model.enums.UniteFacturation;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private MaterielRepository materielRepository;

    @Mock
    private AgriculteurRepository agriculteurRepository;

    @Mock
    private BonDeTravailRepository bonDeTravailRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Automoteur materiel;
    private Agriculteur demandeur;

    @BeforeEach
    void setUp() {
        Exploitation exp = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        demandeur = new Agriculteur("Peyrat", "Jean", "0600000001", "jean@cuma.fr", exp);
        Categorie cat = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        materiel = new Automoteur("MOI-01", "Moissonneuse CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 6, 1), new BigDecimal("180000"), cat, demandeur,
                258, new BigDecimal("2314.5"), "AA-123-BB");
    }

    @Test
    void creerModifierConfirmerEtAnnulerReservation() {
        LocalDateTime debut = LocalDateTime.now().plusDays(2);
        LocalDateTime fin = debut.plusHours(8);
        ReservationRequest req = new ReservationRequest("R-0387", debut, fin, 1L, 2L);

        when(reservationRepository.existsByNumero("R-0387")).thenReturn(false);
        when(materielRepository.findById(1L)).thenReturn(Optional.of(materiel));
        when(agriculteurRepository.findById(2L)).thenReturn(Optional.of(demandeur));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        ReservationResponse created = reservationService.creer(req);
        assertEquals("R-0387", created.numero());
        assertEquals(StatutReservation.DEMANDEE, created.statut());
        assertEquals("GAEC des Trois Chênes", created.exploitationRaisonSociale());

        when(reservationRepository.existsByNumero("R-0387")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> reservationService.creer(req));

        Reservation entity = new Reservation("R-0387", debut, fin, LocalDateTime.now(), materiel, demandeur);
        when(reservationRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(reservationRepository.existsByNumeroAndIdNot("R-0387", 10L)).thenReturn(false);

        ReservationResponse modified = reservationService.modifier(10L, new ReservationRequest(
                "R-0387", debut.plusHours(1), fin.plusHours(1), 1L, 2L));
        assertEquals(debut.plusHours(1), modified.dateDebut());

        when(reservationRepository.findByMaterielIdAndStatut(null, StatutReservation.CONFIRMEE)).thenReturn(List.of());
        ReservationResponse confirmed = reservationService.confirmer(10L);
        assertEquals(StatutReservation.CONFIRMEE, confirmed.statut());

        assertThrows(IllegalStateException.class, () -> reservationService.supprimer(10L));

        when(bonDeTravailRepository.existsByReservationId(10L)).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> reservationService.annuler(10L));

        when(bonDeTravailRepository.existsByReservationId(10L)).thenReturn(false);
        ReservationResponse cancelled = reservationService.annuler(10L);
        assertEquals(StatutReservation.ANNULEE, cancelled.statut());

        reservationService.supprimer(10L);
        verify(reservationRepository).delete(entity);
    }

    @Test
    void listerAlertesPanneEtPasseesEtFiltres() {
        LocalDateTime futurDebut = LocalDateTime.now().plusDays(1);
        LocalDateTime futurFin = futurDebut.plusHours(5);
        Reservation impactee = new Reservation("R-0500", futurDebut, futurFin, LocalDateTime.now(), materiel, demandeur);
        impactee.confirmer(List.of());

        materiel.changerEtat(EtatMateriel.EN_PANNE);
        when(materielRepository.findById(1L)).thenReturn(Optional.of(materiel));
        when(reservationRepository.findByMaterielIdAndStatutAndDateFinAfter(
                any(), any(), any(LocalDateTime.class))).thenReturn(List.of(impactee));
        assertEquals(1, reservationService.listerAlertesPanne(1L).size());

        when(reservationRepository.findByMaterielEtatAndStatutAndDateFinAfterOrderByDateDebutAsc(
                any(), any(), any(LocalDateTime.class))).thenReturn(List.of(impactee));
        assertEquals(1, reservationService.listerAlertesPanne(null).size());

        when(reservationRepository.findByStatutAndDateFinBeforeOrderByDateDebutAsc(
                any(), any(LocalDateTime.class))).thenReturn(List.of(impactee));
        assertEquals(1, reservationService.listerReservationsPasseesAVerifier().size());

        when(reservationRepository.findAll(Sort.by(Sort.Direction.ASC, "dateDebut"))).thenReturn(List.of(impactee));
        assertEquals(1, reservationService.lister(null, null).size());

        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> reservationService.trouver(99L));
    }
}
