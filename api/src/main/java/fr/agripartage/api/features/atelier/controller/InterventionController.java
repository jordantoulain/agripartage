package fr.agripartage.api.features.atelier.controller;

import fr.agripartage.api.features.atelier.dto.ConsommationPieceRequest;
import fr.agripartage.api.features.atelier.dto.InterventionRequest;
import fr.agripartage.api.features.atelier.dto.InterventionResponse;
import fr.agripartage.api.features.atelier.service.AtelierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST pour les fiches d'intervention d'atelier et la consommation de pièces (RG21-RG23).
 */
@RestController
@RequestMapping("/api/interventions")
@Tag(name = "Atelier", description = "Fiches d'intervention et consommation de pièces")
public class InterventionController {

    private final AtelierService atelierService;

    public InterventionController(AtelierService atelierService) {
        this.atelierService = atelierService;
    }

    /**
     * Liste les fiches d'intervention avec filtre optionnel sur un matériel.
     *
     * @param materielId filtre optionnel sur l'identifiant du matériel
     * @return liste des fiches d'intervention
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Lister les fiches d'intervention d'atelier")
    public List<InterventionResponse> lister(@RequestParam(required = false) Long materielId) {
        return atelierService.listerInterventions(materielId);
    }

    /**
     * Consulte une fiche d'intervention par son identifiant.
     *
     * @param id identifiant de l'intervention
     * @return fiche correspondante
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Consulter une fiche d'intervention par son identifiant")
    public InterventionResponse consulter(@PathVariable Long id) {
        return atelierService.trouverIntervention(id);
    }

    /**
     * Crée une fiche d'intervention d'atelier (ADMIN ou SALARIE).
     *
     * @param request données de l'intervention
     * @return intervention créée
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE')")
    @Operation(summary = "Créer une fiche d'intervention d'atelier")
    public ResponseEntity<InterventionResponse> creer(@Valid @RequestBody InterventionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(atelierService.creerIntervention(request));
    }

    /**
     * Met à jour une fiche d'intervention (ADMIN ou SALARIE).
     *
     * @param id      identifiant de l'intervention
     * @param request nouvelles données
     * @return intervention mise à jour
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE')")
    @Operation(summary = "Modifier une fiche d'intervention d'atelier")
    public InterventionResponse modifier(@PathVariable Long id, @Valid @RequestBody InterventionRequest request) {
        return atelierService.modifierIntervention(id, request);
    }

    /**
     * Ajoute une pièce consommée sur une intervention (décrémente le stock et fige le prix) (ADMIN ou SALARIE).
     *
     * @param id      identifiant de l'intervention
     * @param request pièce et quantité consommée
     * @return intervention mise à jour
     */
    @PostMapping("/{id}/pieces")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE')")
    @Operation(summary = "Ajouter une pièce consommée sur une intervention")
    public InterventionResponse ajouterPiece(
            @PathVariable Long id,
            @Valid @RequestBody ConsommationPieceRequest request
    ) {
        return atelierService.consommerPiece(id, request);
    }

    /**
     * Supprime une fiche d'intervention (rôle ADMIN requis).
     *
     * @param id identifiant de l'intervention
     * @return réponse vide 204
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer une fiche d'intervention")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        atelierService.supprimerIntervention(id);
        return ResponseEntity.noContent().build();
    }
}
