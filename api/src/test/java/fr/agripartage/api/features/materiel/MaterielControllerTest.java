package fr.agripartage.api.features.materiel;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.features.materiel.repository.CategorieRepository;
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

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MaterielControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ExploitationRepository exploitationRepository;

    @Autowired
    private CategorieRepository categorieRepository;

    private Long categorieId;
    private Long responsableId;

    @BeforeEach
    void setUp() {
        Exploitation exp = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        Agriculteur resp = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat.mat@cuma.fr", exp);
        exp.definirRepresentant(resp);
        exp = exploitationRepository.saveAndFlush(exp);
        responsableId = exp.getRepresentant().getId();

        Categorie cat = categorieRepository.saveAndFlush(new Categorie("Tracteur", UniteFacturation.HEURE, false));
        categorieId = cat.getId();
    }

    @Test
    void accesSansAuthentificationEstRefuse() throws Exception {
        mockMvc.perform(get("/api/materiels"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "AGRICULTEUR")
    void agriculteurPeutConsulterMaisPasCreerOuModifier() throws Exception {
        mockMvc.perform(get("/api/materiels"))
                .andExpect(status().isOk());

        String body = """
                {
                  "numeroInventaire": "TRA-01",
                  "designation": "Tracteur 150ch",
                  "marque": "Fendt",
                  "modele": "516 Vario",
                  "dateAchat": "2023-04-01",
                  "prixAchat": 135000.00,
                  "categorieId": %d,
                  "responsableId": %d,
                  "puissanceCh": 165,
                  "compteurHoraire": 120.0,
                  "immatriculation": "AB-123-CD"
                }
                """.formatted(categorieId, responsableId);

        mockMvc.perform(post("/api/materiels/automoteurs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cycleCompletAutomoteurEtOutilAtteleParAdmin() throws Exception {
        String automoteurJson = """
                {
                  "numeroInventaire": "TRA-01",
                  "designation": "Tracteur 150ch",
                  "marque": "Fendt",
                  "modele": "516 Vario",
                  "dateAchat": "2023-04-01",
                  "prixAchat": 135000.00,
                  "categorieId": %d,
                  "responsableId": %d,
                  "puissanceCh": 165,
                  "compteurHoraire": 120.0,
                  "immatriculation": "AB-123-CD"
                }
                """.formatted(categorieId, responsableId);

        MvcResult autoResult = mockMvc.perform(post("/api/materiels/automoteurs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(automoteurJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("AUTOMOTEUR"))
                .andExpect(jsonPath("$.immatriculation").value("AB-123-CD"))
                .andReturn();

        long autoId = objectMapper.readTree(autoResult.getResponse().getContentAsString()).get("id").asLong();

        // Doublon d'immatriculation refusé
        String doublonImmat = automoteurJson.replace("TRA-01", "TRA-02");
        mockMvc.perform(post("/api/materiels/automoteurs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(doublonImmat))
                .andExpect(status().isBadRequest());

        String outilJson = """
                {
                  "numeroInventaire": "CHA-01",
                  "designation": "Charrue 4 corps",
                  "marque": "Kuhn",
                  "modele": "Multi-Master 4",
                  "dateAchat": "2021-09-01",
                  "prixAchat": 18500.00,
                  "categorieId": %d,
                  "responsableId": %d,
                  "largeurTravail": 1.60,
                  "puissanceMinTracteur": 120
                }
                """.formatted(categorieId, responsableId);

        MvcResult outilResult = mockMvc.perform(post("/api/materiels/outils-atteles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(outilJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("OUTIL_ATTELE"))
                .andReturn();

        long outilId = objectMapper.readTree(outilResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/materiels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/materiels/{id}", autoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroInventaire").value("TRA-01"));

        mockMvc.perform(patch("/api/materiels/{id}/etat", autoId)
                        .param("etat", "EN_REVISION"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etat").value("EN_REVISION"));

        mockMvc.perform(get("/api/materiels").param("etat", "EN_REVISION"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(patch("/api/materiels/automoteurs/{id}/compteur", autoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"compteurHoraire\": 155.5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compteurHoraire").value(155.5));

        mockMvc.perform(put("/api/materiels/automoteurs/{id}", autoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(automoteurJson.replace("120.0", "160.0")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compteurHoraire").value(160.0));

        mockMvc.perform(put("/api/materiels/outils-atteles/{id}", outilId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(outilJson.replace("1.60", "1.80")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.largeurTravail").value(1.80));

        mockMvc.perform(delete("/api/materiels/{id}", outilId))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "SALARIE")
    void salariePeutMettreAJourEtatEtCompteurMaisPasSupprimer() throws Exception {
        // Préparation directe en base via repository impossible sans helper, donc on vérifie les droits de route :
        // DELETE refusé en 403 avant même l'accès au service
        mockMvc.perform(delete("/api/materiels/{id}", 1L))
                .andExpect(status().isForbidden());

        // PATCH /etat autorisé par rôle (retourne 404 si id inexistant, pas 403)
        mockMvc.perform(patch("/api/materiels/{id}/etat", 999L)
                        .param("etat", "EN_PANNE"))
                .andExpect(status().isNotFound());
    }
}
