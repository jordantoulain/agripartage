package fr.agripartage.api.features.bons.dto;

import fr.agripartage.api.features.bons.model.BonDeTravail;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Représentation API d'un bon de travail et de son montant HT calculé (RG15-RG19, RG28).
 *
 * @param id                        identifiant technique
 * @param numero                    numéro unique du bon
 * @param dateUtilisation           date d'utilisation réelle
 * @param quantiteRealisee          quantité réalisée
 * @param commune                   commune du chantier
 * @param observations              observations éventuelles
 * @param compteurDepart            compteur départ (automoteur)
 * @param compteurRetour            compteur retour (automoteur)
 * @param heuresChauffeur           heures de conduite facturées (si chauffeur)
 * @param tauxHoraireChauffeur      taux horaire figé du chauffeur (si chauffeur)
 * @param montantHT                 montant hors taxes total du bon
 * @param materielId                identifiant du matériel
 * @param materielNumeroInventaire  numéro d'inventaire du matériel
 * @param utilisateurId             identifiant de l'agriculteur utilisateur
 * @param exploitationId            identifiant de l'exploitation imputée (RG16)
 * @param exploitationRaisonSociale raison sociale de l'exploitation imputée
 * @param reservationId             identifiant de la réservation d'origine (le cas échéant)
 * @param chauffeurId               identifiant du chauffeur salarié (le cas échéant)
 * @param chauffeurNomComplet       prénom et nom du chauffeur salarié (le cas échéant)
 * @param factureId                 identifiant de la facture associée (null si non encore facturé)
 */
public record BonDeTravailResponse(
        Long id,
        String numero,
        LocalDate dateUtilisation,
        BigDecimal quantiteRealisee,
        String commune,
        String observations,
        BigDecimal compteurDepart,
        BigDecimal compteurRetour,
        BigDecimal heuresChauffeur,
        BigDecimal tauxHoraireChauffeur,
        BigDecimal montantHT,
        Long materielId,
        String materielNumeroInventaire,
        Long utilisateurId,
        Long exploitationId,
        String exploitationRaisonSociale,
        Long reservationId,
        Long chauffeurId,
        String chauffeurNomComplet,
        Long factureId
) {

    /**
     * Construit le DTO à partir d'une entité {@link BonDeTravail}.
     *
     * @param b entité bon de travail
     * @return DTO correspondant
     */
    public static BonDeTravailResponse from(BonDeTravail b) {
        String chauffeurNom = b.getChauffeur() != null
                ? b.getChauffeur().getPrenom() + " " + b.getChauffeur().getNom()
                : null;
        return new BonDeTravailResponse(
                b.getId(),
                b.getNumero(),
                b.getDateUtilisation(),
                b.getQuantiteRealisee(),
                b.getCommune(),
                b.getObservations(),
                b.getCompteurDepart(),
                b.getCompteurRetour(),
                b.getHeuresChauffeur(),
                b.getTauxHoraireChauffeur(),
                b.montantHT(),
                b.getMateriel().getId(),
                b.getMateriel().getNumeroInventaire(),
                b.getUtilisateur().getId(),
                b.getExploitation().getId(),
                b.getExploitation().getRaisonSociale(),
                b.getReservation() != null ? b.getReservation().getId() : null,
                b.getChauffeur() != null ? b.getChauffeur().getId() : null,
                chauffeurNom,
                b.getFacture() != null ? b.getFacture().getId() : null
        );
    }
}
