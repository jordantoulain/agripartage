package fr.agripartage.api.common.config;

import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import fr.agripartage.api.features.atelier.repository.InterventionRepository;
import fr.agripartage.api.features.auth.repository.UtilisateurRepository;
import fr.agripartage.api.features.bons.repository.BonDeTravailRepository;
import fr.agripartage.api.features.facturation.repository.FactureRepository;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.features.reservations.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class DevDataSeederTest {

    @Autowired
    private DevDataSeeder seeder;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private ExploitationRepository exploitationRepository;

    @Autowired
    private MaterielRepository materielRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private BonDeTravailRepository bonRepository;

    @Autowired
    private InterventionRepository interventionRepository;

    @Autowired
    private FactureRepository factureRepository;

    @Test
    void seederPeupleLaBaseEtResteIdempotent() {
        assertEquals(3, utilisateurRepository.count());
        assertEquals(3, exploitationRepository.count());
        assertEquals(4, materielRepository.count());
        assertEquals(3, reservationRepository.count());
        assertEquals(3, bonRepository.count());
        assertEquals(2, interventionRepository.count());
        assertEquals(1, factureRepository.count());

        // Un second appel ne duplique rien
        seeder.run();
        assertEquals(3, utilisateurRepository.count());
        assertTrue(bonRepository.findAll().stream().anyMatch(b -> b.getFacture() == null));
    }
}
