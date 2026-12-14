package fr.agripartage.api.features.atelier.dto;

import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.model.enums.PosteSalarie;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Représentation API d'un salarié de la CUMA.
 *
 * @param id                     identifiant technique
 * @param matricule              matricule unique
 * @param nom                    nom de famille
 * @param prenom                 prénom
 * @param dateEmbauche           date d'embauche
 * @param poste                  poste occupé
 * @param tauxHoraireFacturation taux horaire HT de facturation
 */
public record SalarieResponse(
        Long id,
        String matricule,
        String nom,
        String prenom,
        LocalDate dateEmbauche,
        PosteSalarie poste,
        BigDecimal tauxHoraireFacturation
) {

    /**
     * Construit le DTO à partir d'une entité {@link Salarie}.
     *
     * @param s entité salarié
     * @return DTO correspondant
     */
    public static SalarieResponse from(Salarie s) {
        return new SalarieResponse(
                s.getId(),
                s.getMatricule(),
                s.getNom(),
                s.getPrenom(),
                s.getDateEmbauche(),
                s.getPoste(),
                s.getTauxHoraireFacturation()
        );
    }
}
