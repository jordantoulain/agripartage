package fr.agripartage.api.features.adherents;

import com.fasterxml.jackson.databind.JsonNode;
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
class AdherentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void accesSansAuthentificationEstRefuse() throws Exception {
        mockMvc.perform(get("/api/exploitations"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "AGRICULTEUR")
    void agriculteurPeutConsulterMaisPasCreerOuModifierExploitation() throws Exception {
        mockMvc.perform(get("/api/exploitations"))
                .andExpect(status().isOk());

        String createExploitationJson = """
                {
                  "siret": "81234567800019",
                  "raisonSociale": "GAEC des Trois Chênes",
                  "formeJuridique": "GAEC",
                  "adresse": "Saint-Yrieix-la-Perche",
                  "dateAdhesion": "2020-01-15",
                  "nbPartsSociales": 10,
                  "representantInitial": {
                    "nom": "Peyrat",
                    "prenom": "Jean",
                    "telephone": "0600000001",
                    "email": "jean.peyrat.ro@cuma.fr"
                  }
                }
                """;

        mockMvc.perform(post("/api/exploitations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createExploitationJson))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SALARIE")
    void salarieNePeutPasSupprimerExploitation() throws Exception {
        mockMvc.perform(delete("/api/exploitations/{id}", 1L))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cycleCompletExploitationMembresEtRepresentant() throws Exception {
        String createExploitationJson = """
                {
                  "siret": "81234567800019",
                  "raisonSociale": "GAEC des Trois Chênes",
                  "formeJuridique": "GAEC",
                  "adresse": "Saint-Yrieix-la-Perche",
                  "dateAdhesion": "2020-01-15",
                  "nbPartsSociales": 10,
                  "representantInitial": {
                    "nom": "Peyrat",
                    "prenom": "Jean",
                    "telephone": "0600000001",
                    "email": "jean.peyrat.adherent@cuma.fr"
                  }
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/exploitations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createExploitationJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.siret").value("81234567800019"))
                .andExpect(jsonPath("$.membres.length()").value(1))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long exploitationId = createdNode.get("id").asLong();
        long initialRepId = createdNode.get("representantId").asLong();

        String updateExploitationJson = """
                {
                  "siret": "81234567800019",
                  "raisonSociale": "GAEC des Trois Chênes - Modifié",
                  "formeJuridique": "GAEC",
                  "adresse": "Coussac-Bonneval",
                  "dateAdhesion": "2020-01-15",
                  "nbPartsSociales": 12
                }
                """;

        mockMvc.perform(put("/api/exploitations/{id}", exploitationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateExploitationJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nbPartsSociales").value(12));

        String addMemberJson = """
                {
                  "nom": "Dupont",
                  "prenom": "Luc",
                  "telephone": "0600000002",
                  "email": "luc.dupont.adherent@cuma.fr"
                }
                """;

        MvcResult memberResult = mockMvc.perform(post("/api/exploitations/{id}/membres", exploitationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addMemberJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("luc.dupont.adherent@cuma.fr"))
                .andReturn();

        long newMemberId = objectMapper.readTree(memberResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/exploitations/{id}/membres", exploitationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        String updateMemberJson = """
                {
                  "nom": "Dupont",
                  "prenom": "Luc",
                  "telephone": "0600000099",
                  "email": "luc.dupont.modifie@cuma.fr"
                }
                """;

        mockMvc.perform(put("/api/exploitations/{id}/membres/{agriculteurId}", exploitationId, newMemberId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateMemberJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("luc.dupont.modifie@cuma.fr"));

        mockMvc.perform(patch("/api/exploitations/{id}/representant/{agriculteurId}", exploitationId, newMemberId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.representantId").value(newMemberId));

        // Suppression du représentant courant refusée (409)
        mockMvc.perform(delete("/api/exploitations/{id}/membres/{agriculteurId}", exploitationId, newMemberId))
                .andExpect(status().isConflict());

        // Suppression de l'ancien représentant autorisée (204)
        mockMvc.perform(delete("/api/exploitations/{id}/membres/{agriculteurId}", exploitationId, initialRepId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/exploitations/{id}", exploitationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.membres.length()").value(1));

        mockMvc.perform(delete("/api/exploitations/{id}", exploitationId))
                .andExpect(status().isNoContent());
    }
}
