package fr.agripartage.api.features.reservations;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.features.materiel.model.OutilAttele;
import fr.agripartage.api.features.reservations.model.Reservation;
import fr.agripartage.api.model.enums.EtatMateriel;
import fr.agripartage.api.model.enums.FormeJuridique;
import fr.agripartage.api.model.enums.StatutReservation;
import fr.agripartage.api.model.enums.UniteFacturation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {

    @Test
    void refuseDateFinAnterieureOuEgaleAuDebut() {
        Exploitation exp = new Exploitation("81234567800019", "GAEC", FormeJuridique.GAEC, "Adresse", LocalDate.now(), 5);
        Agriculteur agr = new Agriculteur("Peyrat", "Jean", "0600000001", "j@cuma.fr", exp);
        Categorie cat = new Categorie("Bétaillère", UniteFacturation.JOUR, false);
        Automoteur mat = new Automoteur("BET-01", "Bétaillère", "Ifor", "X", LocalDate.now(),
                new BigDecimal("5000"), cat, agr, 100, BigDecimal.ZERO, null);

        LocalDateTime debut = LocalDateTime.of(2026, 8, 16, 8, 0);
        assertThrows(IllegalArgumentException.class, () ->
                new Reservation("R-0400", debut, debut, debut.minusDays(1), mat, agr));
        assertThrows(IllegalArgumentException.class, () ->
                new Reservation("R-0401", debut, debut.minusHours(1), debut.minusDays(1), mat, agr));
    }

    @Test
    void reproduitChevauchementDocumentBSurMoissonneuseMoi01() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        Agriculteur jPeyrat = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat@cuma.fr", gaec);
        Exploitation earl = new Exploitation("91234567800011", "EARL Mazaud",
                FormeJuridique.EARL, "Coussac", LocalDate.of(2021, 1, 1), 5);
        Agriculteur pMazaud = new Agriculteur("Mazaud", "Pierre", "0600000002", "p.mazaud@cuma.fr", earl);

        Categorie moiss = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        Automoteur moi01 = new Automoteur("MOI-01", "Moissonneuse CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 6, 1), new BigDecimal("180000"), moiss, jPeyrat,
                258, new BigDecimal("2314.5"), "AA-123-BB");

        Reservation r1 = new Reservation("R-0387",
                LocalDateTime.of(2026, 8, 13, 7, 0),
                LocalDateTime.of(2026, 8, 14, 20, 0),
                LocalDateTime.of(2026, 8, 1, 9, 0), moi01, jPeyrat);
        r1.confirmer(List.of());
        assertEquals(StatutReservation.CONFIRMEE, r1.getStatut());

        Reservation r2 = new Reservation("R-0388",
                LocalDateTime.of(2026, 8, 14, 14, 0),
                LocalDateTime.of(2026, 8, 15, 20, 0),
                LocalDateTime.of(2026, 8, 2, 10, 0), moi01, pMazaud);

        assertTrue(r1.chevauche(r2));
        assertThrows(IllegalStateException.class, () -> r2.confirmer(List.of(r1)));
    }

    @Test
    void autoriseCreneauxAdjacentsEtMaterielsDifferents() {
        Exploitation exp = new Exploitation("81234567800019", "Ferme Lascaux",
                FormeJuridique.INDIVIDUELLE, "Lascaux", LocalDate.of(2020, 1, 1), 4);
        Agriculteur lascaux = new Agriculteur("Lascaux", "Marc", "0600000003", "m.lascaux@cuma.fr", exp);
        Categorie catTracteur = new Categorie("Tracteur", UniteFacturation.HEURE, false);
        Categorie catCharrue = new Categorie("Charrue", UniteFacturation.HECTARE, false);

        Automoteur tra03 = new Automoteur("TRA-03", "Tracteur 6155R", "John Deere", "6155R",
                LocalDate.now(), new BigDecimal("120000"), catTracteur, lascaux, 155, BigDecimal.TEN, null);
        OutilAttele cha01 = new OutilAttele("CHA-01", "Charrue", "Kuhn", "Multi-Master",
                LocalDate.now(), new BigDecimal("18000"), catCharrue, lascaux, new BigDecimal("1.60"), 120);

        Reservation rMatin = new Reservation("R-0390",
                LocalDateTime.of(2026, 8, 17, 8, 0),
                LocalDateTime.of(2026, 8, 17, 12, 0),
                LocalDateTime.of(2026, 8, 10, 9, 0), tra03, lascaux);
        rMatin.confirmer(List.of());

        Reservation rApresMidi = new Reservation("R-0391",
                LocalDateTime.of(2026, 8, 17, 12, 0),
                LocalDateTime.of(2026, 8, 17, 18, 0),
                LocalDateTime.of(2026, 8, 10, 9, 5), tra03, lascaux);
        assertFalse(rMatin.chevauche(rApresMidi));
        rApresMidi.confirmer(List.of(rMatin));
        assertEquals(StatutReservation.CONFIRMEE, rApresMidi.getStatut());

        Reservation rCharrue = new Reservation("R-0392",
                LocalDateTime.of(2026, 8, 17, 8, 0),
                LocalDateTime.of(2026, 8, 17, 18, 0),
                LocalDateTime.of(2026, 8, 10, 9, 0), cha01, lascaux);
        assertFalse(rMatin.chevauche(rCharrue));
        rCharrue.confirmer(List.of(rMatin, rApresMidi));
        assertEquals(StatutReservation.CONFIRMEE, rCharrue.getStatut());
    }

    @Test
    void refuseConfirmationSiMaterielEnPanneEtGereAnnulation() {
        Exploitation exp = new Exploitation("81234567800019", "GAEC", FormeJuridique.GAEC, "Adresse", LocalDate.now(), 5);
        Agriculteur agr = new Agriculteur("Peyrat", "Jean", "0600000001", "j@cuma.fr", exp);
        Categorie cat = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        Automoteur mat = new Automoteur("MOI-01", "Moissonneuse", "NH", "CX", LocalDate.now(),
                new BigDecimal("100000"), cat, agr, 250, BigDecimal.TEN, null);
        mat.changerEtat(EtatMateriel.EN_PANNE);

        Reservation r = new Reservation("R-0389",
                LocalDateTime.of(2026, 8, 16, 8, 0),
                LocalDateTime.of(2026, 8, 16, 18, 0),
                LocalDateTime.of(2026, 8, 10, 9, 0), mat, agr);

        assertThrows(IllegalStateException.class, () -> r.confirmer(List.of()));
        assertThrows(IllegalStateException.class, () -> r.annuler(true));

        r.annuler(false);
        assertEquals(StatutReservation.ANNULEE, r.getStatut());
        assertThrows(IllegalStateException.class, () -> r.annuler(false));
        assertThrows(IllegalStateException.class, () -> r.mettreAJour(
                "R-0389", LocalDateTime.of(2026, 8, 17, 8, 0), LocalDateTime.of(2026, 8, 17, 18, 0), mat, agr));
    }
}
