package fr.agripartage.api.features.adherents;

import fr.agripartage.api.features.adherents.dto.AgriculteurRequest;
import fr.agripartage.api.features.adherents.dto.ExploitationRequest;
import fr.agripartage.api.features.adherents.dto.ExploitationResponse;
import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.AgriculteurRepository;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import fr.agripartage.api.features.adherents.service.AdherentService;
import fr.agripartage.api.model.enums.FormeJuridique;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdherentServiceTest {

    @Mock
    private ExploitationRepository exploitationRepository;

    @Mock
    private AgriculteurRepository agriculteurRepository;

    @InjectMocks
    private AdherentService adherentService;

    @Test
    void creerExploitationCreeAussiRepresentantInitial() {
        ExploitationRequest req = new ExploitationRequest(
                "81234567800019",
                "GAEC des Trois Chênes",
                FormeJuridique.GAEC,
                "Saint-Yrieix-la-Perche",
                LocalDate.of(2020, 1, 15),
                10,
                new AgriculteurRequest("Peyrat", "Jean", "0600000001", "jean.peyrat@cuma.fr")
        );

        when(exploitationRepository.existsBySiret(req.siret())).thenReturn(false);
        when(agriculteurRepository.existsByEmail(req.representantInitial().email())).thenReturn(false);
        when(exploitationRepository.save(any(Exploitation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(agriculteurRepository.save(any(Agriculteur.class))).thenAnswer(inv -> inv.getArgument(0));

        ExploitationResponse response = adherentService.creerExploitation(req);

        assertEquals("81234567800019", response.siret());
        assertEquals(1, response.membres().size());
        assertEquals("jean.peyrat@cuma.fr", response.membres().get(0).email());
    }

    @Test
    void creerExploitationRefuseSiretEnDoublon() {
        ExploitationRequest req = new ExploitationRequest(
                "81234567800019",
                "GAEC des Trois Chênes",
                FormeJuridique.GAEC,
                "Saint-Yrieix-la-Perche",
                LocalDate.of(2020, 1, 15),
                10,
                new AgriculteurRequest("Peyrat", "Jean", "0600000001", "jean.peyrat@cuma.fr")
        );

        when(exploitationRepository.existsBySiret(req.siret())).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> adherentService.creerExploitation(req));
    }

    @Test
    void trouverExploitationInexistanteLeveEntityNotFound() {
        when(exploitationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> adherentService.trouverExploitation(99L));
    }

    @Test
    void changerRepresentantRefuseAgriculteurDuneAutreExploitation() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 15), 10);
        Exploitation earl = new Exploitation("91234567800011", "EARL",
                FormeJuridique.EARL, "Coussac", LocalDate.of(2021, 3, 1), 5);
        Agriculteur autre = new Agriculteur("Mazaud", "Pierre", "0601020304", "p.mazaud@cuma.fr", earl);

        when(exploitationRepository.findById(1L)).thenReturn(Optional.of(gaec));
        when(agriculteurRepository.findById(2L)).thenReturn(Optional.of(autre));

        assertThrows(IllegalArgumentException.class, () -> adherentService.changerRepresentant(1L, 2L));
    }
}
