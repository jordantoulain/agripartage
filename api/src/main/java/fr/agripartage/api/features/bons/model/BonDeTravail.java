package fr.agripartage.api.features.bons.model;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.atelier.model.Salarie;
import fr.agripartage.api.features.facturation.model.Facture;
import fr.agripartage.api.features.materiel.model.Automoteur;
import fr.agripartage.api.features.materiel.model.Materiel;
import fr.agripartage.api.features.reservations.model.Reservation;
import fr.agripartage.api.model.enums.StatutReservation;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Bon de travail constatant l'utilisation réelle d'un matériel (RG15-RG19).
 */
@Entity
@Table(name = "bon_de_travail")
public class BonDeTravail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(nullable = false)
    private LocalDate dateUtilisation;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal quantiteRealisee;

    @Column(nullable = false, length = 100)
    private String commune;

    @Column(length = 500)
    private String observations;

    @Column(precision = 8, scale = 1)
    private BigDecimal compteurDepart;

    @Column(precision = 8, scale = 1)
    private BigDecimal compteurRetour;

    @Column(precision = 5, scale = 2)
    private BigDecimal heuresChauffeur;

    @Column(precision = 6, scale = 2)
    private BigDecimal tauxHoraireChauffeur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_materiel", nullable = false)
    private Materiel materiel;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Agriculteur utilisateur;

    @ManyToOne
    @JoinColumn(name = "id_reservation")
    private Reservation reservation;

    @ManyToOne
    @JoinColumn(name = "id_chauffeur")
    private Salarie chauffeur;

    @ManyToOne
    @JoinColumn(name = "id_facture")
    private Facture facture;

    protected BonDeTravail() {
        // Constructeur requis par JPA
    }

    /**
     * Crée un bon de travail en validant l'ensemble des règles RG15 à RG19.
     *
     * @param numero           numéro unique du bon (ex. {@code 0412})
     * @param dateUtilisation  date de réalisation du chantier
     * @param quantiteRealisee volume réalisé dans l'unité de la catégorie (> 0)
     * @param commune          commune du chantier
     * @param observations     commentaires éventuels
     * @param compteurDepart   relevé départ (obligatoire si {@link Automoteur})
     * @param compteurRetour   relevé retour (>= départ si {@link Automoteur})
     * @param materiel         matériel utilisé
     * @param utilisateur      agriculteur ayant rempli le bon
     * @param reservation      réservation associée éventuelle (0..1)
     * @param chauffeur        salarié chauffeur éventuel (0..1)
     * @param heuresChauffeur  heures de conduite facturées si chauffeur renseigné
     */
    public BonDeTravail(
            String numero,
            LocalDate dateUtilisation,
            BigDecimal quantiteRealisee,
            String commune,
            String observations,
            BigDecimal compteurDepart,
            BigDecimal compteurRetour,
            Materiel materiel,
            Agriculteur utilisateur,
            Reservation reservation,
            Salarie chauffeur,
            BigDecimal heuresChauffeur
    ) {
        appliquerEtValider(
                numero, dateUtilisation, quantiteRealisee, commune, observations,
                compteurDepart, compteurRetour, materiel, utilisateur, reservation,
                chauffeur, heuresChauffeur, false
        );
    }

    /**
     * Met à jour les données d'un bon de travail existant en préservant les règles RG15-RG19.
     *
     * @param numero           nouveau numéro unique
     * @param dateUtilisation  date d'utilisation
     * @param quantiteRealisee quantité réalisée (> 0)
     * @param commune          commune
     * @param observations     observations éventuelles
     * @param compteurDepart   compteur départ (si automoteur)
     * @param compteurRetour   compteur retour (si automoteur)
     * @param materiel         matériel utilisé
     * @param utilisateur      agriculteur utilisateur
     * @param reservation      réservation liée éventuelle
     * @param chauffeur        chauffeur salarié éventuel
     * @param heuresChauffeur  heures chauffeur éventuelles
     */
    public void mettreAJour(
            String numero,
            LocalDate dateUtilisation,
            BigDecimal quantiteRealisee,
            String commune,
            String observations,
            BigDecimal compteurDepart,
            BigDecimal compteurRetour,
            Materiel materiel,
            Agriculteur utilisateur,
            Reservation reservation,
            Salarie chauffeur,
            BigDecimal heuresChauffeur
    ) {
        appliquerEtValider(
                numero, dateUtilisation, quantiteRealisee, commune, observations,
                compteurDepart, compteurRetour, materiel, utilisateur, reservation,
                chauffeur, heuresChauffeur, true
        );
    }

    private void appliquerEtValider(
            String numero,
            LocalDate dateUtilisation,
            BigDecimal quantiteRealisee,
            String commune,
            String observations,
            BigDecimal compteurDepart,
            BigDecimal compteurRetour,
            Materiel materiel,
            Agriculteur utilisateur,
            Reservation reservation,
            Salarie chauffeur,
            BigDecimal heuresChauffeur,
            boolean miseAJour
    ) {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("Le numéro de bon est obligatoire.");
        }
        if (dateUtilisation == null) {
            throw new IllegalArgumentException("La date d'utilisation est obligatoire.");
        }
        if (quantiteRealisee == null || quantiteRealisee.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La quantité réalisée doit être strictement positive.");
        }
        if (commune == null || commune.isBlank()) {
            throw new IllegalArgumentException("La commune est obligatoire.");
        }
        if (materiel == null || utilisateur == null) {
            throw new IllegalArgumentException("Le matériel et l'utilisateur sont obligatoires.");
        }
        if (reservation != null) {
            if (reservation.getStatut() == StatutReservation.ANNULEE) {
                throw new IllegalArgumentException("Impossible de rattacher un bon à une réservation annulée.");
            }
            boolean memeMateriel = reservation.getMateriel() == materiel
                    || (reservation.getMateriel().getId() != null
                    && Objects.equals(reservation.getMateriel().getId(), materiel.getId()));
            if (!memeMateriel) {
                throw new IllegalArgumentException("Le matériel du bon ne correspond pas à celui de la réservation.");
            }
        }

        // RG18 : compteurs obligatoires pour un Automoteur, nuls pour un OutilAttele
        if (materiel instanceof Automoteur) {
            if (compteurDepart == null || compteurRetour == null) {
                throw new IllegalArgumentException("Les compteurs départ et retour sont obligatoires pour un automoteur.");
            }
            if (compteurDepart.compareTo(BigDecimal.ZERO) < 0 || compteurRetour.compareTo(compteurDepart) < 0) {
                throw new IllegalArgumentException("Le compteur retour doit être supérieur ou égal au compteur départ.");
            }
            this.compteurDepart = compteurDepart;
            this.compteurRetour = compteurRetour;
        } else {
            this.compteurDepart = null;
            this.compteurRetour = null;
        }

        // RG19 : chauffeur optionnel si autorisé par la catégorie, taux figé à la date du bon
        if (chauffeur != null) {
            if (!materiel.getCategorie().isAvecChauffeurPossible()) {
                throw new IllegalArgumentException("Cette catégorie de matériel n'autorise pas la prestation avec chauffeur.");
            }
            if (heuresChauffeur == null || heuresChauffeur.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Le nombre d'heures du chauffeur doit être strictement positif.");
            }
            boolean memeChauffeur = miseAJour
                    && this.chauffeur != null
                    && (this.chauffeur == chauffeur
                    || (this.chauffeur.getId() != null && Objects.equals(this.chauffeur.getId(), chauffeur.getId())));
            this.chauffeur = chauffeur;
            this.heuresChauffeur = heuresChauffeur;
            if (!memeChauffeur || this.tauxHoraireChauffeur == null) {
                this.tauxHoraireChauffeur = chauffeur.getTauxHoraireFacturation();
            }
        } else {
            this.chauffeur = null;
            this.heuresChauffeur = null;
            this.tauxHoraireChauffeur = null;
        }

        this.numero = numero.trim();
        this.dateUtilisation = dateUtilisation;
        this.quantiteRealisee = quantiteRealisee;
        this.commune = commune.trim();
        this.observations = (observations != null && !observations.isBlank()) ? observations.trim() : null;
        this.materiel = materiel;
        this.utilisateur = utilisateur;
        this.reservation = reservation;
    }

    /**
     * L'exploitation facturée est toujours celle de l'agriculteur qui a rempli le bon (RG16).
     *
     * @return exploitation de l'utilisateur
     */
    public Exploitation getExploitation() {
        return utilisateur.getExploitation();
    }

    /**
     * Calcule le montant HT du bon avec le tarif de l'année d'utilisation et la prestation chauffeur éventuelle (RG28).
     *
     * @return montant hors taxes arrondi au centime
     */
    public BigDecimal montantHT() {
        BigDecimal tarifAnnee = materiel.getCategorie().tarifPourAnnee(dateUtilisation.getYear());
        BigDecimal total = quantiteRealisee.multiply(tarifAnnee);

        if (chauffeur != null && heuresChauffeur != null && tauxHoraireChauffeur != null) {
            total = total.add(heuresChauffeur.multiply(tauxHoraireChauffeur));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public LocalDate getDateUtilisation() {
        return dateUtilisation;
    }

    public BigDecimal getQuantiteRealisee() {
        return quantiteRealisee;
    }

    public String getCommune() {
        return commune;
    }

    public String getObservations() {
        return observations;
    }

    public BigDecimal getCompteurDepart() {
        return compteurDepart;
    }

    public BigDecimal getCompteurRetour() {
        return compteurRetour;
    }

    public BigDecimal getHeuresChauffeur() {
        return heuresChauffeur;
    }

    public BigDecimal getTauxHoraireChauffeur() {
        return tauxHoraireChauffeur;
    }

    public Materiel getMateriel() {
        return materiel;
    }

    public Agriculteur getUtilisateur() {
        return utilisateur;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public Salarie getChauffeur() {
        return chauffeur;
    }

    public Facture getFacture() {
        return facture;
    }

    public void setFacture(Facture facture) {
        this.facture = facture;
    }
}
