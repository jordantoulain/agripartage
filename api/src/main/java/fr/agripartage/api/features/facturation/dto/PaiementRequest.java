package fr.agripartage.api.features.facturation.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Requête d'enregistrement du règlement d'une facture (RG25).
 *
 * @param datePaiement date effective du paiement
 */
public record PaiementRequest(@NotNull LocalDate datePaiement) {
}
