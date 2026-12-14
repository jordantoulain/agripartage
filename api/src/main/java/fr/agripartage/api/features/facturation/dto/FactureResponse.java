package fr.agripartage.api.features.facturation.dto;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.atelier.model.Intervention;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.facturation.model.Facture;
import fr.agripartage.api.model.enums.StatutFacture;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Représentation API d'une facture mensuelle et de ses totaux calculés (RG24-RG28).
 *
 * @param id                        identifiant technique
 * @param numero                    numéro unique ({@code AAAA-NNNN})
 * @param annee                     année facturée
 * @param mois                      mois facturé
 * @param dateEmission              date d'émission
 * @param dateEcheance              date d'échéance ({@code dateEmission + 30 jours})
 * @param statut                    statut comptable ({@code EMISE}, {@code PAYEE}, {@code EN_RETARD})
 * @param datePaiement              date effective de règlement (si payée)
 * @param exploitationId            identifiant de l'exploitation
 * @param exploitationRaisonSociale raison sociale de l'exploitation
 * @param destinataireNomComplet    nom complet du représentant destinataire (RG3)
 * @param totalHT                   somme des bons et franchises
 * @param montantTVA                TVA 20 % arrondie au centime
 * @param totalTTC                  total TTC arrondi au centime
 * @param nombreBons                nombre de bons rattachés
 * @param nombreFranchises          nombre de franchises de casse rattachées
 * @param bonIds                    identifiants des bons rattachés
 * @param franchiseInterventionIds  identifiants des interventions de casse rattachées
 */
public record FactureResponse(
        Long id,
        String numero,
        int annee,
        int mois,
        LocalDate dateEmission,
        LocalDate dateEcheance,
        StatutFacture statut,
        LocalDate datePaiement,
        Long exploitationId,
        String exploitationRaisonSociale,
        String destinataireNomComplet,
        BigDecimal totalHT,
        BigDecimal montantTVA,
        BigDecimal totalTTC,
        int nombreBons,
        int nombreFranchises,
        List<Long> bonIds,
        List<Long> franchiseInterventionIds
) {

    /**
     * Construit le DTO à partir d'une entité {@link Facture}.
     *
     * @param f entité facture
     * @return DTO correspondant
     */
    public static FactureResponse from(Facture f) {
        Agriculteur rep = f.getExploitation().getRepresentant();
        String destinataire = rep != null ? rep.getPrenom() + " " + rep.getNom() : null;
        return new FactureResponse(
                f.getId(),
                f.getNumero(),
                f.getAnnee(),
                f.getMois(),
                f.getDateEmission(),
                f.dateEcheance(),
                f.getStatut(),
                f.getDatePaiement(),
                f.getExploitation().getId(),
                f.getExploitation().getRaisonSociale(),
                destinataire,
                f.totalHT(),
                f.montantTVA(),
                f.totalTTC(),
                f.getBons().size(),
                f.getFranchises().size(),
                f.getBons().stream().map(BonDeTravail::getId).toList(),
                f.getFranchises().stream().map(Intervention::getId).toList()
        );
    }
}
