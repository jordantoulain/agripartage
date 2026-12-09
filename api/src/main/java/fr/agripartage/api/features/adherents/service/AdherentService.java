package fr.agripartage.api.features.adherents.service;

import fr.agripartage.api.features.adherents.dto.*;
import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.adherents.repository.AgriculteurRepository;
import fr.agripartage.api.features.adherents.repository.ExploitationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service de gestion des exploitations adhérentes et de leurs agriculteurs.
 */
@Service
@Transactional
public class AdherentService {

    private final ExploitationRepository exploitationRepository;
    private final AgriculteurRepository agriculteurRepository;

    public AdherentService(
            ExploitationRepository exploitationRepository,
            AgriculteurRepository agriculteurRepository
    ) {
        this.exploitationRepository = exploitationRepository;
        this.agriculteurRepository = agriculteurRepository;
    }

    public ExploitationResponse creerExploitation(ExploitationRequest req) {
        if (exploitationRepository.existsBySiret(req.siret())) {
            throw new IllegalArgumentException("Une exploitation existe déjà avec ce SIRET.");
        }
        if (agriculteurRepository.existsByEmail(req.representantInitial().email())) {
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
                req.representantInitial().email(),
                exploitation
        );
        rep = agriculteurRepository.save(rep);

        exploitation.definirRepresentant(rep);
        return ExploitationResponse.from(exploitationRepository.save(exploitation));
    }

    @Transactional(readOnly = true)
    public List<ExploitationResponse> listerExploitations() {
        return exploitationRepository.findAll().stream()
                .map(ExploitationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExploitationResponse trouverExploitation(Long id) {
        return exploitationRepository.findById(id)
                .map(ExploitationResponse::from)
                .orElseThrow(() -> new EntityNotFoundException("Exploitation introuvable : " + id));
    }

    public AgriculteurResponse ajouterMembre(Long exploitationId, AgriculteurRequest req) {
        if (agriculteurRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Un agriculteur existe déjà avec cet email.");
        }
        Exploitation exploitation = exploitationRepository.findById(exploitationId)
                .orElseThrow(() -> new EntityNotFoundException("Exploitation introuvable : " + exploitationId));

        Agriculteur membre = new Agriculteur(req.nom(), req.prenom(), req.telephone(), req.email(), exploitation);
        return AgriculteurResponse.from(agriculteurRepository.save(membre));
    }

    public ExploitationResponse changerRepresentant(Long exploitationId, Long agriculteurId) {
        Exploitation exploitation = exploitationRepository.findById(exploitationId)
                .orElseThrow(() -> new EntityNotFoundException("Exploitation introuvable : " + exploitationId));
        Agriculteur agriculteur = agriculteurRepository.findById(agriculteurId)
                .orElseThrow(() -> new EntityNotFoundException("Agriculteur introuvable : " + agriculteurId));

        exploitation.definirRepresentant(agriculteur);
        return ExploitationResponse.from(exploitationRepository.save(exploitation));
    }
}
