package fr.agripartage.api.features.bons.controller;

import fr.agripartage.api.features.bons.dto.BonDeTravailRequest;
import fr.agripartage.api.features.bons.dto.BonDeTravailResponse;
import fr.agripartage.api.features.bons.service.BonDeTravailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST pour la saisie et la consultation des bons de travail (RG15-RG19).
 */
@RestController
@RequestMapping("/api/bons")
@Tag(name = "Bons de travail", description = "Saisie et consultation des bons de travail")
public class BonDeTravailController {

    private final BonDeTravailService bonService;

    public BonDeTravailController(BonDeTravailService bonService) {
        this.bonService = bonService;
    }

    /**
     * Liste les bons de travail avec filtres optionnels par exploitation, mois/année et matériel.
     *
     * @param exploitationId filtre optionnel sur l'exploitation
     * @param annee          filtre optionnel sur l'année (avec {@code mois})
     * @param mois           filtre optionnel sur le mois (1–12, avec {@code annee})
     * @param materielId     filtre optionnel sur le matériel
     * @return liste des bons de travail
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Lister et filtrer les bons de travail")
    public List<BonDeTravailResponse> lister(
            @RequestParam(required = false) Long exploitationId,
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false) Integer mois,
            @RequestParam(required = false) Long materielId
    ) {
        return bonService.lister(exploitationId, annee, mois, materielId);
    }

    /**
     * Consulte un bon de travail par son identifiant.
     *
     * @param id identifiant du bon
     * @return bon correspondant
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Consulter un bon de travail par son identifiant")
    public BonDeTravailResponse consulter(@PathVariable Long id) {
        return bonService.trouver(id);
    }

    /**
     * Enregistre un nouveau bon de travail (ouvert aux adhérents, salariés et administrateurs).
     *
     * @param request données du bon de travail
     * @return bon créé
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Enregistrer un nouveau bon de travail")
    public ResponseEntity<BonDeTravailResponse> creer(@Valid @RequestBody BonDeTravailRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bonService.creer(request));
    }

    /**
     * Met à jour un bon de travail existant (rôle ADMIN requis).
     *
     * @param id      identifiant du bon
     * @param request nouvelles données
     * @return bon mis à jour
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier un bon de travail")
    public BonDeTravailResponse modifier(
            @PathVariable Long id,
            @Valid @RequestBody BonDeTravailRequest request
    ) {
        return bonService.modifier(id, request);
    }

    /**
     * Supprime un bon de travail (rôle ADMIN requis).
     *
     * @param id identifiant du bon
     * @return réponse vide 204
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un bon de travail")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        bonService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
