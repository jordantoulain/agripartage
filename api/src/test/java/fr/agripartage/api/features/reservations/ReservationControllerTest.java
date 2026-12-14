package fr.agripartage.api.features.reservations;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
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
class ReservationControllerTest {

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

    private Long materielId;
    private Long demandeur1Id;
    private Long demandeur2Id;

    @BeforeEach
    void setUp() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        Agriculteur jPeyrat = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat.res@cuma.fr", gaec);
        gaec.definirRepresentant(jPeyrat);
        gaec = exploitationRepository.saveAndFlush(gaec);
        demandeur1Id = gaec.getRepresentant().getId();

        Exploitation earl = new Exploitation("91234567800011", "EARL Mazaud",
                FormeJuridique.EARL, "Coussac", LocalDate.of(2021, 1, 1), 5);
        Agriculteur pMazaud = new Agriculteur("Mazaud", "Pierre", "0600000002", "p.mazaud.res@cuma.fr", earl);
        earl.definirRepresentant(pMazaud);
        earl = exploitationRepository.saveAndFlush(earl);
        demandeur2Id = earl.getRepresentant().getId();

        Categorie moiss = categorieRepository.saveAndFlush(new Categorie("Moissonneuse", UniteFacturation.HECTARE, true));
        Automoteur moi01 = materielRepository.saveAndFlush(new Automoteur(
                "MOI-01", "Moissonneuse CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 6, 1), new BigDecimal("180000.00"), moiss, gaec.getRepresentant(),
                258, new BigDecimal("2314.5"), "GH-123-AB"
        ));
        materielId = moi01.getId();
    }

    @Test
    void accesSansAuthentificationEstRefuse() throws Exception {
        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "AGRICULTEUR")
    void agriculteurPeutDemanderConfirmerAnnulerMaisPasSupprimerNiVoirAVerifier() throws Exception {
        String body = """
                {
                  "numero": "R-0387",
                  "dateDebut": "2027-08-13T07:00:00",
                  "dateFin": "2027-08-14T20:00:00",
                  "materielId": %d,
                  "demandeurId": %d
                }
                """.formatted(materielId, demandeur1Id);

        MvcResult created = mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("DEMANDEE"))
                .andReturn();

        long resId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/reservations/{id}/confirmer", resId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("CONFIRMEE"));

        mockMvc.perform(get("/api/reservations/a-verifier"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/reservations/{id}", resId))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/reservations/{id}/annuler", resId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("ANNULEE"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cycleCompletAntiChevauchementEtAlertesPanneParAdmin() throws Exception {
        String r1Json = """
                {
                  "numero": "R-0387",
                  "dateDebut": "2027-08-13T07:00:00",
                  "dateFin": "2027-08-14T20:00:00",
                  "materielId": %d,
                  "demandeurId": %d
                }
                """.formatted(materielId, demandeur1Id);

        MvcResult r1Res = mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(r1Json))
                .andExpect(status().isCreated())
                .andReturn();
        long r1Id = objectMapper.readTree(r1Res.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/reservations/{id}/confirmer", r1Id))
                .andExpect(status().isOk());

        // Chevauchement avec R-0387 refusé en 409 Conflict
        String r2Json = """
                {
                  "numero": "R-0388",
                  "dateDebut": "2027-08-14T14:00:00",
                  "dateFin": "2027-08-15T20:00:00",
                  "materielId": %d,
                  "demandeurId": %d
                }
                """.formatted(materielId, demandeur2Id);

        MvcResult r2Res = mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(r2Json))
                .andExpect(status().isCreated())
                .andReturn();
        long r2Id = objectMapper.readTree(r2Res.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/reservations/{id}/confirmer", r2Id))
                .andExpect(status().isConflict());

        // Modification et suppression de R-0388 (toujours DEMANDEE)
        mockMvc.perform(put("/api/reservations/{id}", r2Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(r2Json.replace("2027-08-14T14:00:00", "2027-08-14T21:00:00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dateDebut").value("2027-08-14T21:00:00"));

        mockMvc.perform(delete("/api/reservations/{id}", r2Id))
                .andExpect(status().isNoContent());

        // Passage du matériel EN_PANNE déclenche une alerte sur R-0387
        mockMvc.perform(patch("/api/materiels/{id}/etat", materielId).param("etat", "EN_PANNE"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/reservations/alertes-panne").param("materielId", String.valueOf(materielId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].numero").value("R-0387"));

        // Réservation passée détectée dans /a-verifier
        String pastJson = """
                {
                  "numero": "R-0100",
                  "dateDebut": "2025-08-10T08:00:00",
                  "dateFin": "2025-08-10T18:00:00",
                  "materielId": %d,
                  "demandeurId": %d
                }
                """.formatted(materielId, demandeur1Id);
        // Remettre disponible pour pouvoir confirmer R-0100
        mockMvc.perform(patch("/api/materiels/{id}/etat", materielId).param("etat", "DISPONIBLE"))
                .andExpect(status().isOk());

        MvcResult pastRes = mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pastJson))
                .andExpect(status().isCreated())
                .andReturn();
        long pastId = objectMapper.readTree(pastRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/reservations/{id}/confirmer", pastId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/reservations/a-verifier"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].numero").value("R-0100"));

        mockMvc.perform(get("/api/reservations").param("materielId", String.valueOf(materielId)).param("statut", "CONFIRMEE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
