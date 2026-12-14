package fr.agripartage.api.features.materiel.controller;

import fr.agripartage.api.features.materiel.dto.AutomoteurRequest;
import fr.agripartage.api.features.materiel.dto.CompteurHoraireRequest;
import fr.agripartage.api.features.materiel.dto.MaterielResponse;
import fr.agripartage.api.features.materiel.dto.OutilAtteleRequest;
import fr.agripartage.api.features.materiel.service.MaterielService;
import fr.agripartage.api.model.enums.EtatMateriel;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Endpoints REST pour la gestion du parc matériel (automoteurs et outils attelés) (RG4-RG7).
 */
@RestController
@RequestMapping("/api/materiels")
@Tag(name = "Matériels", description = "Gestion du parc matériel (automoteurs et outils attelés)")
public class MaterielController {

    private final MaterielService materielService;

    public MaterielController(MaterielService materielService) {
        this.materielService = materielService;
    }

    /**
     * Liste tout le parc matériel, avec filtre optionnel sur l'état opérationnel.
     *
     * @param etat filtre optionnel sur l'état
     * @return liste des matériels
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Lister tout le matériel de la CUMA")
    public List<MaterielResponse> lister(@RequestParam(required = false) EtatMateriel etat) {
        return materielService.listerMateriels(etat);
    }

    /**
     * Consulte un matériel par son identifiant.
     *
     * @param id identifiant du matériel
     * @return matériel trouvé
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Consulter un matériel par son identifiant")
    public MaterielResponse consulter(@PathVariable Long id) {
        return materielService.trouverMateriel(id);
    }

    /**
     * Calcule le coût d'entretien annuel en pièces d'un matériel pour une année donnée.
     *
     * @param id    identifiant du matériel
     * @param annee année civile
     * @return coût total des pièces consommées sur l'année
     */
    @GetMapping("/{id}/cout-entretien")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Calculer le coût d'entretien annuel en pièces d'un matériel")
    public Map<String, Object> coutEntretien(@PathVariable Long id, @RequestParam int annee) {
        BigDecimal cout = materielService.calculerCoutEntretien(id, annee);
        return Map.of("materielId", id, "annee", annee, "coutEntretien", cout);
    }

    /**
     * Enregistre un matériel automoteur (rôle ADMIN requis).
     *
     * @param request données de l'automoteur
     * @return automoteur créé
     */
    @PostMapping("/automoteurs")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Enregistrer un matériel automoteur")
    public ResponseEntity<MaterielResponse> creerAutomoteur(@Valid @RequestBody AutomoteurRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(materielService.creerAutomoteur(request));
    }

    /**
     * Enregistre un outil attelé (rôle ADMIN requis).
     *
     * @param request données de l'outil attelé
     * @return outil attelé créé
     */
    @PostMapping("/outils-atteles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Enregistrer un outil attelé")
    public ResponseEntity<MaterielResponse> creerOutilAttele(@Valid @RequestBody OutilAtteleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(materielService.creerOutilAttele(request));
    }

    /**
     * Met à jour un matériel automoteur existant (rôle ADMIN requis).
     *
     * @param id      identifiant de l'automoteur
     * @param request nouvelles données
     * @return automoteur mis à jour
     */
    @PutMapping("/automoteurs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier un matériel automoteur")
    public MaterielResponse modifierAutomoteur(
            @PathVariable Long id,
            @Valid @RequestBody AutomoteurRequest request
    ) {
        return materielService.modifierAutomoteur(id, request);
    }

    /**
     * Met à jour un outil attelé existant (rôle ADMIN requis).
     *
     * @param id      identifiant de l'outil attelé
     * @param request nouvelles données
     * @return outil attelé mis à jour
     */
    @PutMapping("/outils-atteles/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier un outil attelé")
    public MaterielResponse modifierOutilAttele(
            @PathVariable Long id,
            @Valid @RequestBody OutilAtteleRequest request
    ) {
        return materielService.modifierOutilAttele(id, request);
    }

    /**
     * Modifie l'état opérationnel d'un matériel (rôle ADMIN ou SALARIE requis).
     *
     * @param id   identifiant du matériel
     * @param etat nouvel état opérationnel
     * @return matériel mis à jour
     */
    @PatchMapping("/{id}/etat")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE')")
    @Operation(summary = "Modifier l'état opérationnel d'un matériel")
    public MaterielResponse changerEtat(@PathVariable Long id, @RequestParam EtatMateriel etat) {
        return materielService.changerEtat(id, etat);
    }

    /**
     * Met à jour le compteur horaire d'un automoteur (rôle ADMIN ou SALARIE requis).
     *
     * @param id      identifiant de l'automoteur
     * @param request nouveau relevé du compteur horaire
     * @return automoteur mis à jour
     */
    @PatchMapping("/automoteurs/{id}/compteur")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE')")
    @Operation(summary = "Mettre à jour le compteur horaire d'un automoteur")
    public MaterielResponse mettreAJourCompteur(
            @PathVariable Long id,
            @Valid @RequestBody CompteurHoraireRequest request
    ) {
        return materielService.mettreAJourCompteur(id, request.compteurHoraire());
    }

    /**
     * Supprime un matériel du parc (rôle ADMIN requis).
     *
     * @param id identifiant du matériel
     * @return réponse vide 204
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un matériel")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        materielService.supprimerMateriel(id);
        return ResponseEntity.noContent().build();
    }
}
