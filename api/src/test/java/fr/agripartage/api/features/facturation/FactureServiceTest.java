package fr.agripartage.api.features.facturation;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import fr.agripartage.api.features.atelier.model.Intervention;
import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.features.atelier.repository.InterventionRepository;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.bons.repository.BonDeTravailRepository;
import fr.agripartage.api.features.facturation.dto.FactureRequest;
import fr.agripartage.api.features.facturation.dto.FactureResponse;
import fr.agripartage.api.features.facturation.dto.PaiementRequest;
import fr.agripartage.api.features.facturation.model.Facture;
import fr.agripartage.api.features.facturation.repository.FactureRepository;
import fr.agripartage.api.features.facturation.service.FactureService;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.model.enums.*;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FactureServiceTest {

    @Mock
    private FactureRepository factureRepository;

    @Mock
    private ExploitationRepository exploitationRepository;

    @Mock
    private BonDeTravailRepository bonRepository;

    @Mock
    private InterventionRepository interventionRepository;

    @InjectMocks
    private FactureService factureService;

    private Exploitation gaec;
    private BonDeTravail bon0405;
    private Intervention casse;

    @BeforeEach
    void setUp() {
        gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "jean@cuma.fr", gaec);
        gaec.definirRepresentant(jean);

        Categorie catTel = new Categorie("Télescopique", UniteFacturation.HEURE, false);
        catTel.ajouterTarif(2025, new BigDecimal("22.00"));
        catTel.ajouterTarif(2026, new BigDecimal("23.00"));
        Automoteur tel = new Automoteur("TEL-02", "Télescopique", "Manitou", "MLT",
                LocalDate.now(), new BigDecimal("65000"), catTel, jean, 130, BigDecimal.TEN, null);
        Salarie faure = new Salarie("S03", "Faure", "Kévin", LocalDate.now(),
                PosteSalarie.MECANICIEN_ATELIER, new BigDecimal("28.00"));

        bon0405 = new BonDeTravail("0405", LocalDate.of(2026, 8, 12), new BigDecimal("6.00"),
                "Saint-Yrieix", null, BigDecimal.TEN, new BigDecimal("16.0"), tel, jean, null, null, null);
        casse = new Intervention("A-2026-087", LocalDate.of(2026, 8, 16),
                TypeIntervention.REPARATION_CASSE, new BigDecimal("3.50"), "Casse",
                tel, faure, bon0405, new BigDecimal("150.00"));
    }

    @Test
    void creerFactureVerifieUniciteEtCalculeTotaux() {
        FactureRequest req = new FactureRequest(
                "2026-0214", 2026, 8, LocalDate.of(2026, 9, 5), 1L, List.of(10L), List.of(20L));

        when(factureRepository.existsByNumero("2026-0214")).thenReturn(false);
        when(factureRepository.existsByExploitationIdAndAnneeAndMois(1L, 2026, 8)).thenReturn(false);
        when(exploitationRepository.findById(1L)).thenReturn(Optional.of(gaec));
        when(bonRepository.findById(10L)).thenReturn(Optional.of(bon0405));
        when(interventionRepository.findById(20L)).thenReturn(Optional.of(casse));
        when(factureRepository.save(any(Facture.class))).thenAnswer(inv -> inv.getArgument(0));

        FactureResponse resp = factureService.creer(req);
        // 138.00 + 150.00 = 288.00 HT -> TVA 57.60 -> TTC 345.60
        assertEquals(new BigDecimal("288.00"), resp.totalHT());
        assertEquals(new BigDecimal("345.60"), resp.totalTTC());
        assertEquals("Jean Peyrat", resp.destinataireNomComplet());

        when(factureRepository.existsByExploitationIdAndAnneeAndMois(1L, 2026, 8)).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> factureService.creer(req));

        when(factureRepository.existsByNumero("2026-0214")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> factureService.creer(req));
    }

    @Test
    void paiementRetardsEtSuppression() {
        Facture enRetard = new Facture("2025-0001", 2025, 1, LocalDate.of(2025, 2, 1), gaec);
        enRetard.ajouterBon(new BonDeTravail("0100", LocalDate.of(2025, 1, 10), new BigDecimal("2.00"),
                "Saint-Yrieix", null, BigDecimal.TEN, new BigDecimal("12.0"),
                bon0405.getMateriel(), bon0405.getUtilisateur(), null, null, null));

        when(factureRepository.findByStatutOrderByDateEmissionDesc(StatutFacture.EMISE)).thenReturn(List.of(enRetard));
        when(factureRepository.findByStatutOrderByDateEmissionDesc(StatutFacture.EN_RETARD)).thenReturn(List.of(enRetard));

        List<FactureResponse> retards = factureService.verifierRetards();
        assertEquals(1, retards.size());
        assertEquals(StatutFacture.EN_RETARD, retards.get(0).statut());

        when(factureRepository.findById(1L)).thenReturn(Optional.of(enRetard));
        when(factureRepository.save(any(Facture.class))).thenAnswer(inv -> inv.getArgument(0));
        FactureResponse payee = factureService.enregistrerPaiement(1L, new PaiementRequest(LocalDate.of(2025, 3, 15)));
        assertEquals(StatutFacture.PAYEE, payee.statut());

        assertThrows(IllegalStateException.class, () -> factureService.supprimer(1L));

        Facture brouillon = new Facture("2026-0002", 2026, 2, LocalDate.of(2026, 3, 5), gaec);
        when(factureRepository.findById(2L)).thenReturn(Optional.of(brouillon));
        factureService.supprimer(2L);
        verify(factureRepository).delete(brouillon);

        when(factureRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> factureService.trouver(99L));
    }
}
