package fr.agripartage.api.features.atelier;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.atelier.dto.*;
import fr.agripartage.api.features.atelier.model.Intervention;
import fr.agripartage.api.features.atelier.model.Piece;
import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.features.atelier.repository.InterventionRepository;
import fr.agripartage.api.features.atelier.repository.PieceRepository;
import fr.agripartage.api.features.atelier.repository.SalarieRepository;
import fr.agripartage.api.features.atelier.service.AtelierService;
import fr.agripartage.api.features.bons.repository.BonDeTravailRepository;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.model.enums.FormeJuridique;
import fr.agripartage.api.model.enums.PosteSalarie;
import fr.agripartage.api.model.enums.TypeIntervention;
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
class AtelierServiceTest {

    @Mock
    private SalarieRepository salarieRepository;

    @Mock
    private PieceRepository pieceRepository;

    @Mock
    private InterventionRepository interventionRepository;

    @Mock
    private MaterielRepository materielRepository;

    @Mock
    private BonDeTravailRepository bonRepository;

    @InjectMocks
    private AtelierService atelierService;

    private Salarie mecanicien;
    private Piece courroie;
    private Automoteur materiel;

    @BeforeEach
    void setUp() {
        Exploitation exp = new Exploitation("81234567800019", "GAEC", FormeJuridique.GAEC, "Adresse", LocalDate.now(), 5);
        Agriculteur resp = new Agriculteur("Peyrat", "Jean", "0600000001", "j@cuma.fr", exp);
        Categorie cat = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        materiel = new Automoteur("MOI-01", "Moissonneuse", "NH", "CX", LocalDate.now(),
                new BigDecimal("180000"), cat, resp, 258, BigDecimal.TEN, null);
        mecanicien = new Salarie("S03", "Faure", "Kévin", LocalDate.of(2020, 1, 1),
                PosteSalarie.MECANICIEN_ATELIER, new BigDecimal("28.00"));
        courroie = new Piece("84455012", "Courroie", new BigDecimal("186.40"), 3);
    }

    @Test
    void crudSalarieEtProtectionSuppression() {
        SalarieRequest req = new SalarieRequest("S03", "Faure", "Kévin", LocalDate.of(2020, 1, 1),
                PosteSalarie.MECANICIEN_ATELIER, new BigDecimal("28.00"));
        when(salarieRepository.existsByMatricule("S03")).thenReturn(false);
        when(salarieRepository.save(any(Salarie.class))).thenAnswer(inv -> inv.getArgument(0));

        SalarieResponse created = atelierService.creerSalarie(req);
        assertEquals("S03", created.matricule());

        when(salarieRepository.existsByMatricule("S03")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> atelierService.creerSalarie(req));

        when(salarieRepository.findById(1L)).thenReturn(Optional.of(mecanicien));
        when(salarieRepository.existsByMatriculeAndIdNot("S03", 1L)).thenReturn(false);
        SalarieResponse modified = atelierService.modifierSalarie(1L, new SalarieRequest(
                "S03", "Faure", "Kévin", LocalDate.of(2020, 1, 1),
                PosteSalarie.CHAUFFEUR_MECANICIEN, new BigDecimal("30.00")));
        assertEquals(new BigDecimal("30.00"), modified.tauxHoraireFacturation());

        when(interventionRepository.existsByMecanicienId(1L)).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> atelierService.supprimerSalarie(1L));

        when(interventionRepository.existsByMecanicienId(1L)).thenReturn(false);
        when(bonRepository.existsByChauffeurId(1L)).thenReturn(false);
        atelierService.supprimerSalarie(1L);
        verify(salarieRepository).delete(mecanicien);
    }

    @Test
    void crudPieceEtProtectionSuppression() {
        PieceRequest req = new PieceRequest("84455012", "Courroie", new BigDecimal("186.40"), 3);
        when(pieceRepository.existsByReferenceFournisseur("84455012")).thenReturn(false);
        when(pieceRepository.save(any(Piece.class))).thenAnswer(inv -> inv.getArgument(0));

        PieceResponse created = atelierService.creerPiece(req);
        assertEquals("84455012", created.referenceFournisseur());

        when(pieceRepository.findById(1L)).thenReturn(Optional.of(courroie));
        when(pieceRepository.existsByReferenceFournisseurAndIdNot("84455012", 1L)).thenReturn(false);
        PieceResponse modified = atelierService.modifierPiece(1L,
                new PieceRequest("84455012", "Courroie renforcée", new BigDecimal("190.00"), 5));
        assertEquals(5, modified.quantiteStock());

        when(interventionRepository.existsByConsommationsPieceId(1L)).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> atelierService.supprimerPiece(1L));

        when(interventionRepository.existsByConsommationsPieceId(1L)).thenReturn(false);
        atelierService.supprimerPiece(1L);
        verify(pieceRepository).delete(courroie);
    }

    @Test
    void creerModifierConsommerEtListerIntervention() {
        InterventionRequest req = new InterventionRequest(
                "A-2026-087", LocalDate.of(2026, 8, 16), TypeIntervention.REPARATION_PANNE,
                new BigDecimal("3.5"), "Remplacement courroie", 1L, 2L, null, null);
        when(interventionRepository.existsByNumero("A-2026-087")).thenReturn(false);
        when(materielRepository.findById(1L)).thenReturn(Optional.of(materiel));
        when(salarieRepository.findById(2L)).thenReturn(Optional.of(mecanicien));
        when(interventionRepository.save(any(Intervention.class))).thenAnswer(inv -> inv.getArgument(0));

        InterventionResponse created = atelierService.creerIntervention(req);
        assertEquals("A-2026-087", created.numero());

        Intervention entity = new Intervention("A-2026-087", LocalDate.of(2026, 8, 16),
                TypeIntervention.REPARATION_PANNE, new BigDecimal("3.5"), "Remplacement",
                materiel, mecanicien, null, null);
        when(interventionRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(pieceRepository.findById(3L)).thenReturn(Optional.of(courroie));

        InterventionResponse withPiece = atelierService.consommerPiece(10L, new ConsommationPieceRequest(3L, 2));
        assertEquals(new BigDecimal("372.80"), withPiece.coutPieces());
        assertEquals(1, courroie.getQuantiteStock());

        when(interventionRepository.findAll(Sort.by(Sort.Direction.DESC, "dateIntervention"))).thenReturn(List.of(entity));
        assertEquals(1, atelierService.listerInterventions(null).size());

        atelierService.supprimerIntervention(10L);
        verify(interventionRepository).delete(entity);

        when(interventionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> atelierService.trouverIntervention(99L));
    }
}
