package fr.agripartage.api.features.atelier.controller;

import fr.agripartage.api.features.atelier.dto.PieceRequest;
import fr.agripartage.api.features.atelier.dto.PieceResponse;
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
 * Endpoints REST pour la gestion du stock des pièces détachées de l'atelier (RG23).
 */
@RestController
@RequestMapping("/api/pieces")
@Tag(name = "Pièces", description = "Stock des pièces détachées de l'atelier")
public class PieceController {

    private final AtelierService atelierService;

    public PieceController(AtelierService atelierService) {
        this.atelierService = atelierService;
    }

    /**
     * Liste toutes les pièces détachées en stock.
     *
     * @return liste des pièces
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE')")
    @Operation(summary = "Lister les pièces en stock")
    public List<PieceResponse> lister() {
        return atelierService.listerPieces();
    }

    /**
     * Consulte une pièce détachée par son identifiant.
     *
     * @param id identifiant de la pièce
     * @return pièce trouvée
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE')")
    @Operation(summary = "Consulter une pièce par son identifiant")
    public PieceResponse consulter(@PathVariable Long id) {
        return atelierService.trouverPiece(id);
    }

    /**
     * Ajoute une pièce détachée au stock de l'atelier (ADMIN ou SALARIE).
     *
     * @param request données de la pièce
     * @return pièce créée
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE')")
    @Operation(summary = "Créer une pièce détachée")
    public ResponseEntity<PieceResponse> creer(@Valid @RequestBody PieceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(atelierService.creerPiece(request));
    }

    /**
     * Met à jour les caractéristiques et le stock d'une pièce (ADMIN ou SALARIE).
     *
     * @param id      identifiant de la pièce
     * @param request nouvelles données
     * @return pièce mise à jour
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE')")
    @Operation(summary = "Modifier une pièce détachée")
    public PieceResponse modifier(@PathVariable Long id, @Valid @RequestBody PieceRequest request) {
        return atelierService.modifierPiece(id, request);
    }

    /**
     * Supprime une pièce jamais consommée (rôle ADMIN requis).
     *
     * @param id identifiant de la pièce
     * @return réponse vide 204
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer une pièce détachée")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        atelierService.supprimerPiece(id);
        return ResponseEntity.noContent().build();
    }
}
