package fr.agripartage.api.features.adherents.controller;

import fr.agripartage.api.features.adherents.dto.*;
import fr.agripartage.api.features.adherents.service.AdherentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST pour la gestion des adhérents (exploitations et agriculteurs).
 */
@RestController
@RequestMapping("/api/exploitations")
@Tag(name = "Adhérents", description = "Gestion des exploitations adhérentes et de leurs agriculteurs")
public class AdherentController {

    private final AdherentService adherentService;

    public AdherentController(AdherentService adherentService) {
        this.adherentService = adherentService;
    }

    @GetMapping
    @Operation(summary = "Lister toutes les exploitations adhérentes")
    public List<ExploitationResponse> lister() {
        return adherentService.listerExploitations();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une exploitation par son identifiant")
    public ExploitationResponse consulter(@PathVariable Long id) {
        return adherentService.trouverExploitation(id);
    }

    @PostMapping
    @Operation(summary = "Créer une exploitation avec son représentant initial")
    public ResponseEntity<ExploitationResponse> creer(@Valid @RequestBody ExploitationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adherentService.creerExploitation(request));
    }

    @PostMapping("/{id}/membres")
    @Operation(summary = "Ajouter un agriculteur membre à une exploitation")
    public ResponseEntity<AgriculteurResponse> ajouterMembre(
            @PathVariable Long id,
            @Valid @RequestBody AgriculteurRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adherentService.ajouterMembre(id, request));
    }

    @PatchMapping("/{id}/representant/{agriculteurId}")
    @Operation(summary = "Changer le représentant d'une exploitation")
    public ExploitationResponse changerRepresentant(
            @PathVariable Long id,
            @PathVariable Long agriculteurId
    ) {
        return adherentService.changerRepresentant(id, agriculteurId);
    }
}
