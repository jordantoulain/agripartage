package fr.agripartage.api.features.facturation.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.List;

/**
 * Requête de création d'une facture mensuelle pour une exploitation (RG24-RG28).
 *
 * @param numero                   numéro séquentiel unique au format {@code AAAA-NNNN}
 * @param annee                    année de la période facturée
 * @param mois                     mois de la période facturée (1 à 12)
 * @param dateEmission             date d'émission de la facture
 * @param exploitationId           identifiant de l'exploitation adhérente
 * @param bonIds                   identifiants des bons de travail à rattacher
 * @param franchiseInterventionIds identifiants des interventions de casse avec franchise à rattacher
 */
public record FactureRequest(
        @NotBlank @Pattern(regexp = "\\d{4}-\\d{4}", message = "Format attendu : AAAA-NNNN") String numero,
        @Min(2000) @Max(2100) int annee,
        @Min(1) @Max(12) int mois,
        @NotNull LocalDate dateEmission,
        @NotNull Long exploitationId,
        List<Long> bonIds,
        List<Long> franchiseInterventionIds
) {
}
