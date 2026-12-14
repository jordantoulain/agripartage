package fr.agripartage.api.features.materiel;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CategorieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void accesSansAuthentificationEstRefuse() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "AGRICULTEUR")
    void agriculteurPeutConsulterMaisPasCreerCategorie() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk());

        String body = """
                {
                  "libelle": "Moissonneuse",
                  "uniteFacturation": "HECTARE",
                  "avecChauffeurPossible": true
                }
                """;
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/categories/{id}/tarifs/{annee}", 1L, 2026)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tarifHT\": 140.00}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SALARIE")
    void salarieNePeutPasGererCategoriesOuTarifs() throws Exception {
        String body = """
                {
                  "libelle": "Ensileuse",
                  "uniteFacturation": "HECTARE",
                  "avecChauffeurPossible": true
                }
                """;
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/categories/{id}/tarifs/{annee}", 1L, 2026)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tarifHT\": 140.00}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cycleCompletCategorieEtTarifsParAdmin() throws Exception {
        String createJson = """
                {
                  "libelle": "Moissonneuse",
                  "uniteFacturation": "HECTARE",
                  "avecChauffeurPossible": true
                }
                """;
        MvcResult created = mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.libelle").value("Moissonneuse"))
                .andReturn();

        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        String tarifJson = """
                {
                  "annee": 2026,
                  "tarifHT": 138.00
                }
                """;
        mockMvc.perform(post("/api/categories/{id}/tarifs", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tarifJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tarifs[0].annee").value(2026));

        mockMvc.perform(get("/api/categories/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.libelle").value("Moissonneuse"));

        mockMvc.perform(get("/api/categories/{id}/tarifs/{annee}", id, 2026))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tarifHT").value(138.00));

        mockMvc.perform(put("/api/categories/{id}/tarifs/{annee}", id, 2026)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tarifHT\": 145.50}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tarifs[0].tarifHT").value(145.50));

        mockMvc.perform(get("/api/categories/{id}/tarifs/{annee}", id, 2026))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tarifHT").value(145.50));

        mockMvc.perform(get("/api/categories/{id}/tarifs/{annee}", id, 2024))
                .andExpect(status().isConflict());

        String updateJson = """
                {
                  "libelle": "Moissonneuse Batteuse",
                  "uniteFacturation": "HECTARE",
                  "avecChauffeurPossible": true
                }
                """;
        mockMvc.perform(put("/api/categories/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.libelle").value("Moissonneuse Batteuse"));

        mockMvc.perform(delete("/api/categories/{id}", id))
                .andExpect(status().isNoContent());
    }
}
