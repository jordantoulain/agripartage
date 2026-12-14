package fr.agripartage.api.features.reservations.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Requête de création ou de modification d'une demande de réservation (RG11).
 *
 * @param numero      identifiant métier unique de la réservation (ex. {@code R-0387})
 * @param dateDebut   date et heure de début souhaitée
 * @param dateFin     date et heure de fin prévue (strictement postérieure à {@code dateDebut})
 * @param materielId  identifiant du matériel réservé
 * @param demandeurId identifiant de l'agriculteur demandeur
 */
public record ReservationRequest(
        @NotBlank @Size(max = 20) String numero,
        @NotNull LocalDateTime dateDebut,
        @NotNull LocalDateTime dateFin,
        @NotNull Long materielId,
        @NotNull Long demandeurId
) {
}
