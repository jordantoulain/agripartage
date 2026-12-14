package fr.agripartage.api.features.atelier.dto;

import fr.agripartage.api.model.enums.PosteSalarie;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Requête de création ou de mise à jour d'un salarié de la CUMA (RG20).
 *
 * @param matricule              matricule unique interne
 * @param nom                    nom de famille
 * @param prenom                 prénom
 * @param dateEmbauche           date d'embauche
 * @param poste                  poste occupé
 * @param tauxHoraireFacturation taux horaire HT facturé (> 0)
 */
public record SalarieRequest(
        @NotBlank @Size(max = 10) String matricule,
        @NotBlank @Size(max = 80) String nom,
        @NotBlank @Size(max = 80) String prenom,
        @NotNull LocalDate dateEmbauche,
        @NotNull PosteSalarie poste,
        @NotNull @DecimalMin("0.01") BigDecimal tauxHoraireFacturation
) {
}
