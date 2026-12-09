package fr.agripartage.api.features.adherents.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Données d'entrée pour créer un agriculteur.
 */
public record AgriculteurRequest(
        @NotBlank @Size(max = 80) String nom,
        @NotBlank @Size(max = 80) String prenom,
        @NotBlank @Size(min = 10, max = 15) String telephone,
        @NotBlank @Email @Size(max = 150) String email
) {
}
