package fr.agripartage.api.features.materiel;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.AgriculteurRepository;
import fr.agripartage.api.features.materiel.dto.*;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.features.materiel.model.Materiel;
import fr.agripartage.api.features.materiel.model.OutilAttele;
import fr.agripartage.api.features.materiel.repository.AutomoteurRepository;
import fr.agripartage.api.features.materiel.repository.CategorieRepository;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.features.materiel.service.MaterielService;
import fr.agripartage.api.model.enums.EtatMateriel;
import fr.agripartage.api.model.enums.FormeJuridique;
import fr.agripartage.api.model.enums.UniteFacturation;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaterielServiceTest {

    @Mock
    private CategorieRepository categorieRepository;

    @Mock
    private MaterielRepository materielRepository;

    @Mock
    private AutomoteurRepository automoteurRepository;

    @Mock
    private AgriculteurRepository agriculteurRepository;

    @InjectMocks
    private MaterielService materielService;

    private Categorie categorie;
    private Agriculteur responsable;

    @BeforeEach
    void setUp() {
        Exploitation exp = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        responsable = new Agriculteur("Peyrat", "Jean", "0600000001", "jean@cuma.fr", exp);
        categorie = new Categorie("Tracteur", UniteFacturation.HEURE, false);
    }

    @Test
    void creerEtModifierEtSupprimerCategorie() {
        CategorieRequest req = new CategorieRequest("Tracteur", UniteFacturation.HEURE, false);
        when(categorieRepository.existsByLibelle("Tracteur")).thenReturn(false);
        when(categorieRepository.save(any(Categorie.class))).thenAnswer(inv -> inv.getArgument(0));

        CategorieResponse created = materielService.creerCategorie(req);
        assertEquals("Tracteur", created.libelle());

        when(categorieRepository.existsByLibelle("Tracteur")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> materielService.creerCategorie(req));

        when(categorieRepository.findById(1L)).thenReturn(Optional.of(categorie));
        when(categorieRepository.existsByLibelleAndIdNot("Moissonneuse", 1L)).thenReturn(false);
        CategorieResponse updated = materielService.modifierCategorie(
                1L, new CategorieRequest("Moissonneuse", UniteFacturation.HECTARE, true));
        assertEquals("Moissonneuse", updated.libelle());
        assertTrue(updated.avecChauffeurPossible());

        when(materielRepository.existsByCategorieId(1L)).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> materielService.supprimerCategorie(1L));

        when(materielRepository.existsByCategorieId(1L)).thenReturn(false);
        materielService.supprimerCategorie(1L);
        verify(categorieRepository).delete(categorie);
    }

    @Test
    void ajouterEtConsulterTarif() {
        when(categorieRepository.findById(1L)).thenReturn(Optional.of(categorie));
        when(categorieRepository.save(any(Categorie.class))).thenAnswer(inv -> inv.getArgument(0));

        CategorieResponse cat = materielService.ajouterTarif(1L, new TarifRequest(2026, new BigDecimal("42.50")));
        assertEquals(1, cat.tarifs().size());

        TarifResponse tarif = materielService.trouverTarifPourAnnee(1L, 2026);
        assertEquals(new BigDecimal("42.50"), tarif.tarifHT());

        assertThrows(IllegalStateException.class, () -> materielService.trouverTarifPourAnnee(1L, 2025));
    }

    @Test
    void creerAutomoteurVerifieNumeroInventaireEtImmatriculation() {
        AutomoteurRequest req = new AutomoteurRequest(
                "TRA-01", "Tracteur 150ch", "Fendt", "516 Vario",
                LocalDate.of(2023, 5, 1), new BigDecimal("140000.00"),
                1L, 2L, 165, new BigDecimal("120.0"), "AB-123-CD"
        );

        when(materielRepository.existsByNumeroInventaire("TRA-01")).thenReturn(false);
        when(automoteurRepository.existsByImmatriculation("AB-123-CD")).thenReturn(false);
        when(categorieRepository.findById(1L)).thenReturn(Optional.of(categorie));
        when(agriculteurRepository.findById(2L)).thenReturn(Optional.of(responsable));
        when(materielRepository.save(any(Automoteur.class))).thenAnswer(inv -> inv.getArgument(0));

        MaterielResponse resp = materielService.creerAutomoteur(req);
        assertEquals("AUTOMOTEUR", resp.type());
        assertEquals("AB-123-CD", resp.immatriculation());

        when(automoteurRepository.existsByImmatriculation("AB-123-CD")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> materielService.creerAutomoteur(req));

        when(materielRepository.existsByNumeroInventaire("TRA-01")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> materielService.creerAutomoteur(req));
    }

    @Test
    void creerModifierOutilAtteleEtChangerEtatEtCompteur() {
        OutilAtteleRequest outilReq = new OutilAtteleRequest(
                "CHA-01", "Charrue", "Kuhn", "Multi-Master",
                LocalDate.of(2022, 9, 1), new BigDecimal("18000.00"),
                1L, 2L, new BigDecimal("1.80"), 120
        );
        when(materielRepository.existsByNumeroInventaire("CHA-01")).thenReturn(false);
        when(categorieRepository.findById(1L)).thenReturn(Optional.of(categorie));
        when(agriculteurRepository.findById(2L)).thenReturn(Optional.of(responsable));
        when(materielRepository.save(any(Materiel.class))).thenAnswer(inv -> inv.getArgument(0));

        MaterielResponse outil = materielService.creerOutilAttele(outilReq);
        assertEquals("OUTIL_ATTELE", outil.type());

        OutilAttele entity = new OutilAttele("CHA-01", "Charrue", "Kuhn", "Multi-Master",
                LocalDate.of(2022, 9, 1), new BigDecimal("18000.00"), categorie, responsable,
                new BigDecimal("1.80"), 120);
        when(materielRepository.findById(10L)).thenReturn(Optional.of(entity));

        assertThrows(IllegalArgumentException.class, () -> materielService.mettreAJourCompteur(10L, BigDecimal.TEN));

        MaterielResponse enRevision = materielService.changerEtat(10L, EtatMateriel.EN_REVISION);
        assertEquals(EtatMateriel.EN_REVISION, enRevision.etat());

        when(materielRepository.findByEtat(EtatMateriel.EN_REVISION)).thenReturn(List.of(entity));
        assertEquals(1, materielService.listerMateriels(EtatMateriel.EN_REVISION).size());

        materielService.supprimerMateriel(10L);
        verify(materielRepository).delete(entity);

        when(materielRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> materielService.trouverMateriel(99L));
    }
}
