package fr.agripartage.api.features.bons;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.features.materiel.model.OutilAttele;
import fr.agripartage.api.features.reservations.model.Reservation;
import fr.agripartage.api.model.enums.FormeJuridique;
import fr.agripartage.api.model.enums.PosteSalarie;
import fr.agripartage.api.model.enums.UniteFacturation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BonDeTravailTest {

    @Test
    void calculeBon0412AvecChauffeurEtTauxFige() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j@cuma.fr", gaec);

        Categorie moiss = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        moiss.ajouterTarif(2025, new BigDecimal("132.00"));
        moiss.ajouterTarif(2026, new BigDecimal("138.00"));

        Automoteur moi01 = new Automoteur("MOI-01", "Moissonneuse CX5.80", "NH", "CX5.80",
                LocalDate.of(2022, 6, 1), new BigDecimal("180000"), moiss, jean,
                258, new BigDecimal("2314.5"), null);
        Salarie brousse = new Salarie("S02", "Brousse", "Thomas", LocalDate.of(2019, 4, 1),
                PosteSalarie.CHAUFFEUR_MECANICIEN, new BigDecimal("31.00"));

        BonDeTravail bon = new BonDeTravail("0412", LocalDate.of(2026, 8, 14),
                new BigDecimal("18.5"), "Coussac-Bonneval", "RAS",
                new BigDecimal("2314.5"), new BigDecimal("2323.0"),
                moi01, jean, null, brousse, new BigDecimal("8.5"));

        // 18.5 * 138.00 + 8.5 * 31.00 = 2553.00 + 263.50 = 2816.50
        assertEquals(new BigDecimal("2816.50"), bon.montantHT());
        assertEquals(gaec, bon.getExploitation());
        assertEquals(new BigDecimal("31.00"), bon.getTauxHoraireChauffeur());
    }

    @Test
    void outilAtteleIgnoreLesCompteursEtRefuseChauffeurSiNonAutorise() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC", FormeJuridique.GAEC, "Adresse", LocalDate.now(), 5);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j@cuma.fr", gaec);
        Categorie charrue = new Categorie("Charrue", UniteFacturation.HECTARE, false);
        charrue.ajouterTarif(2026, new BigDecimal("18.00"));
        OutilAttele cha = new OutilAttele("CHA-01", "Charrue", "Kuhn", "M4", LocalDate.now(),
                new BigDecimal("15000"), charrue, jean, new BigDecimal("1.60"), 110);
        Salarie s = new Salarie("S02", "Brousse", "Thomas", LocalDate.now(),
                PosteSalarie.CHAUFFEUR_MECANICIEN, new BigDecimal("31.00"));

        BonDeTravail bonOutil = new BonDeTravail("0415", LocalDate.of(2026, 8, 14),
                new BigDecimal("5.00"), "Limoges", null, new BigDecimal("10.0"), new BigDecimal("20.0"),
                cha, jean, null, null, null);
        assertNull(bonOutil.getCompteurDepart());
        assertNull(bonOutil.getCompteurRetour());
        assertEquals(new BigDecimal("90.00"), bonOutil.montantHT());

        assertThrows(IllegalArgumentException.class, () ->
                new BonDeTravail("0413", LocalDate.of(2026, 8, 14), new BigDecimal("5"), "Limoges",
                        null, null, null, cha, jean, null, s, new BigDecimal("3")));
    }

    @Test
    void refuseCompteurRetourInferieurAuDepartEtReservationInvalide() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC", FormeJuridique.GAEC, "Adresse", LocalDate.now(), 5);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j@cuma.fr", gaec);
        Categorie cat = new Categorie("Télescopique", UniteFacturation.HEURE, false);
        Automoteur tel = new Automoteur("TEL-02", "Télescopique", "Manitou", "MLT", LocalDate.now(),
                new BigDecimal("60000"), cat, jean, 130, BigDecimal.TEN, null);
        Automoteur autre = new Automoteur("TEL-03", "Télescopique 2", "Manitou", "MLT", LocalDate.now(),
                new BigDecimal("60000"), cat, jean, 130, BigDecimal.TEN, null);

        assertThrows(IllegalArgumentException.class, () ->
                new BonDeTravail("0414", LocalDate.of(2026, 8, 14), new BigDecimal("4"), "Limoges",
                        null, new BigDecimal("100.0"), new BigDecimal("95.0"),
                        tel, jean, null, null, null));

        Reservation resAnnulee = new Reservation("R-0100", LocalDateTime.of(2026, 8, 14, 8, 0),
                LocalDateTime.of(2026, 8, 14, 18, 0), LocalDateTime.of(2026, 8, 1, 9, 0), tel, jean);
        resAnnulee.annuler(false);
        assertThrows(IllegalArgumentException.class, () ->
                new BonDeTravail("0416", LocalDate.of(2026, 8, 14), new BigDecimal("4"), "Limoges",
                        null, new BigDecimal("10.0"), new BigDecimal("14.0"),
                        tel, jean, resAnnulee, null, null));

        Reservation resAutreMateriel = new Reservation("R-0101", LocalDateTime.of(2026, 8, 14, 8, 0),
                LocalDateTime.of(2026, 8, 14, 18, 0), LocalDateTime.of(2026, 8, 1, 9, 0), autre, jean);
        resAutreMateriel.confirmer(List.of());
        assertThrows(IllegalArgumentException.class, () ->
                new BonDeTravail("0417", LocalDate.of(2026, 8, 14), new BigDecimal("4"), "Limoges",
                        null, new BigDecimal("10.0"), new BigDecimal("14.0"),
                        tel, jean, resAutreMateriel, null, null));
    }
}
