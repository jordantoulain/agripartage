package fr.agripartage.api.features.bons;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.features.atelier.repository.SalarieRepository;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Categorie;
import fr.agripartage.api.features.materiel.repository.CategorieRepository;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.features.reservations.model.Reservation;
import fr.agripartage.api.features.reservations.repository.ReservationRepository;
import fr.agripartage.api.model.enums.FormeJuridique;
import fr.agripartage.api.model.enums.PosteSalarie;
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
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BonDeTravailControllerTest {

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
    private ReservationRepository reservationRepository;

    @Autowired
    private SalarieRepository salarieRepository;

    private Long exploitationId;
    private Long materielId;
    private Long utilisateurId;
    private Long reservationId;
    private Long chauffeurId;

    @BeforeEach
    void setUp() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes",
                FormeJuridique.GAEC, "Saint-Yrieix", LocalDate.of(2020, 1, 1), 10);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat.bon@cuma.fr", gaec);
        gaec.definirRepresentant(jean);
        gaec = exploitationRepository.saveAndFlush(gaec);
        exploitationId = gaec.getId();
        utilisateurId = gaec.getRepresentant().getId();

        Categorie moiss = new Categorie("Moissonneuse", UniteFacturation.HECTARE, true);
        moiss.ajouterTarif(2026, new BigDecimal("138.00"));
        moiss = categorieRepository.saveAndFlush(moiss);

        Automoteur moi01 = materielRepository.saveAndFlush(new Automoteur(
                "MOI-01", "Moissonneuse CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 6, 1), new BigDecimal("180000.00"), moiss, gaec.getRepresentant(),
                258, new BigDecimal("2314.5"), "GH-123-AB"
        ));
        materielId = moi01.getId();

        Reservation res = new Reservation(
                "R-0387",
                LocalDateTime.of(2026, 8, 13, 7, 0),
                LocalDateTime.of(2026, 8, 14, 20, 0),
                LocalDateTime.of(2026, 8, 1, 9, 0),
                moi01, gaec.getRepresentant()
        );
        res.confirmer(List.of());
        reservationId = reservationRepository.saveAndFlush(res).getId();

        Salarie brousse = salarieRepository.saveAndFlush(new Salarie(
                "S02", "Brousse", "Thomas", LocalDate.of(2019, 4, 1),
                PosteSalarie.CHAUFFEUR_MECANICIEN, new BigDecimal("31.00")
        ));
        chauffeurId = brousse.getId();
    }

    @Test
    void accesSansAuthentificationEstRefuse() throws Exception {
        mockMvc.perform(get("/api/bons"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "AGRICULTEUR")
    void agriculteurPeutSaisirEtConsulterMaisPasModifierOuSupprimer() throws Exception {
        String body = """
                {
                  "numero": "0412",
                  "dateUtilisation": "2026-08-14",
                  "quantiteRealisee": 18.50,
                  "commune": "Coussac-Bonneval",
                  "observations": "RAS",
                  "compteurDepart": 2314.5,
                  "compteurRetour": 2323.0,
                  "materielId": %d,
                  "utilisateurId": %d,
                  "reservationId": %d,
                  "chauffeurId": %d,
                  "heuresChauffeur": 8.50
                }
                """.formatted(materielId, utilisateurId, reservationId, chauffeurId);

        MvcResult created = mockMvc.perform(post("/api/bons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.montantHT").value(2816.50))
                .andExpect(jsonPath("$.exploitationId").value(exploitationId))
                .andReturn();

        long bonId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/bons/{id}", bonId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/bons/{id}", bonId))
                .andExpect(status().isForbidden());

        // RG14 : impossible d'annuler une réservation liée à un bon de travail (409)
        mockMvc.perform(patch("/api/reservations/{id}/annuler", reservationId))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cycleCompletBonDeTravailFiltrageEtCompteurParAdmin() throws Exception {
        String body = """
                {
                  "numero": "0412",
                  "dateUtilisation": "2026-08-14",
                  "quantiteRealisee": 18.50,
                  "commune": "Coussac-Bonneval",
                  "observations": "Bruit au batteur",
                  "compteurDepart": 2314.5,
                  "compteurRetour": 2323.0,
                  "materielId": %d,
                  "utilisateurId": %d,
                  "reservationId": %d,
                  "chauffeurId": %d,
                  "heuresChauffeur": 8.50
                }
                """.formatted(materielId, utilisateurId, reservationId, chauffeurId);

        MvcResult res = mockMvc.perform(post("/api/bons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.montantHT").value(2816.50))
                .andReturn();

        long bonId = objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();

        // Compteur horaire de l'automoteur mis à jour automatiquement
        Automoteur updatedAuto = (Automoteur) materielRepository.findById(materielId).orElseThrow();
        assertEquals(new BigDecimal("2323.0"), updatedAuto.getCompteurHoraire());

        // Anomalie #7 : la réservation R-0387 a maintenant un bon, donc elle n'apparaît plus dans /a-verifier
        mockMvc.perform(get("/api/reservations/a-verifier"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/bons/{id}", bonId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value("0412"));

        mockMvc.perform(get("/api/bons")
                        .param("exploitationId", String.valueOf(exploitationId))
                        .param("annee", "2026")
                        .param("mois", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(put("/api/bons/{id}", bonId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.replace("Coussac-Bonneval", "Saint-Yrieix")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.commune").value("Saint-Yrieix"));

        mockMvc.perform(delete("/api/bons/{id}", bonId))
                .andExpect(status().isNoContent());
    }
}
