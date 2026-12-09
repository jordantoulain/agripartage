package fr.agripartage.api.common.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new FakeController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void retourne400SurIllegalArgumentException() throws Exception {
        mockMvc.perform(get("/test/bad-request"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Quantité invalide"));
    }

    @Test
    void retourne409SurIllegalStateException() throws Exception {
        mockMvc.perform(get("/test/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Réservation déjà annulée"));
    }

    @Test
    void retourne404SurEntityNotFoundException() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Matériel introuvable"));
    }

    @Test
    void retourne400AvecDetailsSurValidation() throws Exception {
        mockMvc.perform(post("/test/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Données invalides"))
                .andExpect(jsonPath("$.details.nom").value("Le nom est obligatoire"));
    }

    record FakePayload(@NotBlank(message = "Le nom est obligatoire") String nom) {
    }

    @RestController
    static class FakeController {
        @GetMapping("/test/bad-request")
        void badRequest() {
            throw new IllegalArgumentException("Quantité invalide");
        }

        @GetMapping("/test/conflict")
        void conflict() {
            throw new IllegalStateException("Réservation déjà annulée");
        }

        @GetMapping("/test/not-found")
        void notFound() {
            throw new EntityNotFoundException("Matériel introuvable");
        }

        @PostMapping("/test/validate")
        void validate(@Valid @RequestBody FakePayload payload) {
        }
    }
}
