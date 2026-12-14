package fr.agripartage.api.features.atelier.dto;

import fr.agripartage.api.features.atelier.model.Intervention;
import fr.agripartage.api.model.enums.TypeIntervention;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Représentation API d'une fiche d'intervention d'atelier et de ses pièces consommées.
 *
 * @param id                       identifiant technique
 * @param numero                   numéro de fiche
 * @param dateIntervention         date de réalisation
 * @param type                     type d'intervention
 * @param dureeHeures              temps passé en heures
 * @param description              compte rendu détaillé
 * @param materielId               identifiant du matériel
 * @param materielNumeroInventaire code d'inventaire du matériel
 * @param mecanicienId             identifiant du mécanicien
 * @param mecanicienNomComplet     prénom et nom du mécanicien
 * @param bonOrigineId             identifiant du bon d'origine (si casse)
 * @param montantFranchise         montant HT de la franchise (si casse)
 * @param coutPieces               coût total des pièces consommées
 * @param consommations            liste des pièces consommées
 * @param factureId                identifiant de la facture associée (null si non facturée)
 */
public record InterventionResponse(
        Long id,
        String numero,
        LocalDate dateIntervention,
        TypeIntervention type,
        BigDecimal dureeHeures,
        String description,
        Long materielId,
        String materielNumeroInventaire,
        Long mecanicienId,
        String mecanicienNomComplet,
        Long bonOrigineId,
        BigDecimal montantFranchise,
        BigDecimal coutPieces,
        List<ConsommationPieceResponse> consommations,
        Long factureId
) {

    /**
     * Construit le DTO à partir d'une entité {@link Intervention}.
     *
     * @param i entité intervention
     * @return DTO correspondant
     */
    public static InterventionResponse from(Intervention i) {
        return new InterventionResponse(
                i.getId(),
                i.getNumero(),
                i.getDateIntervention(),
                i.getType(),
                i.getDureeHeures(),
                i.getDescription(),
                i.getMateriel().getId(),
                i.getMateriel().getNumeroInventaire(),
                i.getMecanicien().getId(),
                i.getMecanicien().getPrenom() + " " + i.getMecanicien().getNom(),
                i.getBonOrigine() != null ? i.getBonOrigine().getId() : null,
                i.getMontantFranchise(),
                i.coutPieces(),
                i.getConsommations().stream().map(ConsommationPieceResponse::from).toList(),
                i.getFacture() != null ? i.getFacture().getId() : null
        );
    }
}
