package fr.agripartage.api.features.atelier.service;

import fr.agripartage.api.features.atelier.dto.*;
import fr.agripartage.api.features.atelier.model.Intervention;
import fr.agripartage.api.features.atelier.model.Piece;
import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.features.atelier.repository.InterventionRepository;
import fr.agripartage.api.features.atelier.repository.PieceRepository;
import fr.agripartage.api.features.atelier.repository.SalarieRepository;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.bons.repository.BonDeTravailRepository;
import fr.agripartage.api.features.materiel.model.Materiel;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service applicatif gérant les salariés, le stock de pièces et les fiches d'intervention d'atelier (RG20-RG23).
 */
@Service
@Transactional
public class AtelierService {

    private final SalarieRepository salarieRepository;
    private final PieceRepository pieceRepository;
    private final InterventionRepository interventionRepository;
    private final MaterielRepository materielRepository;
    private final BonDeTravailRepository bonRepository;

    public AtelierService(
            SalarieRepository salarieRepository,
            PieceRepository pieceRepository,
            InterventionRepository interventionRepository,
            MaterielRepository materielRepository,
            BonDeTravailRepository bonRepository
    ) {
        this.salarieRepository = salarieRepository;
        this.pieceRepository = pieceRepository;
        this.interventionRepository = interventionRepository;
        this.materielRepository = materielRepository;
        this.bonRepository = bonRepository;
    }

    /**
     * Crée un salarié de la CUMA (RG20).
     *
     * @param req données du salarié
     * @return salarié créé
     */
    public SalarieResponse creerSalarie(SalarieRequest req) {
        String matricule = req.matricule().trim();
        if (salarieRepository.existsByMatricule(matricule)) {
            throw new IllegalArgumentException("Matricule déjà utilisé : " + matricule);
        }
        Salarie salarie = new Salarie(
                matricule, req.nom(), req.prenom(), req.dateEmbauche(),
                req.poste(), req.tauxHoraireFacturation()
        );
        return SalarieResponse.from(salarieRepository.save(salarie));
    }

    /**
     * Met à jour les informations d'un salarié.
     *
     * @param id  identifiant du salarié
     * @param req nouvelles données
     * @return salarié mis à jour
     */
    public SalarieResponse modifierSalarie(Long id, SalarieRequest req) {
        Salarie salarie = chargerSalarie(id);
        String matricule = req.matricule().trim();
        if (salarieRepository.existsByMatriculeAndIdNot(matricule, id)) {
            throw new IllegalArgumentException("Matricule déjà utilisé : " + matricule);
        }
        salarie.mettreAJour(
                matricule, req.nom(), req.prenom(), req.dateEmbauche(),
                req.poste(), req.tauxHoraireFacturation()
        );
        return SalarieResponse.from(salarieRepository.save(salarie));
    }

    /**
     * Supprime un salarié s'il n'est référencé par aucune intervention ni aucun bon de travail.
     *
     * @param id identifiant du salarié
     */
    public void supprimerSalarie(Long id) {
        Salarie salarie = chargerSalarie(id);
        if (interventionRepository.existsByMecanicienId(id) || bonRepository.existsByChauffeurId(id)) {
            throw new IllegalStateException("Impossible de supprimer un salarié lié à des bons ou interventions.");
        }
        salarieRepository.delete(salarie);
    }

    /**
     * Liste tous les salariés.
     *
     * @return liste des salariés
     */
    @Transactional(readOnly = true)
    public List<SalarieResponse> listerSalaries() {
        return salarieRepository.findAll().stream()
                .map(SalarieResponse::from)
                .toList();
    }

    /**
     * Consulte un salarié par son identifiant.
     *
     * @param id identifiant du salarié
     * @return salarié trouvé
     */
    @Transactional(readOnly = true)
    public SalarieResponse trouverSalarie(Long id) {
        return SalarieResponse.from(chargerSalarie(id));
    }

    /**
     * Enregistre une nouvelle pièce détachée dans le stock de l'atelier (RG23).
     *
     * @param req données de la pièce
     * @return pièce créée
     */
    public PieceResponse creerPiece(PieceRequest req) {
        String ref = req.referenceFournisseur().trim();
        if (pieceRepository.existsByReferenceFournisseur(ref)) {
            throw new IllegalArgumentException("Référence déjà existante : " + ref);
        }
        Piece piece = new Piece(ref, req.libelle(), req.prixUnitaire(), req.quantiteStock());
        return PieceResponse.from(pieceRepository.save(piece));
    }

    /**
     * Met à jour les caractéristiques et le stock d'une pièce détachée.
     *
     * @param id  identifiant de la pièce
     * @param req nouvelles données
     * @return pièce mise à jour
     */
    public PieceResponse modifierPiece(Long id, PieceRequest req) {
        Piece piece = chargerPiece(id);
        String ref = req.referenceFournisseur().trim();
        if (pieceRepository.existsByReferenceFournisseurAndIdNot(ref, id)) {
            throw new IllegalArgumentException("Référence déjà existante : " + ref);
        }
        piece.mettreAJour(ref, req.libelle(), req.prixUnitaire(), req.quantiteStock());
        return PieceResponse.from(pieceRepository.save(piece));
    }

    /**
     * Supprime une pièce détachée si elle n'a jamais été consommée sur une intervention.
     *
     * @param id identifiant de la pièce
     */
    public void supprimerPiece(Long id) {
        Piece piece = chargerPiece(id);
        if (interventionRepository.existsByConsommationsPieceId(id)) {
            throw new IllegalStateException("Impossible de supprimer une pièce déjà utilisée dans une intervention.");
        }
        pieceRepository.delete(piece);
    }

    /**
     * Liste les pièces en stock.
     *
     * @return liste des pièces
     */
    @Transactional(readOnly = true)
    public List<PieceResponse> listerPieces() {
        return pieceRepository.findAll().stream()
                .map(PieceResponse::from)
                .toList();
    }

    /**
     * Consulte une pièce par son identifiant.
     *
     * @param id identifiant de la pièce
     * @return pièce trouvée
     */
    @Transactional(readOnly = true)
    public PieceResponse trouverPiece(Long id) {
        return PieceResponse.from(chargerPiece(id));
    }

    /**
     * Crée une fiche d'intervention d'atelier (RG21, RG22).
     *
     * @param req données de la fiche
     * @return intervention créée
     */
    public InterventionResponse creerIntervention(InterventionRequest req) {
        String numero = req.numero().trim();
        if (interventionRepository.existsByNumero(numero)) {
            throw new IllegalArgumentException("Numéro d'intervention déjà utilisé : " + numero);
        }
        Materiel materiel = chargerMateriel(req.materielId());
        Salarie mecanicien = chargerSalarie(req.mecanicienId());
        BonDeTravail bonOrigine = chargerBonOptionnel(req.bonOrigineId());

        Intervention intervention = new Intervention(
                numero, req.dateIntervention(), req.type(), req.dureeHeures(),
                req.description(), materiel, mecanicien, bonOrigine, req.montantFranchise()
        );
        return InterventionResponse.from(interventionRepository.save(intervention));
    }

    /**
     * Met à jour les informations d'une fiche d'intervention.
     *
     * @param id  identifiant de l'intervention
     * @param req nouvelles données
     * @return intervention mise à jour
     */
    public InterventionResponse modifierIntervention(Long id, InterventionRequest req) {
        Intervention intervention = chargerIntervention(id);
        String numero = req.numero().trim();
        if (interventionRepository.existsByNumeroAndIdNot(numero, id)) {
            throw new IllegalArgumentException("Numéro d'intervention déjà utilisé : " + numero);
        }
        Materiel materiel = chargerMateriel(req.materielId());
        Salarie mecanicien = chargerSalarie(req.mecanicienId());
        BonDeTravail bonOrigine = chargerBonOptionnel(req.bonOrigineId());

        intervention.mettreAJour(
                numero, req.dateIntervention(), req.type(), req.dureeHeures(),
                req.description(), materiel, mecanicien, bonOrigine, req.montantFranchise()
        );
        return InterventionResponse.from(interventionRepository.save(intervention));
    }

    /**
     * Enregistre la consommation d'une pièce sur une intervention, décrémente son stock et fige son prix (RG23).
     *
     * @param interventionId identifiant de l'intervention
     * @param req            pièce et quantité consommée
     * @return intervention mise à jour
     */
    public InterventionResponse consommerPiece(Long interventionId, ConsommationPieceRequest req) {
        Intervention intervention = chargerIntervention(interventionId);
        Piece piece = chargerPiece(req.pieceId());

        intervention.ajouterPiece(piece, req.quantite());
        pieceRepository.save(piece);
        return InterventionResponse.from(interventionRepository.save(intervention));
    }

    /**
     * Supprime une fiche d'intervention.
     *
     * @param id identifiant de l'intervention
     */
    public void supprimerIntervention(Long id) {
        Intervention intervention = chargerIntervention(id);
        if (intervention.getFacture() != null) {
            throw new IllegalStateException("Impossible de supprimer une intervention dont la franchise est déjà facturée.");
        }
        interventionRepository.delete(intervention);
    }

    /**
     * Liste les fiches d'intervention, avec filtre optionnel sur un matériel.
     *
     * @param materielId filtre optionnel sur l'identifiant du matériel
     * @return liste des interventions
     */
    @Transactional(readOnly = true)
    public List<InterventionResponse> listerInterventions(Long materielId) {
        List<Intervention> interventions = (materielId != null)
                ? interventionRepository.findByMaterielIdOrderByDateInterventionDesc(materielId)
                : interventionRepository.findAll(Sort.by(Sort.Direction.DESC, "dateIntervention"));
        return interventions.stream()
                .map(InterventionResponse::from)
                .toList();
    }

    /**
     * Consulte une fiche d'intervention par son identifiant.
     *
     * @param id identifiant de l'intervention
     * @return intervention trouvée
     */
    @Transactional(readOnly = true)
    public InterventionResponse trouverIntervention(Long id) {
        return InterventionResponse.from(chargerIntervention(id));
    }

    private Salarie chargerSalarie(Long id) {
        return salarieRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Salarié introuvable : " + id));
    }

    private Piece chargerPiece(Long id) {
        return pieceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pièce introuvable : " + id));
    }

    private Intervention chargerIntervention(Long id) {
        return interventionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Intervention introuvable : " + id));
    }

    private Materiel chargerMateriel(Long id) {
        return materielRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Matériel introuvable : " + id));
    }

    private BonDeTravail chargerBonOptionnel(Long bonOrigineId) {
        if (bonOrigineId == null) {
            return null;
        }
        return bonRepository.findById(bonOrigineId)
                .orElseThrow(() -> new EntityNotFoundException("Bon de travail introuvable : " + bonOrigineId));
    }
}
