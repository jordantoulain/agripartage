package fr.agripartage.api.features.reservations.dto;

import fr.agripartage.api.features.reservations.model.Reservation;
import fr.agripartage.api.model.enums.EtatMateriel;
import fr.agripartage.api.model.enums.StatutReservation;

import java.time.LocalDateTime;

/**
 * Représentation API d'une réservation et de son exploitation déduite du demandeur (RG11).
 *
 * @param id                       identifiant technique
 * @param numero                   numéro métier unique
 * @param dateDebut                date et heure de début
 * @param dateFin                  date et heure de fin
 * @param dateDemande              date et heure de dépôt de la demande
 * @param statut                   statut courant ({@code DEMANDEE}, {@code CONFIRMEE}, {@code ANNULEE})
 * @param materielId               identifiant du matériel
 * @param materielNumeroInventaire code d'inventaire du matériel
 * @param materielEtat             état courant du matériel
 * @param demandeurId              identifiant de l'agriculteur demandeur
 * @param exploitationRaisonSociale raison sociale de l'exploitation du demandeur
 */
public record ReservationResponse(
        Long id,
        String numero,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        LocalDateTime dateDemande,
        StatutReservation statut,
        Long materielId,
        String materielNumeroInventaire,
        EtatMateriel materielEtat,
        Long demandeurId,
        String exploitationRaisonSociale
) {

    /**
     * Convertit une entité {@link Reservation} en DTO.
     *
     * @param r entité réservation
     * @return DTO correspondant
     */
    public static ReservationResponse from(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getNumero(),
                r.getDateDebut(),
                r.getDateFin(),
                r.getDateDemande(),
                r.getStatut(),
                r.getMateriel().getId(),
                r.getMateriel().getNumeroInventaire(),
                r.getMateriel().getEtat(),
                r.getDemandeur().getId(),
                r.getDemandeur().getExploitation().getRaisonSociale()
        );
    }
}
