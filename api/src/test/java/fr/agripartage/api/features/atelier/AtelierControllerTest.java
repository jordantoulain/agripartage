package fr.agripartage.api.features.atelier;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.bons.repository.BonDeTravailRepository;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.features.materiel.repository.CategorieRepository;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.model.enums.FormeJuridique;
import fr.agripartage.api.model.enums.UniteFacturation;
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
class AtelierControllerTest {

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
    private BonDeTravailRepository bonRepository;

    private Long materielId;
    private Long bonId;

    @BeforeEach
    void setUp() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat.at@cuma.fr", gaec);
        gaec.definirRepresentant(jean);
        gaec = exploitationRepository.saveAndFlush(gaec);

        Categorie moiss = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        moiss.ajouterTarif(2026, new BigDecimal("138.00"));
        moiss = categorieRepository.saveAndFlush(moiss);

        Automoteur moi01 = materielRepository.saveAndFlush(new Automoteur(
                "MOI-01", "Moissonneuse CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 6, 1), new BigDecimal("180000.00"), moiss, gaec.getRepresentant(),
                258, new BigDecimal("2314.5"), "GH-123-AB"
        ));
        materielId = moi01.getId();

        BonDeTravail bon = bonRepository.saveAndFlush(new BonDeTravail(
                "0412", LocalDate.of(2026, 8, 14), new BigDecimal("18.50"), "Coussac-Bonneval",
                "Bruit au batteur", new BigDecimal("2314.5"), new BigDecimal("2323.0"),
                moi01, gaec.getRepresentant(), null, null, null
        ));
        bonId = bon.getId();
    }

    @Test
    void accesSansAuthentificationEstRefuse() throws Exception {
        mockMvc.perform(get("/api/salaries")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/pieces")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/interventions")).andExpect(status().isForbidden());
    }

    private static final String VALID_SALARIE_JSON = """
            {
              "matricule": "S99",
              "nom": "Test",
              "prenom": "Luc",
              "dateEmbauche": "2020-01-15",
              "poste": "MECANICIEN_ATELIER",
              "tauxHoraireFacturation": 28.00
            }
            """;

    @Test
    @WithMockUser(roles = "AGRICULTEUR")
    void agriculteurPeutConsulterSalariesEtInterventionsMaisPasPiecesNiEcrire() throws Exception {
        mockMvc.perform(get("/api/salaries")).andExpect(status().isOk());
        mockMvc.perform(get("/api/interventions")).andExpect(status().isOk());
        mockMvc.perform(get("/api/pieces")).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/salaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_SALARIE_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SALARIE")
    void salariePeutGererPiecesEtInterventionsMaisPasCreerSalarieNiSupprimer() throws Exception {
        String pieceJson = """
                {
                  "referenceFournisseur": "GR-400",
                  "libelle": "Cartouche de graisse",
                  "prixUnitaire": 4.90,
                  "quantiteStock": 10
                }
                """;
        mockMvc.perform(post("/api/pieces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pieceJson))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/interventions/{id}", 1L))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/salaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_SALARIE_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cycleCompletAtelierEtCoutEntretienMateriel() throws Exception {
        String salarieJson = """
                {
                  "matricule": "S03",
                  "nom": "Faure",
                  "prenom": "Kévin",
                  "dateEmbauche": "2020-01-15",
                  "poste": "MECANICIEN_ATELIER",
                  "tauxHoraireFacturation": 28.00
                }
                """;
        MvcResult salRes = mockMvc.perform(post("/api/salaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(salarieJson))
                .andExpect(status().isCreated())
                .andReturn();
        long salarieId = objectMapper.readTree(salRes.getResponse().getContentAsString()).get("id").asLong();

        String courroieJson = """
                {
                  "referenceFournisseur": "84455012",
                  "libelle": "Courroie entraînement batteur",
                  "prixUnitaire": 186.40,
                  "quantiteStock": 3
                }
                """;
        MvcResult courroieRes = mockMvc.perform(post("/api/pieces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courroieJson))
                .andExpect(status().isCreated())
                .andReturn();
        long courroieId = objectMapper.readTree(courroieRes.getResponse().getContentAsString()).get("id").asLong();

        String interJson = """
                {
                  "numero": "A-2026-087",
                  "dateIntervention": "2026-08-16",
                  "type": "REPARATION_CASSE",
                  "dureeHeures": 3.50,
                  "description": "Remplacement courroie batteur",
                  "materielId": %d,
                  "mecanicienId": %d,
                  "bonOrigineId": %d,
                  "montantFranchise": 150.00
                }
                """.formatted(materielId, salarieId, bonId);

        MvcResult interRes = mockMvc.perform(post("/api/interventions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(interJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.montantFranchise").value(150.00))
                .andReturn();
        long interId = objectMapper.readTree(interRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/interventions/{id}/pieces", interId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pieceId\": %d, \"quantite\": 1}".formatted(courroieId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coutPieces").value(186.40));

        // Évolution prix catalogue sans impact sur l'intervention passée
        mockMvc.perform(put("/api/pieces/{id}", courroieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courroieJson.replace("186.40", "220.00")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/materiels/{id}/cout-entretien", materielId).param("annee", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coutEntretien").value(186.40));

        mockMvc.perform(get("/api/interventions").param("materielId", String.valueOf(materielId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
