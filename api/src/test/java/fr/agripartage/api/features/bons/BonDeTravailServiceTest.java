package fr.agripartage.api.features.bons;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.AgriculteurRepository;
import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.features.atelier.repository.SalarieRepository;
import fr.agripartage.api.features.bons.dto.BonDeTravailRequest;
import fr.agripartage.api.features.bons.dto.BonDeTravailResponse;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.bons.repository.BonDeTravailRepository;
import fr.agripartage.api.features.bons.service.BonDeTravailService;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.features.reservations.repository.ReservationRepository;
import fr.agripartage.api.model.enums.FormeJuridique;
import fr.agripartage.api.model.enums.PosteSalarie;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BonDeTravailServiceTest {

    @Mock
    private BonDeTravailRepository bonRepository;

    @Mock
    private MaterielRepository materielRepository;

    @Mock
    private AgriculteurRepository agriculteurRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private SalarieRepository salarieRepository;

    @InjectMocks
    private BonDeTravailService bonService;

    private Automoteur materiel;
    private Agriculteur utilisateur;
    private Salarie chauffeur;

    @BeforeEach
    void setUp() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        utilisateur = new Agriculteur("Peyrat", "Jean", "0600000001", "jean@cuma.fr", gaec);
        Categorie moiss = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        moiss.ajouterTarif(2026, new BigDecimal("138.00"));
        materiel = new Automoteur("MOI-01", "Moissonneuse CX5.80", "NH", "CX5.80",
                LocalDate.of(2022, 6, 1), new BigDecimal("180000"), moiss, utilisateur,
                258, new BigDecimal("2314.5"), "AA-123-BB");
        chauffeur = new Salarie("S02", "Brousse", "Thomas", LocalDate.of(2019, 4, 1),
                PosteSalarie.CHAUFFEUR_MECANICIEN, new BigDecimal("31.00"));
    }

    @Test
    void creerBonSynchroniseCompteurAutomoteurEtCalculeMontant() {
        BonDeTravailRequest req = new BonDeTravailRequest(
                "0412", LocalDate.of(2026, 8, 14), new BigDecimal("18.5"), "Coussac-Bonneval", "RAS",
                new BigDecimal("2314.5"), new BigDecimal("2323.0"), 1L, 2L, null, 3L, new BigDecimal("8.5")
        );

        when(bonRepository.existsByNumero("0412")).thenReturn(false);
        when(materielRepository.findById(1L)).thenReturn(Optional.of(materiel));
        when(agriculteurRepository.findById(2L)).thenReturn(Optional.of(utilisateur));
        when(salarieRepository.findById(3L)).thenReturn(Optional.of(chauffeur));
        when(bonRepository.save(any(BonDeTravail.class))).thenAnswer(inv -> inv.getArgument(0));

        BonDeTravailResponse resp = bonService.creer(req);

        assertEquals(new BigDecimal("2816.50"), resp.montantHT());
        assertEquals(new BigDecimal("2323.0"), materiel.getCompteurHoraire());
        verify(materielRepository).save(materiel);

        when(bonRepository.existsByNumero("0412")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> bonService.creer(req));
    }

    @Test
    void modifierSupprimerEtFiltrerBons() {
        BonDeTravail bon = new BonDeTravail("0412", LocalDate.of(2026, 8, 14), new BigDecimal("10.0"),
                "Coussac", null, new BigDecimal("2314.5"), new BigDecimal("2320.0"),
                materiel, utilisateur, null, null, null);

        when(bonRepository.findById(10L)).thenReturn(Optional.of(bon));
        when(bonRepository.existsByNumeroAndIdNot("0412", 10L)).thenReturn(false);
        when(materielRepository.findById(1L)).thenReturn(Optional.of(materiel));
        when(agriculteurRepository.findById(2L)).thenReturn(Optional.of(utilisateur));
        when(bonRepository.save(any(BonDeTravail.class))).thenAnswer(inv -> inv.getArgument(0));

        BonDeTravailRequest updateReq = new BonDeTravailRequest(
                "0412", LocalDate.of(2026, 8, 14), new BigDecimal("12.0"), "Saint-Yrieix", null,
                new BigDecimal("2314.5"), new BigDecimal("2325.0"), 1L, 2L, null, null, null
        );
        BonDeTravailResponse updated = bonService.modifier(10L, updateReq);
        assertEquals("Saint-Yrieix", updated.commune());
        assertEquals(new BigDecimal("2325.0"), materiel.getCompteurHoraire());

        when(bonRepository.findAll(Sort.by(Sort.Direction.DESC, "dateUtilisation"))).thenReturn(List.of(bon));
        assertEquals(1, bonService.lister(null, null, null, null).size());

        when(bonRepository.findByDateUtilisationBetweenOrderByDateUtilisationDesc(
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 31))).thenReturn(List.of(bon));
        assertEquals(1, bonService.lister(null, 2026, 8, null).size());

        assertThrows(IllegalArgumentException.class, () -> bonService.lister(null, 2026, null, null));
        assertThrows(IllegalArgumentException.class, () -> bonService.lister(null, 2026, 13, null));

        bonService.supprimer(10L);
        verify(bonRepository).delete(bon);

        when(bonRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> bonService.trouver(99L));
    }
}
