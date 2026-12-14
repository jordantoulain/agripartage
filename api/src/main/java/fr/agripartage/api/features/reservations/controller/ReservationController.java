package fr.agripartage.api.features.reservations.controller;

import fr.agripartage.api.features.reservations.dto.ReservationRequest;
import fr.agripartage.api.features.reservations.dto.ReservationResponse;
import fr.agripartage.api.features.reservations.service.ReservationService;
import fr.agripartage.api.model.enums.StatutReservation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST pour la gestion du planning et des réservations de matériel (RG11-RG14).
 */
@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Réservations", description = "Gestion des demandes, confirmations, annulations et alertes planning")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * Liste le planning des réservations avec filtres optionnels par matériel et statut.
     *
     * @param materielId filtre optionnel sur un matériel
     * @param statut     filtre optionnel sur un statut
     * @return liste des réservations
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Consulter le planning des réservations")
    public List<ReservationResponse> lister(
            @RequestParam(required = false) Long materielId,
            @RequestParam(required = false) StatutReservation statut
    ) {
        return reservationService.lister(materielId, statut);
    }

    /**
     * Consulte une réservation par son identifiant.
     *
     * @param id identifiant de la réservation
     * @return réservation correspondante
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Consulter une réservation par son identifiant")
    public ReservationResponse consulter(@PathVariable Long id) {
        return reservationService.trouver(id);
    }

    /**
     * Signale les réservations confirmées à venir impactées par un matériel en panne (anomalie #4).
     *
     * @param materielId filtre optionnel sur un matériel donné
     * @return liste des réservations confirmées à venir sur matériel en panne
     */
    @GetMapping("/alertes-panne")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Lister les réservations confirmées à venir sur matériel en panne")
    public List<ReservationResponse> listerAlertesPanne(@RequestParam(required = false) Long materielId) {
        return reservationService.listerAlertesPanne(materielId);
    }

    /**
     * Liste les réservations confirmées passées à contrôler avant facturation (anomalie #7).
     *
     * @return liste des réservations confirmées passées
     */
    @GetMapping("/a-verifier")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE')")
    @Operation(summary = "Lister les réservations confirmées passées à contrôler")
    public List<ReservationResponse> listerAVerifier() {
        return reservationService.listerReservationsPasseesAVerifier();
    }

    /**
     * Crée une nouvelle demande de réservation au statut {@code DEMANDEE}.
     *
     * @param request caractéristiques de la demande
     * @return réservation créée
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Créer une demande de réservation (statut DEMANDEE)")
    public ResponseEntity<ReservationResponse> creer(@Valid @RequestBody ReservationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.creer(request));
    }

    /**
     * Modifie une demande de réservation encore au statut {@code DEMANDEE} (rôle ADMIN requis).
     *
     * @param id      identifiant de la réservation
     * @param request nouvelles données
     * @return réservation mise à jour
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier une réservation encore au statut DEMANDEE")
    public ReservationResponse modifier(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequest request
    ) {
        return reservationService.modifier(id, request);
    }

    /**
     * Confirme une réservation (vérification disponibilité et anti-chevauchement).
     *
     * @param id identifiant de la réservation
     * @return réservation confirmée
     */
    @PatchMapping("/{id}/confirmer")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Confirmer une réservation")
    public ReservationResponse confirmer(@PathVariable Long id) {
        return reservationService.confirmer(id);
    }

    /**
     * Annule une réservation.
     *
     * @param id identifiant de la réservation
     * @return réservation annulée
     */
    @PatchMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALARIE', 'AGRICULTEUR')")
    @Operation(summary = "Annuler une réservation")
    public ReservationResponse annuler(@PathVariable Long id) {
        return reservationService.annuler(id);
    }

    /**
     * Supprime une réservation non confirmée (rôle ADMIN requis).
     *
     * @param id identifiant de la réservation
     * @return réponse vide 204
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer une réservation non confirmée")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        reservationService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
