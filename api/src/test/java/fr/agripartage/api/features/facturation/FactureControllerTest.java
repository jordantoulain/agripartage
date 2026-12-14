package fr.agripartage.api.features.facturation;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import fr.agripartage.api.features.atelier.model.Intervention;
import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.features.atelier.repository.InterventionRepository;
import fr.agripartage.api.features.atelier.repository.SalarieRepository;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.bons.repository.BonDeTravailRepository;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.features.materiel.repository.CategorieRepository;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.model.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FactureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ExploitationRepository exploitationRepository;

    @Autowired
    private CategorieRepository categorieRepository;

    @Autowired
    private MaterielRepository materielRepository;

    @Autowired
    private SalarieRepository salarieRepository;

    @Autowired
    private BonDeTravailRepository bonRepository;

    @Autowired
    private InterventionRepository interventionRepository;

    private Long exploitationId;
    private Long bon0405Id;
    private Long bon0412Id;
    private Long casseId;

    @BeforeEach
    void setUp() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat.fac@cuma.fr", gaec);
        Agriculteur alain = new Agriculteur("Peyrat", "Alain", "0600000002", "a.peyrat.fac@cuma.fr", gaec);
        gaec.definirRepresentant(jean);
        gaec = exploitationRepository.saveAndFlush(gaec);
        exploitationId = gaec.getId();

        Categorie catTel = new Categorie("Télescopique", UniteFacturation.HEURE, false);
        catTel.ajouterTarif(2026, new BigDecimal("23.00"));
        catTel = categorieRepository.saveAndFlush(catTel);

        Categorie catMoiss = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        catMoiss.ajouterTarif(2026, new BigDecimal("138.00"));
        catMoiss = categorieRepository.saveAndFlush(catMoiss);

        Automoteur tel02 = materielRepository.saveAndFlush(new Automoteur(
                "TEL-02", "Télescopique Manitou", "Manitou", "MLT 635",
                LocalDate.of(2021, 1, 1), new BigDecimal("65000.00"), catTel, alain,
                130, new BigDecimal("1200.0"), null));
        Automoteur moi01 = materielRepository.saveAndFlush(new Automoteur(
                "MOI-01", "Moissonneuse NH", "New Holland", "CX5.80",
                LocalDate.of(2022, 6, 1), new BigDecimal("180000.00"), catMoiss, jean,
                258, new BigDecimal("2314.5"), null));

        Salarie brousse = salarieRepository.saveAndFlush(new Salarie(
                "S02", "Brousse", "Thomas", LocalDate.of(2019, 1, 1),
                PosteSalarie.CHAUFFEUR_MECANICIEN, new BigDecimal("31.00")));
        Salarie faure = salarieRepository.saveAndFlush(new Salarie(
                "S03", "Faure", "Kévin", LocalDate.of(2020, 1, 1),
                PosteSalarie.MECANICIEN_ATELIER, new BigDecimal("28.00")));

        BonDeTravail b0405 = bonRepository.saveAndFlush(new BonDeTravail(
                "0405", LocalDate.of(2026, 8, 12), new BigDecimal("6.00"), "Saint-Yrieix", null,
                new BigDecimal("1200.0"), new BigDecimal("1206.0"), tel02, alain, null, null, null));
        BonDeTravail b0412 = bonRepository.saveAndFlush(new BonDeTravail(
                "0412", LocalDate.of(2026, 8, 14), new BigDecimal("18.50"), "Coussac-Bonneval", "Courroie abîmée",
                new BigDecimal("2314.5"), new BigDecimal("2323.0"), moi01, jean, null, brousse, new BigDecimal("8.50")));
        bon0405Id = b0405.getId();
        bon0412Id = b0412.getId();

        Intervention casse = interventionRepository.saveAndFlush(new Intervention(
                "A-2026-087", LocalDate.of(2026, 8, 16), TypeIntervention.REPARATION_CASSE,
                new BigDecimal("3.50"), "Remplacement courroie", moi01, faure, b0412, new BigDecimal("150.00")));
        casseId = casse.getId();
    }

    @Test
    void accesSansAuthentificationEstRefuse() throws Exception {
        mockMvc.perform(get("/api/factures")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "AGRICULTEUR")
    void agriculteurPeutConsulterFacturesMaisPasEmettreNiPayer() throws Exception {
        mockMvc.perform(get("/api/factures")).andExpect(status().isOk());

        String factureJson = """
                {
                  "numero": "2026-0214",
                  "annee": 2026,
                  "mois": 8,
                  "dateEmission": "2026-09-05",
                  "exploitationId": %d,
                  "bonIds": [%d],
                  "franchiseInterventionIds": []
                }
                """.formatted(exploitationId, bon0405Id);

        mockMvc.perform(post("/api/factures")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(factureJson))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/factures/verifier-retards")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cycleCompletFacture20260214PaiementEtRetards() throws Exception {
        String factureJson = """
                {
                  "numero": "2026-0214",
                  "annee": 2026,
                  "mois": 8,
                  "dateEmission": "2026-09-05",
                  "exploitationId": %d,
                  "bonIds": [%d, %d],
                  "franchiseInterventionIds": [%d]
                }
                """.formatted(exploitationId, bon0405Id, bon0412Id, casseId);

        MvcResult created = mockMvc.perform(post("/api/factures")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(factureJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numero").value("2026-0214"))
                .andExpect(jsonPath("$.totalHT").value(3104.50))
                .andExpect(jsonPath("$.montantTVA").value(620.90))
                .andExpect(jsonPath("$.totalTTC").value(3725.40))
                .andExpect(jsonPath("$.destinataireNomComplet").value("Jean Peyrat"))
                .andExpect(jsonPath("$.bonIds.length()").value(2))
                .andExpect(jsonPath("$.franchiseInterventionIds[0]").value(casseId))
                .andReturn();

        long factureId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/bons/{id}", bon0405Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.factureId").value(factureId));

        mockMvc.perform(get("/api/interventions/{id}", casseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.factureId").value(factureId));

        // RG24 : doublon sur même exploitation/mois refusé en 409 Conflict
        mockMvc.perform(post("/api/factures")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(factureJson.replace("2026-0214", "2026-0215")))
                .andExpect(status().isConflict());

        // Facture émise en janvier 2025 -> automatiquement EN_RETARD
        String retardJson = """
                {
                  "numero": "2025-0001",
                  "annee": 2025,
                  "mois": 1,
                  "dateEmission": "2025-02-01",
                  "exploitationId": %d,
                  "bonIds": [],
                  "franchiseInterventionIds": []
                }
                """.formatted(exploitationId);

        MvcResult retardRes = mockMvc.perform(post("/api/factures")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(retardJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EN_RETARD"))
                .andReturn();
        long retardId = objectMapper.readTree(retardRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/factures/verifier-retards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.numero == '2025-0001')].statut").value("EN_RETARD"));

        mockMvc.perform(patch("/api/factures/{id}/paiement", factureId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"datePaiement\": \"2026-09-28\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("PAYEE"));

        // Facture payée ne peut pas être supprimée (409)
        mockMvc.perform(delete("/api/factures/{id}", factureId))
                .andExpect(status().isConflict());

        // Facture non payée peut être supprimée (204)
        mockMvc.perform(delete("/api/factures/{id}", retardId))
                .andExpect(status().isNoContent());
    }
}
