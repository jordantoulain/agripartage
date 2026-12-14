package fr.agripartage.api.features.atelier;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.atelier.model.Intervention;
import fr.agripartage.api.features.atelier.model.Piece;
import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.model.enums.FormeJuridique;
import fr.agripartage.api.model.enums.PosteSalarie;
import fr.agripartage.api.model.enums.TypeIntervention;
import fr.agripartage.api.model.enums.UniteFacturation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AtelierTest {

    @Test
    void figePrixPieceCalculeCoutInterventionEtCoutEntretienMateriel() {
        Exploitation exp = new Exploitation("81234567800019", "GAEC", FormeJuridique.GAEC, "Adresse", LocalDate.now(), 5);
        Agriculteur resp = new Agriculteur("Peyrat", "Jean", "0600000001", "j@cuma.fr", exp);
        Categorie cat = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        Automoteur moi = new Automoteur("MOI-01", "Moissonneuse", "NH", "CX", LocalDate.now(),
                new BigDecimal("180000"), cat, resp, 258, BigDecimal.TEN, null);
        Salarie meca = new Salarie("S03", "Faure", "Kévin", LocalDate.now(),
                PosteSalarie.MECANICIEN_ATELIER, new BigDecimal("28.00"));

        Piece courroie = new Piece("84455012", "Courroie", new BigDecimal("186.40"), 3);
        Piece graisse = new Piece("GR-400", "Cartouche graisse", new BigDecimal("4.90"), 10);

        Intervention inter = new Intervention("A-2026-087", LocalDate.of(2026, 8, 16),
                TypeIntervention.REPARATION_PANNE, new BigDecimal("3.5"), "Remplacement courroie",
                moi, meca, null, null);

        inter.ajouterPiece(courroie, 1);
        inter.ajouterPiece(graisse, 2);

        // Si le prix catalogue change ensuite, le coût de l'intervention passée ne bouge pas
        courroie.changerPrixUnitaire(new BigDecimal("220.00"));

        assertEquals(2, courroie.getQuantiteStock());
        assertEquals(8, graisse.getQuantiteStock());
        assertEquals(new BigDecimal("196.20"), inter.coutPieces());
        assertEquals(new BigDecimal("196.20"), moi.coutEntretien(2026));
        assertEquals(new BigDecimal("0.00"), moi.coutEntretien(2025));
    }

    @Test
    void refuseReparationCasseSansBonOrigineEtFranchiseHorsCasse() {
        Exploitation exp = new Exploitation("81234567800019", "GAEC", FormeJuridique.GAEC, "Adresse", LocalDate.now(), 5);
        Agriculteur resp = new Agriculteur("Peyrat", "Jean", "0600000001", "j@cuma.fr", exp);
        Categorie cat = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        Automoteur moi = new Automoteur("MOI-01", "Moissonneuse", "NH", "CX", LocalDate.now(),
                new BigDecimal("180000"), cat, resp, 258, BigDecimal.TEN, null);
        Salarie meca = new Salarie("S03", "Faure", "Kévin", LocalDate.now(),
                PosteSalarie.MECANICIEN_ATELIER, new BigDecimal("28.00"));

        assertThrows(IllegalArgumentException.class, () ->
                new Intervention("A-2026-088", LocalDate.now(), TypeIntervention.REPARATION_CASSE,
                        new BigDecimal("2.0"), "Casse", moi, meca, null, new BigDecimal("150.00")));

        assertThrows(IllegalArgumentException.class, () ->
                new Intervention("A-2026-089", LocalDate.now(), TypeIntervention.ENTRETIEN_PREVENTIF,
                        new BigDecimal("2.0"), "Vidange", moi, meca, null, new BigDecimal("50.00")));

        BonDeTravail bon = new BonDeTravail("0412", LocalDate.of(2026, 8, 14), new BigDecimal("10.0"),
                "Coussac", null, BigDecimal.TEN, new BigDecimal("20.0"), moi, resp, null, null, null);
        Intervention casse = new Intervention("A-2026-090", LocalDate.of(2026, 8, 16),
                TypeIntervention.REPARATION_CASSE, new BigDecimal("3.5"), "Casse batteur",
                moi, meca, bon, new BigDecimal("150.00"));
        assertEquals(new BigDecimal("150.00"), casse.getMontantFranchise());
    }

    @Test
    void refuseStockInsuffisantDoublonPieceEtInvariantsSalarie() {
        Exploitation exp = new Exploitation("81234567800019", "GAEC", FormeJuridique.GAEC, "Adresse", LocalDate.now(), 5);
        Agriculteur resp = new Agriculteur("Peyrat", "Jean", "0600000001", "j@cuma.fr", exp);
        Categorie cat = new Categorie("Tracteur", UniteFacturation.HEURE, false);
        Automoteur tra = new Automoteur("TRA-01", "Tracteur", "JD", "6155R", LocalDate.now(),
                new BigDecimal("120000"), cat, resp, 155, BigDecimal.TEN, null);
        Salarie meca = new Salarie("S03", "Faure", "Kévin", LocalDate.now(),
                PosteSalarie.MECANICIEN_ATELIER, new BigDecimal("28.00"));

        Piece filtre = new Piece("FIL-01", "Filtre huile", new BigDecimal("25.00"), 1);
        Intervention inter = new Intervention("A-2026-091", LocalDate.now(), TypeIntervention.ENTRETIEN_PREVENTIF,
                new BigDecimal("1.5"), "Vidange", tra, meca, null, null);

        assertThrows(IllegalStateException.class, () -> inter.ajouterPiece(filtre, 2));
        inter.ajouterPiece(filtre, 1);
        assertThrows(IllegalArgumentException.class, () -> inter.ajouterPiece(filtre, 1));

        assertThrows(IllegalArgumentException.class, () ->
                new Salarie("S04", "Test", "Jean", LocalDate.now(),
                        PosteSalarie.MECANICIEN_ATELIER, BigDecimal.ZERO));
    }
}
