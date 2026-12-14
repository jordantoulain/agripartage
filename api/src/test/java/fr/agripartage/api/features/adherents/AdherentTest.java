package fr.agripartage.api.features.adherents;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import fr.agripartage.api.model.enums.FormeJuridique;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class AdherentTest {

    @Autowired
    private ExploitationRepository exploitationRepository;

    @Test
    void refuseRepresentantExterieurAlExploitation() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 15), 10);
        Exploitation earl = new Exploitation("91234567800011", "EARL Mazaud",
                FormeJuridique.EARL, "Coussac-Bonneval", LocalDate.of(2021, 3, 1), 5);
        Agriculteur mazaud = new Agriculteur("Mazaud", "Pierre", "0601020304", "p.mazaud@cuma.fr", earl);

        assertThrows(IllegalArgumentException.class, () -> gaec.definirRepresentant(mazaud));
    }

    @Test
    void refusePartsSocialesNullesOuNegatives() {
        assertThrows(IllegalArgumentException.class, () ->
                new Exploitation("81234567800019", "GAEC", FormeJuridique.GAEC, "Adresse", LocalDate.now(), 0));
    }

    @Test
    void refuseRetraitDuRepresentantOuDernierMembre() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 15), 10);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat@cuma.fr", gaec);
        Agriculteur luc = new Agriculteur("Peyrat", "Luc", "0600000002", "l.peyrat@cuma.fr", gaec);
        gaec.definirRepresentant(jean);

        assertThrows(IllegalStateException.class, () -> gaec.retirerMembre(jean));
        gaec.retirerMembre(luc);
        assertEquals(1, gaec.getMembres().size());
    }

    @Test
    void sauvegardeEtRelitExploitationEtMembresEnBaseH2() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 15), 10);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat@cuma.fr", gaec);
        gaec.definirRepresentant(jean);

        Exploitation saved = exploitationRepository.saveAndFlush(gaec);
        Exploitation reloaded = exploitationRepository.findById(saved.getId()).orElseThrow();

        assertEquals(1, reloaded.getMembres().size());
        assertEquals("j.peyrat@cuma.fr", reloaded.getRepresentant().getEmail());
    }
}
