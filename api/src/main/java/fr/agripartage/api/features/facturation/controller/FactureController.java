package fr.agripartage.api.features.facturation.controller;

import fr.agripartage.api.features.facturation.dto.FactureRequest;
import fr.agripartage.api.features.facturation.dto.FactureResponse;
import fr.agripartage.api.features.facturation.dto.PaiementRequest;
import fr.agripartage.api.features.facturation.service.FactureService;
import fr.agripartage.api.model.enums.StatutFacture;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST pour la génération, consultation et règlement des factures mensuelles (RG24-RG28).
 */
@RestController
@RequestMapping("/api/factures")
@Tag(name = "Facturation", description = "Génération, consultation et règlement des factures mensuelles")
public class FactureController {

    private final FactureService factureService;

    public FactureController(FactureService factureService) {
        this.factureService = factureService;
    }

    /**
     * Liste les factures avec filtres optionnels par exploitation et statut.
     *
     * @param exploitationId filtre optionnel sur l'exploitation
     * @param statut         filtre optionnel sur le statut
     * @return liste des factures
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Lister et filtrer les factures mensuelles")
    public List<FactureResponse> lister(
            @RequestParam(required = false) Long exploitationId,
            @RequestParam(required = false) StatutFacture statut
    ) {
        return factureService.lister(exploitationId, statut);
    }

    /**
     * Consulte une facture par son identifiant.
     *
     * @param id identifiant de la facture
     * @return facture correspondante
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Consulter une facture par son identifiant")
    public FactureResponse consulter(@PathVariable Long id) {
        return factureService.trouver(id);
    }

    /**
     * Génère une facture mensuelle pour une exploitation (rôle ADMIN requis).
     *
     * @param request données de facturation
     * @return facture générée
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Générer une facture mensuelle pour une exploitation")
    public ResponseEntity<FactureResponse> creer(@Valid @RequestBody FactureRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(factureService.creer(request));
    }

    /**
     * Enregistre le paiement d'une facture (rôle ADMIN requis).
     *
     * @param id      identifiant de la facture
     * @param request date de règlement
     * @return facture réglée
     */
    @PatchMapping("/{id}/paiement")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Enregistrer le paiement d'une facture")
    public FactureResponse payer(@PathVariable Long id, @Valid @RequestBody PaiementRequest request) {
        return factureService.enregistrerPaiement(id, request);
    }

    /**
     * Contrôle les échéances dépassées et bascule les factures concernées au statut {@code EN_RETARD}.
     *
     * @return factures en retard
     */
    @PostMapping("/verifier-retards")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE')")
    @Operation(summary = "Détecter et marquer les factures en retard de paiement")
    public List<FactureResponse> verifierRetards() {
        return factureService.verifierRetards();
    }

    /**
     * Supprime une facture non réglée (rôle ADMIN requis).
     *
     * @param id identifiant de la facture
     * @return réponse vide 204
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer une facture non réglée")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        factureService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
