package fr.agripartage.api.features.adherents.controller;

import fr.agripartage.api.features.adherents.dto.*;
import fr.agripartage.api.features.adherents.service.AdherentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST pour la gestion des adhérents (exploitations et agriculteurs) (RG1-RG3).
 */
@RestController
@RequestMapping("/api/exploitations")
@Tag(name = "Adhérents", description = "Gestion des exploitations adhérentes et de leurs agriculteurs")
public class AdherentController {

    private final AdherentService adherentService;

    public AdherentController(AdherentService adherentService) {
        this.adherentService = adherentService;
    }

    /**
     * Liste toutes les exploitations adhérentes.
     *
     * @return liste des exploitations
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Lister toutes les exploitations adhérentes")
    public List<ExploitationResponse> lister() {
        return adherentService.listerExploitations();
    }

    /**
     * Consulte une exploitation par son identifiant.
     *
     * @param id identifiant de l'exploitation
     * @return exploitation correspondante
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Consulter une exploitation par son identifiant")
    public ExploitationResponse consulter(@PathVariable Long id) {
        return adherentService.trouverExploitation(id);
    }

    /**
     * Crée une exploitation avec son représentant initial (rôle ADMIN requis).
     *
     * @param request données de création
     * @return exploitation créée
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer une exploitation avec son représentant initial")
    public ResponseEntity<ExploitationResponse> creer(@Valid @RequestBody ExploitationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adherentService.creerExploitation(request));
    }

    /**
     * Met à jour les informations d'une exploitation (rôle ADMIN requis).
     *
     * @param id      identifiant de l'exploitation
     * @param request nouvelles données
     * @return exploitation mise à jour
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier une exploitation adhérente")
    public ExploitationResponse modifier(
            @PathVariable Long id,
            @Valid @RequestBody ExploitationUpdateRequest request
    ) {
        return adherentService.modifierExploitation(id, request);
    }

    /**
     * Supprime une exploitation adhérente (rôle ADMIN requis).
     *
     * @param id identifiant de l'exploitation
     * @return réponse vide 204
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer une exploitation adhérente")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        adherentService.supprimerExploitation(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Liste les membres d'une exploitation.
     *
     * @param id identifiant de l'exploitation
     * @return liste des agriculteurs membres
     */
    @GetMapping("/{id}/membres")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Lister les membres d'une exploitation")
    public List<AgriculteurResponse> listerMembres(@PathVariable Long id) {
        return adherentService.listerMembres(id);
    }

    /**
     * Ajoute un agriculteur membre à une exploitation (rôle ADMIN requis).
     *
     * @param id      identifiant de l'exploitation
     * @param request données du membre
     * @return agriculteur créé
     */
    @PostMapping("/{id}/membres")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Ajouter un agriculteur membre à une exploitation")
    public ResponseEntity<AgriculteurResponse> ajouterMembre(
            @PathVariable Long id,
            @Valid @RequestBody AgriculteurRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adherentService.ajouterMembre(id, request));
    }

    /**
     * Met à jour les coordonnées d'un membre d'une exploitation (rôle ADMIN requis).
     *
     * @param id            identifiant de l'exploitation
     * @param agriculteurId identifiant du membre
     * @param request       nouvelles coordonnées
     * @return agriculteur mis à jour
     */
    @PutMapping("/{id}/membres/{agriculteurId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier un membre d'une exploitation")
    public AgriculteurResponse modifierMembre(
            @PathVariable Long id,
            @PathVariable Long agriculteurId,
            @Valid @RequestBody AgriculteurRequest request
    ) {
        return adherentService.modifierMembre(id, agriculteurId, request);
    }

    /**
     * Supprime un membre non représentant d'une exploitation (rôle ADMIN requis).
     *
     * @param id            identifiant de l'exploitation
     * @param agriculteurId identifiant du membre
     * @return réponse vide 204
     */
    @DeleteMapping("/{id}/membres/{agriculteurId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Retirer un membre non représentant d'une exploitation")
    public ResponseEntity<Void> supprimerMembre(
            @PathVariable Long id,
            @PathVariable Long agriculteurId
    ) {
        adherentService.supprimerMembre(id, agriculteurId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Désigne le représentant légal d'une exploitation parmi ses membres (rôle ADMIN requis).
     *
     * @param id            identifiant de l'exploitation
     * @param agriculteurId identifiant du membre choisi comme représentant
     * @return exploitation mise à jour
     */
    @PatchMapping("/{id}/representant/{agriculteurId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Changer le représentant d'une exploitation")
    public ExploitationResponse changerRepresentant(
            @PathVariable Long id,
            @PathVariable Long agriculteurId
    ) {
        return adherentService.changerRepresentant(id, agriculteurId);
    }
}
