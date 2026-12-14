package fr.agripartage.api.features.adherents.service;

import fr.agripartage.api.features.adherents.dto.*;
import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.AgriculteurRepository;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Service de gestion des exploitations adhérentes et de leurs agriculteurs (RG1-RG3).
 */
@Service
@Transactional
public class AdherentService {

    private final ExploitationRepository exploitationRepository;
    private final AgriculteurRepository agriculteurRepository;
    private final MaterielRepository materielRepository;

    public AdherentService(
            ExploitationRepository exploitationRepository,
            AgriculteurRepository agriculteurRepository,
            MaterielRepository materielRepository
    ) {
        this.exploitationRepository = exploitationRepository;
        this.agriculteurRepository = agriculteurRepository;
        this.materielRepository = materielRepository;
    }

    /**
     * Crée une exploitation adhérente avec son représentant initial (RG1, RG3).
     *
     * @param req données de l'exploitation et du représentant initial
     * @return exploitation créée avec ses membres
     */
    public ExploitationResponse creerExploitation(ExploitationRequest req) {
        if (exploitationRepository.existsBySiret(req.siret())) {
            throw new IllegalArgumentException("Une exploitation existe déjà avec ce SIRET.");
        }
        String emailRepresentant = req.representantInitial().email().trim();
        if (agriculteurRepository.existsByEmail(emailRepresentant)) {
            throw new IllegalArgumentException("Un agriculteur existe déjà avec cet email.");
        }

        Exploitation exploitation = new Exploitation(
                req.siret(), req.raisonSociale(), req.formeJuridique(),
                req.adresse(), req.dateAdhesion(), req.nbPartsSociales()
        );
        exploitation = exploitationRepository.save(exploitation);

        Agriculteur rep = new Agriculteur(
                req.representantInitial().nom(),
                req.representantInitial().prenom(),
                req.representantInitial().telephone(),
                emailRepresentant,
                exploitation
        );
        rep = agriculteurRepository.save(rep);

        exploitation.definirRepresentant(rep);
        return ExploitationResponse.from(exploitationRepository.save(exploitation));
    }

    /**
     * Met à jour les informations d'une exploitation existante (RG1).
     *
     * @param id  identifiant de l'exploitation
     * @param req nouvelles caractéristiques
     * @return exploitation mise à jour
     */
    public ExploitationResponse modifierExploitation(Long id, ExploitationUpdateRequest req) {
        Exploitation exploitation = chargerExploitation(id);
        if (exploitationRepository.existsBySiretAndIdNot(req.siret(), id)) {
            throw new IllegalArgumentException("Une exploitation existe déjà avec ce SIRET.");
        }
        exploitation.mettreAJour(
                req.siret(), req.raisonSociale(), req.formeJuridique(),
                req.adresse(), req.dateAdhesion(), req.nbPartsSociales()
        );
        return ExploitationResponse.from(exploitationRepository.save(exploitation));
    }

    /**
     * Supprime une exploitation et ses membres si aucun membre n'est responsable d'un matériel.
     *
     * @param id identifiant de l'exploitation
     */
    public void supprimerExploitation(Long id) {
        Exploitation exploitation = chargerExploitation(id);
        if (materielRepository.existsByResponsableExploitationId(id)) {
            throw new IllegalStateException(
                    "Impossible de supprimer une exploitation dont un membre est responsable d'un matériel.");
        }
        exploitation.detacherRepresentantPourSuppression();
        exploitationRepository.saveAndFlush(exploitation);
        exploitationRepository.delete(exploitation);
    }

    /**
     * Liste toutes les exploitations adhérentes.
     *
     * @return liste des exploitations
     */
    @Transactional(readOnly = true)
    public List<ExploitationResponse> listerExploitations() {
        return exploitationRepository.findAll().stream()
                .map(ExploitationResponse::from)
                .toList();
    }

    /**
     * Consulte une exploitation par son identifiant.
     *
     * @param id identifiant de l'exploitation
     * @return exploitation correspondante
     */
    @Transactional(readOnly = true)
    public ExploitationResponse trouverExploitation(Long id) {
        return ExploitationResponse.from(chargerExploitation(id));
    }

    /**
     * Liste les agriculteurs membres d'une exploitation.
     *
     * @param exploitationId identifiant de l'exploitation
     * @return liste des membres
     */
    @Transactional(readOnly = true)
    public List<AgriculteurResponse> listerMembres(Long exploitationId) {
        chargerExploitation(exploitationId);
        return agriculteurRepository.findByExploitationId(exploitationId).stream()
                .map(AgriculteurResponse::from)
                .toList();
    }

    /**
     * Ajoute un agriculteur membre à une exploitation (RG2).
     *
     * @param exploitationId identifiant de l'exploitation
     * @param req            données de l'agriculteur
     * @return agriculteur créé
     */
    public AgriculteurResponse ajouterMembre(Long exploitationId, AgriculteurRequest req) {
        String email = req.email().trim();
        if (agriculteurRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Un agriculteur existe déjà avec cet email.");
        }
        Exploitation exploitation = chargerExploitation(exploitationId);

        Agriculteur membre = new Agriculteur(req.nom(), req.prenom(), req.telephone(), email, exploitation);
        return AgriculteurResponse.from(agriculteurRepository.save(membre));
    }

    /**
     * Met à jour les informations d'un agriculteur membre d'une exploitation (RG2).
     *
     * @param exploitationId identifiant de l'exploitation
     * @param agriculteurId  identifiant de l'agriculteur
     * @param req            nouvelles coordonnées
     * @return agriculteur mis à jour
     */
    public AgriculteurResponse modifierMembre(Long exploitationId, Long agriculteurId, AgriculteurRequest req) {
        Exploitation exploitation = chargerExploitation(exploitationId);
        Agriculteur membre = chargerAgriculteurDansExploitation(exploitation, agriculteurId);
        String email = req.email().trim();
        if (agriculteurRepository.existsByEmailAndIdNot(email, agriculteurId)) {
            throw new IllegalArgumentException("Un agriculteur existe déjà avec cet email.");
        }
        membre.mettreAJour(req.nom(), req.prenom(), req.telephone(), email);
        return AgriculteurResponse.from(agriculteurRepository.save(membre));
    }

    /**
     * Supprime un membre non représentant d'une exploitation s'il n'est responsable d'aucun matériel (RG3).
     *
     * @param exploitationId identifiant de l'exploitation
     * @param agriculteurId  identifiant de l'agriculteur à retirer
     */
    public void supprimerMembre(Long exploitationId, Long agriculteurId) {
        Exploitation exploitation = chargerExploitation(exploitationId);
        Agriculteur membre = chargerAgriculteurDansExploitation(exploitation, agriculteurId);
        if (materielRepository.existsByResponsableId(agriculteurId)) {
            throw new IllegalStateException(
                    "Impossible de supprimer un agriculteur responsable d'un matériel.");
        }
        exploitation.retirerMembre(membre);
        agriculteurRepository.delete(membre);
    }

    /**
     * Désigne un nouveau représentant parmi les membres d'une exploitation (RG3).
     *
     * @param exploitationId identifiant de l'exploitation
     * @param agriculteurId  identifiant du nouveau représentant
     * @return exploitation mise à jour
     */
    public ExploitationResponse changerRepresentant(Long exploitationId, Long agriculteurId) {
        Exploitation exploitation = chargerExploitation(exploitationId);
        Agriculteur agriculteur = chargerAgriculteur(agriculteurId);

        exploitation.definirRepresentant(agriculteur);
        return ExploitationResponse.from(exploitationRepository.save(exploitation));
    }

    private Exploitation chargerExploitation(Long id) {
        return exploitationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exploitation introuvable : " + id));
    }

    private Agriculteur chargerAgriculteur(Long id) {
        return agriculteurRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agriculteur introuvable : " + id));
    }

    private Agriculteur chargerAgriculteurDansExploitation(Exploitation exploitation, Long agriculteurId) {
        Agriculteur agriculteur = chargerAgriculteur(agriculteurId);
        Exploitation expMembre = agriculteur.getExploitation();
        if (expMembre == null) {
            throw new IllegalArgumentException("Cet agriculteur n'appartient pas à cette exploitation.");
        }
        boolean memeExploitation = (expMembre.getId() != null && exploitation.getId() != null)
                ? Objects.equals(expMembre.getId(), exploitation.getId())
                : expMembre == exploitation;
        if (!memeExploitation) {
            throw new IllegalArgumentException("Cet agriculteur n'appartient pas à cette exploitation.");
        }
        return agriculteur;
    }
}
