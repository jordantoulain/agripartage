package fr.agripartage.api.features.atelier.controller;

import fr.agripartage.api.features.atelier.dto.SalarieRequest;
import fr.agripartage.api.features.atelier.dto.SalarieResponse;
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
 * Endpoints REST pour la gestion des salariés de la CUMA (RG20).
 */
@RestController
@RequestMapping("/api/salaries")
@Tag(name = "Salariés", description = "Gestion des salariés de la CUMA")
public class SalarieController {

    private final AtelierService atelierService;

    public SalarieController(AtelierService atelierService) {
        this.atelierService = atelierService;
    }

    /**
     * Liste tous les salariés de la CUMA.
     *
     * @return liste des salariés
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Lister tous les salariés")
    public List<SalarieResponse> lister() {
        return atelierService.listerSalaries();
    }

    /**
     * Consulte un salarié par son identifiant.
     *
     * @param id identifiant du salarié
     * @return salarié trouvé
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Consulter un salarié par son identifiant")
    public SalarieResponse consulter(@PathVariable Long id) {
        return atelierService.trouverSalarie(id);
    }

    /**
     * Enregistre un nouveau salarié (rôle ADMIN requis).
     *
     * @param request données du salarié
     * @return salarié créé
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer un salarié")
    public ResponseEntity<SalarieResponse> creer(@Valid @RequestBody SalarieRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(atelierService.creerSalarie(request));
    }

    /**
     * Met à jour les informations d'un salarié (rôle ADMIN requis).
     *
     * @param id      identifiant du salarié
     * @param request nouvelles données
     * @return salarié mis à jour
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier un salarié")
    public SalarieResponse modifier(@PathVariable Long id, @Valid @RequestBody SalarieRequest request) {
        return atelierService.modifierSalarie(id, request);
    }

    /**
     * Supprime un salarié inutilisé (rôle ADMIN requis).
     *
     * @param id identifiant du salarié
     * @return réponse vide 204
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un salarié")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        atelierService.supprimerSalarie(id);
        return ResponseEntity.noContent().build();
    }
}
