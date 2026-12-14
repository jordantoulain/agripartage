package fr.agripartage.api.features.facturation.service;

import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import fr.agripartage.api.features.atelier.model.Intervention;
import fr.agripartage.api.features.atelier.repository.InterventionRepository;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.bons.repository.BonDeTravailRepository;
import fr.agripartage.api.features.facturation.dto.FactureRequest;
import fr.agripartage.api.features.facturation.dto.FactureResponse;
import fr.agripartage.api.features.facturation.dto.PaiementRequest;
import fr.agripartage.api.features.facturation.model.Facture;
import fr.agripartage.api.features.facturation.repository.FactureRepository;
import fr.agripartage.api.model.enums.StatutFacture;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Service applicatif gérant l'émission, le contrôle des retards et le règlement des factures mensuelles (RG24-RG28).
 */
@Service
@Transactional
public class FactureService {

    private final FactureRepository factureRepository;
    private final ExploitationRepository exploitationRepository;
    private final BonDeTravailRepository bonRepository;
    private final InterventionRepository interventionRepository;

    public FactureService(
            FactureRepository factureRepository,
            ExploitationRepository exploitationRepository,
            BonDeTravailRepository bonRepository,
            InterventionRepository interventionRepository
    ) {
        this.factureRepository = factureRepository;
        this.exploitationRepository = exploitationRepository;
        this.bonRepository = bonRepository;
        this.interventionRepository = interventionRepository;
    }

    /**
     * Génère une facture mensuelle pour une exploitation avec ses bons et franchises éventuelles (RG24, RG26-RG28).
     *
     * @param req paramètres de la facture
     * @return facture générée
     */
    public FactureResponse creer(FactureRequest req) {
        String numero = req.numero().trim();
        if (factureRepository.existsByNumero(numero)) {
            throw new IllegalArgumentException("Numéro de facture déjà utilisé : " + numero);
        }
        if (factureRepository.existsByExploitationIdAndAnneeAndMois(req.exploitationId(), req.annee(), req.mois())) {
            throw new IllegalStateException("Une facture existe déjà pour cette exploitation sur ce mois.");
        }
        Exploitation exploitation = exploitationRepository.findById(req.exploitationId())
                .orElseThrow(() -> new EntityNotFoundException("Exploitation introuvable : " + req.exploitationId()));

        Facture facture = new Facture(numero, req.annee(), req.mois(), req.dateEmission(), exploitation);

        if (req.bonIds() != null) {
            for (Long bonId : req.bonIds()) {
                BonDeTravail bon = bonRepository.findById(bonId)
                        .orElseThrow(() -> new EntityNotFoundException("Bon introuvable : " + bonId));
                facture.ajouterBon(bon);
            }
        }
        if (req.franchiseInterventionIds() != null) {
            for (Long interId : req.franchiseInterventionIds()) {
                Intervention inter = interventionRepository.findById(interId)
                        .orElseThrow(() -> new EntityNotFoundException("Intervention introuvable : " + interId));
                facture.ajouterFranchise(inter);
            }
        }
        facture.verifierRetard(LocalDate.now());
        return FactureResponse.from(factureRepository.save(facture));
    }

    /**
     * Enregistre le paiement d'une facture (RG25).
     *
     * @param id  identifiant de la facture
     * @param req date de règlement
     * @return facture mise à jour au statut {@code PAYEE}
     */
    public FactureResponse enregistrerPaiement(Long id, PaiementRequest req) {
        Facture facture = chargerFacture(id);
        facture.marquerPayee(req.datePaiement());
        return FactureResponse.from(factureRepository.save(facture));
    }

    /**
     * Contrôle toutes les factures émises et passe en {@code EN_RETARD} celles dont l'échéance est dépassée (RG25).
     *
     * @return liste des factures passées ou actuellement en retard
     */
    public List<FactureResponse> verifierRetards() {
        LocalDate aujourdhui = LocalDate.now();
        List<Facture> emises = factureRepository.findByStatutOrderByDateEmissionDesc(StatutFacture.EMISE);
        emises.forEach(f -> {
            f.verifierRetard(aujourdhui);
            if (f.getStatut() == StatutFacture.EN_RETARD) {
                factureRepository.save(f);
            }
        });
        return factureRepository.findByStatutOrderByDateEmissionDesc(StatutFacture.EN_RETARD).stream()
                .map(FactureResponse::from)
                .toList();
    }

    /**
     * Supprime une facture non payée en détachant préalablement ses bons et franchises.
     *
     * @param id identifiant de la facture
     */
    public void supprimer(Long id) {
        Facture facture = chargerFacture(id);
        if (facture.getStatut() == StatutFacture.PAYEE) {
            throw new IllegalStateException("Impossible de supprimer une facture déjà payée.");
        }
        facture.detacherElementsPourSuppression();
        factureRepository.delete(facture);
    }

    /**
     * Liste les factures avec filtres optionnels par exploitation et statut, en actualisant les retards (RG25).
     *
     * @param exploitationId filtre optionnel sur l'exploitation
     * @param statut         filtre optionnel sur le statut
     * @return liste des factures
     */
    public List<FactureResponse> lister(Long exploitationId, StatutFacture statut) {
        actualiserRetards();
        List<Facture> factures;
        if (exploitationId != null) {
            factures = factureRepository.findByExploitationIdOrderByAnneeDescMoisDesc(exploitationId);
            if (statut != null) {
                factures = factures.stream().filter(f -> f.getStatut() == statut).toList();
            }
        } else if (statut != null) {
            factures = factureRepository.findByStatutOrderByDateEmissionDesc(statut);
        } else {
            factures = factureRepository.findAll(
                    Sort.by(Sort.Direction.DESC, "annee").and(Sort.by(Sort.Direction.DESC, "mois"))
            );
        }
        return factures.stream()
                .map(FactureResponse::from)
                .toList();
    }

    /**
     * Consulte une facture par son identifiant en actualisant son statut de retard si nécessaire (RG25).
     *
     * @param id identifiant de la facture
     * @return facture correspondante
     */
    public FactureResponse trouver(Long id) {
        Facture facture = chargerFacture(id);
        StatutFacture avant = facture.getStatut();
        facture.verifierRetard(LocalDate.now());
        if (facture.getStatut() != avant) {
            factureRepository.save(facture);
        }
        return FactureResponse.from(facture);
    }

    private void actualiserRetards() {
        LocalDate aujourdhui = LocalDate.now();
        factureRepository.findByStatutOrderByDateEmissionDesc(StatutFacture.EMISE).forEach(f -> {
            f.verifierRetard(aujourdhui);
            if (f.getStatut() == StatutFacture.EN_RETARD) {
                factureRepository.save(f);
            }
        });
    }

    private Facture chargerFacture(Long id) {
        return factureRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Facture introuvable : " + id));
    }
}
