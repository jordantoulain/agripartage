package fr.agripartage.api.features.reservations.model;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.materiel.model.Materiel;
import fr.agripartage.api.model.enums.EtatMateriel;
import fr.agripartage.api.model.enums.StatutReservation;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Objects;

/**
 * Demande de réservation d'un matériel agricole sur un créneau horaire (RG11-RG14).
 */
@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(nullable = false)
    private LocalDateTime dateDebut;

    @Column(nullable = false)
    private LocalDateTime dateFin;

    @Column(nullable = false)
    private LocalDateTime dateDemande;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutReservation statut;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_materiel", nullable = false)
    private Materiel materiel;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_demandeur", nullable = false)
    private Agriculteur demandeur;

    protected Reservation() {
        // Constructeur requis par JPA
    }

    /**
     * Crée une nouvelle demande de réservation au statut {@link StatutReservation#DEMANDEE} (RG11, RG12).
     *
     * @param numero      identifiant métier unique de la réservation (ex. {@code R-0387})
     * @param dateDebut   date et heure de début de mise à disposition
     * @param dateFin     date et heure de fin (strictement postérieure à {@code dateDebut})
     * @param dateDemande date et heure de dépôt de la demande
     * @param materiel    matériel réservé
     * @param demandeur   agriculteur effectuant la demande
     */
    public Reservation(
            String numero,
            LocalDateTime dateDebut,
            LocalDateTime dateFin,
            LocalDateTime dateDemande,
            Materiel materiel,
            Agriculteur demandeur
    ) {
        validerChamps(numero, dateDebut, dateFin, dateDemande, materiel, demandeur);
        this.numero = numero.trim();
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.dateDemande = dateDemande;
        this.statut = StatutReservation.DEMANDEE;
        this.materiel = materiel;
        this.demandeur = demandeur;
    }

    /**
     * Met à jour le créneau, le matériel ou le demandeur d'une réservation encore au statut {@code DEMANDEE}.
     *
     * @param numero    identifiant métier unique
     * @param dateDebut nouvelle date de début
     * @param dateFin   nouvelle date de fin
     * @param materiel  matériel concerné
     * @param demandeur agriculteur demandeur
     */
    public void mettreAJour(
            String numero,
            LocalDateTime dateDebut,
            LocalDateTime dateFin,
            Materiel materiel,
            Agriculteur demandeur
    ) {
        if (this.statut != StatutReservation.DEMANDEE) {
            throw new IllegalStateException("Seule une réservation au statut DEMANDEE peut être modifiée.");
        }
        validerChamps(numero, dateDebut, dateFin, this.dateDemande, materiel, demandeur);
        this.numero = numero.trim();
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.materiel = materiel;
        this.demandeur = demandeur;
    }

    /**
     * Vérifie si deux réservations portent sur le même matériel et ont des créneaux qui se chevauchent (RG13).
     *
     * @param autre autre réservation à comparer
     * @return vrai si même matériel et recouvrement strict des périodes
     */
    public boolean chevauche(Reservation autre) {
        if (autre == null) {
            return false;
        }
        boolean memeMateriel = this.materiel == autre.materiel
                || (this.materiel.getId() != null && Objects.equals(this.materiel.getId(), autre.materiel.getId()))
                || Objects.equals(this.materiel.getNumeroInventaire(), autre.materiel.getNumeroInventaire());

        if (!memeMateriel) {
            return false;
        }
        return this.dateDebut.isBefore(autre.dateFin) && this.dateFin.isAfter(autre.dateDebut);
    }

    /**
     * Confirme la réservation si elle est demandée, que le matériel est disponible et sans chevauchement (RG12, RG13).
     *
     * @param reservationsConfirmees réservations déjà confirmées sur le même matériel
     */
    public void confirmer(Collection<Reservation> reservationsConfirmees) {
        if (this.statut != StatutReservation.DEMANDEE) {
            throw new IllegalStateException("Seule une réservation au statut DEMANDEE peut être confirmée.");
        }
        if (this.materiel.getEtat() != EtatMateriel.DISPONIBLE) {
            throw new IllegalStateException("Impossible de confirmer : le matériel n'est pas disponible.");
        }
        if (reservationsConfirmees != null) {
            boolean conflit = reservationsConfirmees.stream()
                    .anyMatch(autre -> autre != this
                            && (this.id == null || !Objects.equals(this.id, autre.id))
                            && autre.getStatut() == StatutReservation.CONFIRMEE
                            && this.chevauche(autre));
            if (conflit) {
                throw new IllegalStateException("Chevauchement détecté avec une réservation déjà confirmée.");
            }
        }
        this.statut = StatutReservation.CONFIRMEE;
    }

    /**
     * Annule la réservation (impossible si déjà annulée ou liée à un bon de travail, RG14).
     *
     * @param possedeBonsDeTravail indique si au moins un bon de travail est rattaché à cette réservation
     */
    public void annuler(boolean possedeBonsDeTravail) {
        if (this.statut == StatutReservation.ANNULEE) {
            throw new IllegalStateException("La réservation est déjà annulée.");
        }
        if (possedeBonsDeTravail) {
            throw new IllegalStateException("Impossible d'annuler une réservation ayant déjà donné lieu à un bon de travail.");
        }
        this.statut = StatutReservation.ANNULEE;
    }

    private void validerChamps(
            String numero,
            LocalDateTime dateDebut,
            LocalDateTime dateFin,
            LocalDateTime dateDemande,
            Materiel materiel,
            Agriculteur demandeur
    ) {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("Le numéro de réservation est obligatoire.");
        }
        if (dateDebut == null || dateFin == null || dateDemande == null) {
            throw new IllegalArgumentException("Les dates de début, fin et demande sont obligatoires.");
        }
        if (!dateFin.isAfter(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit être strictement postérieure à la date de début.");
        }
        if (materiel == null || demandeur == null) {
            throw new IllegalArgumentException("Le matériel et le demandeur sont obligatoires.");
        }
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public LocalDateTime getDateDebut() {
        return dateDebut;
    }

    public LocalDateTime getDateFin() {
        return dateFin;
    }

    public LocalDateTime getDateDemande() {
        return dateDemande;
    }

    public StatutReservation getStatut() {
        return statut;
    }

    public Materiel getMateriel() {
        return materiel;
    }

    public Agriculteur getDemandeur() {
        return demandeur;
    }
}
