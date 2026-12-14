package fr.agripartage.api.features.bons.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Requête de création ou de mise à jour d'un bon de travail (RG15-RG19).
 *
 * @param numero           numéro unique du bon de travail
 * @param dateUtilisation  date de réalisation du chantier
 * @param quantiteRealisee quantité réalisée dans l'unité de la catégorie (> 0)
 * @param commune          commune où le chantier a eu lieu
 * @param observations     commentaires éventuels
 * @param compteurDepart   relevé compteur horaire départ (obligatoire si automoteur)
 * @param compteurRetour   relevé compteur horaire retour (obligatoire si automoteur)
 * @param materielId       identifiant du matériel utilisé
 * @param utilisateurId    identifiant de l'agriculteur ayant rempli le bon
 * @param reservationId    identifiant de la réservation d'origine (facultatif)
 * @param chauffeurId      identifiant du salarié chauffeur (facultatif)
 * @param heuresChauffeur  heures de conduite du chauffeur (obligatoire si chauffeur renseigné)
 */
public record BonDeTravailRequest(
        @NotBlank @Size(max = 20) String numero,
        @NotNull LocalDate dateUtilisation,
        @NotNull @DecimalMin("0.01") BigDecimal quantiteRealisee,
        @NotBlank @Size(max = 100) String commune,
        @Size(max = 500) String observations,
        BigDecimal compteurDepart,
        BigDecimal compteurRetour,
        @NotNull Long materielId,
        @NotNull Long utilisateurId,
        Long reservationId,
        Long chauffeurId,
        BigDecimal heuresChauffeur
) {
}
