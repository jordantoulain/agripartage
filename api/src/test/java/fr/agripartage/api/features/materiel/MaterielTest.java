package fr.agripartage.api.features.materiel;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.features.materiel.model.OutilAttele;
import fr.agripartage.api.features.materiel.repository.CategorieRepository;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.model.enums.EtatMateriel;
import fr.agripartage.api.model.enums.FormeJuridique;
import fr.agripartage.api.model.enums.UniteFacturation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class MaterielTest {

    @Autowired
    private ExploitationRepository exploitationRepository;

    @Autowired
    private CategorieRepository categorieRepository;

    @Autowired
    private MaterielRepository materielRepository;

    @Test
    void persisteLesDeuxFamillesAvecHeritageJoinedEtTarifs() {
        Exploitation exp = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        Agriculteur resp = new Agriculteur("Peyrat", "Jean", "0601020304", "j.peyrat@cuma.fr", exp);
        exp.definirRepresentant(resp);
        exploitationRepository.saveAndFlush(exp);

        Categorie moissonneuse = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        moissonneuse.ajouterTarif(2025, new BigDecimal("132.00"));
        moissonneuse.ajouterTarif(2026, new BigDecimal("138.00"));
        categorieRepository.saveAndFlush(moissonneuse);

        Categorie charrue = new Categorie("Charrue 4 corps", UniteFacturation.HECTARE, false);
        charrue.ajouterTarif(2026, new BigDecimal("18.00"));
        categorieRepository.saveAndFlush(charrue);

        Automoteur moi = new Automoteur("MOI-01", "Moissonneuse CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 6, 1), new BigDecimal("180000.00"), moissonneuse, resp,
                258, new BigDecimal("2314.5"), "GH-123-AB");
        OutilAttele cha = new OutilAttele("CHA-01", "Charrue Multi-Master", "Kuhn", "Multi-Master 4",
                LocalDate.of(2021, 9, 1), new BigDecimal("18500.00"), charrue, resp,
                new BigDecimal("1.60"), 120);

        materielRepository.saveAndFlush(moi);
        materielRepository.saveAndFlush(cha);

        assertEquals(2, materielRepository.findAll().size());
        assertEquals(EtatMateriel.DISPONIBLE, moi.getEtat());
        assertEquals(new BigDecimal("132.00"), moissonneuse.tarifPourAnnee(2025));
        assertThrows(IllegalStateException.class, () -> moissonneuse.tarifPourAnnee(2024));
    }

    @Test
    void autorisePlusieursAutomoteursSansImmatriculation() {
        Exploitation exp = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        Agriculteur resp = new Agriculteur("Peyrat", "Jean", "0601020304", "j.peyrat2@cuma.fr", exp);
        exp.definirRepresentant(resp);
        exploitationRepository.saveAndFlush(exp);

        Categorie cat = categorieRepository.saveAndFlush(new Categorie("Télescopique", UniteFacturation.HEURE, false));

        Automoteur a1 = new Automoteur("TEL-01", "Télescopique 1", "Manitou", "MLT",
                LocalDate.of(2023, 1, 1), new BigDecimal("65000.00"), cat, resp,
                130, BigDecimal.ZERO, "   ");
        Automoteur a2 = new Automoteur("TEL-02", "Télescopique 2", "Manitou", "MLT",
                LocalDate.of(2024, 1, 1), new BigDecimal("70000.00"), cat, resp,
                140, BigDecimal.ZERO, null);

        materielRepository.saveAndFlush(a1);
        materielRepository.saveAndFlush(a2);

        assertNull(a1.getImmatriculation());
        assertNull(a2.getImmatriculation());
        assertEquals(2, materielRepository.findAll().size());
    }

    @Test
    void verifieInvariantsMetierDesEntites() {
        Exploitation exp = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        Agriculteur resp = new Agriculteur("Peyrat", "Jean", "0601020304", "j.peyrat3@cuma.fr", exp);
        Categorie cat = new Categorie("Tracteur", UniteFacturation.HEURE, false);
        cat.ajouterTarif(2026, new BigDecimal("25.00"));

        assertThrows(IllegalArgumentException.class, () -> cat.ajouterTarif(2026, new BigDecimal("26.00")));
        assertThrows(IllegalArgumentException.class, () -> cat.ajouterTarif(1999, new BigDecimal("20.00")));
        assertThrows(IllegalArgumentException.class, () -> cat.ajouterTarif(2027, BigDecimal.ZERO));

        Automoteur tracteur = new Automoteur("TRA-01", "Tracteur 150ch", "John Deere", "6155M",
                LocalDate.of(2022, 3, 1), new BigDecimal("110000.00"), cat, resp,
                155, new BigDecimal("500.0"), "AA-111-BB");
        tracteur.mettreAJourCompteur(new BigDecimal("520.5"));
        assertEquals(new BigDecimal("520.5"), tracteur.getCompteurHoraire());
        assertThrows(IllegalArgumentException.class, () -> tracteur.mettreAJourCompteur(new BigDecimal("510.0")));

        tracteur.changerEtat(EtatMateriel.EN_REVISION);
        assertEquals(EtatMateriel.EN_REVISION, tracteur.getEtat());
        assertThrows(IllegalArgumentException.class, () -> tracteur.changerEtat(null));

        assertThrows(IllegalArgumentException.class, () -> new Automoteur(
                "TRA-02", "Tracteur", "JD", "6155M", LocalDate.now(), new BigDecimal("1000"),
                cat, resp, 0, BigDecimal.ZERO, null));
        assertThrows(IllegalArgumentException.class, () -> new OutilAttele(
                "CHA-02", "Charrue", "Kuhn", "MM", LocalDate.now(), new BigDecimal("1000"),
                cat, resp, BigDecimal.ZERO, 100));
    }
}
