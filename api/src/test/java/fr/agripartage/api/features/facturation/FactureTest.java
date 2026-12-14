package fr.agripartage.api.features.facturation;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.atelier.model.Intervention;
import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.facturation.model.Facture;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.model.enums.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FactureTest {

    @Test
    void reconstitueFacture20260214Annexe2() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat@cuma.fr", gaec);
        Agriculteur alain = new Agriculteur("Peyrat", "Alain", "0600000002", "a.peyrat@cuma.fr", gaec);
        gaec.definirRepresentant(jean);

        Categorie catTel = new Categorie("Télescopique", UniteFacturation.HEURE, false);
        catTel.ajouterTarif(2026, new BigDecimal("23.00"));
        Categorie catMoiss = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        catMoiss.ajouterTarif(2025, new BigDecimal("132.00"));
        catMoiss.ajouterTarif(2026, new BigDecimal("138.00"));

        Automoteur tel02 = new Automoteur("TEL-02", "Télescopique Manitou", "Manitou", "MLT 635",
                LocalDate.of(2021, 1, 1), new BigDecimal("65000"), catTel, alain, 130, new BigDecimal("1200.0"), null);
        Automoteur moi01 = new Automoteur("MOI-01", "Moissonneuse NH", "New Holland", "CX5.80",
                LocalDate.of(2022, 6, 1), new BigDecimal("180000"), catMoiss, jean, 258, new BigDecimal("2314.5"), null);

        Salarie brousse = new Salarie("S02", "Brousse", "Thomas", LocalDate.of(2019, 1, 1),
                PosteSalarie.CHAUFFEUR_MECANICIEN, new BigDecimal("31.00"));
        Salarie faure = new Salarie("S03", "Faure", "Kévin", LocalDate.of(2020, 1, 1),
                PosteSalarie.MECANICIEN_ATELIER, new BigDecimal("28.00"));

        BonDeTravail bon0405 = new BonDeTravail("0405", LocalDate.of(2026, 8, 12),
                new BigDecimal("6.00"), "Saint-Yrieix", null,
                new BigDecimal("1200.0"), new BigDecimal("1206.0"), tel02, alain, null, null, null);
        BonDeTravail bon0412 = new BonDeTravail("0412", LocalDate.of(2026, 8, 14),
                new BigDecimal("18.50"), "Coussac-Bonneval", "Courroie abîmée",
                new BigDecimal("2314.5"), new BigDecimal("2323.0"), moi01, jean, null, brousse, new BigDecimal("8.50"));

        Intervention casse = new Intervention("A-2026-087", LocalDate.of(2026, 8, 16),
                TypeIntervention.REPARATION_CASSE, new BigDecimal("3.50"),
                "Remplacement courroie", moi01, faure, bon0412, new BigDecimal("150.00"));

        Facture facture = new Facture("2026-0214", 2026, 8, LocalDate.of(2026, 9, 5), gaec);
        facture.ajouterBon(bon0405);
        facture.ajouterBon(bon0412);
        facture.ajouterFranchise(casse);

        assertEquals(LocalDate.of(2026, 10, 5), facture.dateEcheance());
        assertEquals(new BigDecimal("3104.50"), facture.totalHT());
        assertEquals(new BigDecimal("620.90"), facture.montantTVA());
        assertEquals(new BigDecimal("3725.40"), facture.totalTTC());

        // RG25 : passage en retard après le 05/10/2026 puis paiement
        facture.verifierRetard(LocalDate.of(2026, 10, 6));
        assertEquals(StatutFacture.EN_RETARD, facture.getStatut());
        facture.marquerPayee(LocalDate.of(2026, 10, 7));
        assertEquals(StatutFacture.PAYEE, facture.getStatut());
        assertThrows(IllegalStateException.class, () -> facture.marquerPayee(LocalDate.of(2026, 10, 8)));

        // RG26 & RG27 : impossible de facturer deux fois le même bon ou la même franchise
        Facture autre = new Facture("2026-0215", 2026, 8, LocalDate.of(2026, 9, 5), gaec);
        assertThrows(IllegalStateException.class, () -> autre.ajouterBon(bon0412));
        assertThrows(IllegalStateException.class, () -> autre.ajouterFranchise(casse));
    }

    @Test
    void verifieFormatNumeroEtReglesRattachementBonsEtFranchises() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC", FormeJuridique.GAEC, "Adresse", LocalDate.now(), 5);
        Exploitation earl = new Exploitation("91234567800011", "EARL", FormeJuridique.EARL, "Adresse", LocalDate.now(), 5);
        Agriculteur jPeyrat = new Agriculteur("Peyrat", "Jean", "0600000001", "j@cuma.fr", gaec);
        Agriculteur pMazaud = new Agriculteur("Mazaud", "Pierre", "0600000002", "p@cuma.fr", earl);

        assertThrows(IllegalArgumentException.class, () ->
                new Facture("26-214", 2026, 8, LocalDate.now(), gaec));

        Categorie cat = new Categorie("Télescopique", UniteFacturation.HEURE, false);
        cat.ajouterTarif(2026, new BigDecimal("23.00"));
        Automoteur tel = new Automoteur("TEL-02", "Télescopique", "Manitou", "MLT", LocalDate.now(),
                new BigDecimal("60000"), cat, jPeyrat, 130, BigDecimal.TEN, null);
        Salarie faure = new Salarie("S03", "Faure", "Kévin", LocalDate.now(),
                PosteSalarie.MECANICIEN_ATELIER, new BigDecimal("28.00"));

        BonDeTravail bonSeptembre = new BonDeTravail("0500", LocalDate.of(2026, 9, 2),
                new BigDecimal("4.00"), "Limoges", null, BigDecimal.TEN, new BigDecimal("14.0"),
                tel, jPeyrat, null, null, null);
        BonDeTravail bonAutreExp = new BonDeTravail("0501", LocalDate.of(2026, 8, 12),
                new BigDecimal("4.00"), "Coussac", null, BigDecimal.TEN, new BigDecimal("14.0"),
                tel, pMazaud, null, null, null);
        Intervention panneSansFranchise = new Intervention("A-2026-090", LocalDate.of(2026, 8, 16),
                TypeIntervention.REPARATION_PANNE, BigDecimal.ONE, "Panne", tel, faure, null, null);

        Facture f = new Facture("2026-0216", 2026, 8, LocalDate.of(2026, 9, 5), gaec);
        assertThrows(IllegalArgumentException.class, () -> f.ajouterBon(bonSeptembre));
        assertThrows(IllegalArgumentException.class, () -> f.ajouterBon(bonAutreExp));
        assertThrows(IllegalArgumentException.class, () -> f.ajouterFranchise(panneSansFranchise));
    }
}
