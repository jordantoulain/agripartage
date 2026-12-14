package fr.agripartage.api.features.facturation.repository;

import fr.agripartage.api.features.facturation.model.Facture;
import fr.agripartage.api.model.enums.StatutFacture;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Accès aux données des factures mensuelles.
 */
public interface FactureRepository extends JpaRepository<Facture, Long> {

    /**
     * Vérifie si un numéro de facture existe déjà.
     *
     * @param numero numéro au format {@code AAAA-NNNN}
     * @return vrai si une facture porte déjà ce numéro
     */
    boolean existsByNumero(String numero);

    /**
     * Vérifie si une facture existe déjà pour une exploitation et une période données (RG24).
     *
     * @param exploitationId identifiant de l'exploitation
     * @param annee          année facturée
     * @param mois           mois facturé (1 à 12)
     * @return vrai si une facture existe déjà pour ce triplet
     */
    boolean existsByExploitationIdAndAnneeAndMois(Long exploitationId, int annee, int mois);

    /**
     * Liste les factures d'une exploitation par ordre décroissant d'année et de mois.
     *
     * @param exploitationId identifiant de l'exploitation
     * @return factures de l'exploitation
     */
    List<Facture> findByExploitationIdOrderByAnneeDescMoisDesc(Long exploitationId);

    /**
     * Liste les factures ayant un statut donné.
     *
     * @param statut statut recherché
     * @return factures correspondantes
     */
    List<Facture> findByStatutOrderByDateEmissionDesc(StatutFacture statut);
}
