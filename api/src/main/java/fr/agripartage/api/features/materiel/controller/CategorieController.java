package fr.agripartage.api.features.materiel.controller;

import fr.agripartage.api.features.materiel.dto.CategorieRequest;
import fr.agripartage.api.features.materiel.dto.CategorieResponse;
import fr.agripartage.api.features.materiel.dto.TarifMontantRequest;
import fr.agripartage.api.features.materiel.dto.TarifRequest;
import fr.agripartage.api.features.materiel.dto.TarifResponse;
import fr.agripartage.api.features.materiel.service.MaterielService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST pour la gestion des catégories de matériel et de leurs tarifs annuels (RG8-RG10).
 */
@RestController
@RequestMapping("/api/categories")
@Tag(name = "Catégories & Tarifs", description = "Gestion des catégories de matériel et de leurs tarifs annuels")
public class CategorieController {

    private final MaterielService materielService;

    public CategorieController(MaterielService materielService) {
        this.materielService = materielService;
    }

    /**
     * Liste toutes les catégories et leurs tarifs annuels.
     *
     * @return liste des catégories
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Lister toutes les catégories et leurs tarifs")
    public List<CategorieResponse> lister() {
        return materielService.listerCategories();
    }

    /**
     * Consulte une catégorie par son identifiant.
     *
     * @param id identifiant de la catégorie
     * @return catégorie correspondante
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Consulter une catégorie par son identifiant")
    public CategorieResponse consulter(@PathVariable Long id) {
        return materielService.trouverCategorie(id);
    }

    /**
     * Consulte le tarif HT voté pour une catégorie et une année civile données.
     *
     * @param id    identifiant de la catégorie
     * @param annee année civile recherchée
     * @return tarif applicable
     */
    @GetMapping("/{id}/tarifs/{annee}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Consulter le tarif HT d'une catégorie pour une année donnée")
    public TarifResponse consulterTarif(@PathVariable Long id, @PathVariable int annee) {
        return materielService.trouverTarifPourAnnee(id, annee);
    }

    /**
     * Crée une nouvelle catégorie de matériel (rôle ADMIN requis).
     *
     * @param request caractéristiques de la catégorie
     * @return catégorie créée
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer une catégorie de matériel")
    public ResponseEntity<CategorieResponse> creer(@Valid @RequestBody CategorieRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(materielService.creerCategorie(request));
    }

    /**
     * Met à jour une catégorie existante (rôle ADMIN requis).
     *
     * @param id      identifiant de la catégorie
     * @param request nouvelles caractéristiques
     * @return catégorie mise à jour
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier une catégorie de matériel")
    public CategorieResponse modifier(@PathVariable Long id, @Valid @RequestBody CategorieRequest request) {
        return materielService.modifierCategorie(id, request);
    }

    /**
     * Supprime une catégorie inutilisée (rôle ADMIN requis).
     *
     * @param id identifiant de la catégorie
     * @return réponse vide 204
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer une catégorie inutilisée")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        materielService.supprimerCategorie(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Ajoute un tarif annuel voté à une catégorie (rôle ADMIN requis).
     *
     * @param id      identifiant de la catégorie
     * @param request année et tarif HT
     * @return catégorie mise à jour
     */
    @PostMapping("/{id}/tarifs")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Ajouter un tarif annuel à une catégorie")
    public ResponseEntity<CategorieResponse> ajouterTarif(
            @PathVariable Long id,
            @Valid @RequestBody TarifRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(materielService.ajouterTarif(id, request));
    }

    /**
     * Met à jour (ou crée) le tarif annuel voté d'une catégorie pour une année donnée (rôle ADMIN requis).
     *
     * @param id      identifiant de la catégorie
     * @param annee   année civile d'application (2000–2100)
     * @param request nouveau montant HT
     * @return catégorie mise à jour
     */
    @PutMapping("/{id}/tarifs/{annee}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier le tarif annuel d'une catégorie")
    public CategorieResponse modifierTarif(
            @PathVariable Long id,
            @PathVariable int annee,
            @Valid @RequestBody TarifMontantRequest request
    ) {
        return materielService.definirTarif(id, annee, request);
    }
}
