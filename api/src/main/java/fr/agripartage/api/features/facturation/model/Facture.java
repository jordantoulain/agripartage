package fr.agripartage.api.features.facturation.model;

import fr.agripartage.api.features.adherents.model.Exploitation;
import fr.agripartage.api.features.atelier.model.Intervention;
import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.model.enums.StatutFacture;
import fr.agripartage.api.model.enums.TypeIntervention;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Facture mensuelle adressée à une exploitation adhérente (RG24-RG28).
 */
@Entity
@Table(
        name = "facture",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_exploitation", "annee", "mois"})
)
public class Facture {

    private static final BigDecimal TAUX_TVA = new BigDecimal("0.20");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 9)
    private String numero;

    @Column(nullable = false)
    private int annee;

    @Column(nullable = false)
    private int mois;

    @Column(nullable = false)
    private LocalDate dateEmission;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutFacture statut;

    private LocalDate datePaiement;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_exploitation", nullable = false)
    private Exploitation exploitation;

    @OneToMany(mappedBy = "facture")
    private List<BonDeTravail> bons = new ArrayList<>();

    @OneToMany(mappedBy = "facture")
    private List<Intervention> franchises = new ArrayList<>();

    protected Facture() {
        // Constructeur requis par JPA
    }

    /**
     * Crée une facture mensuelle au statut {@link StatutFacture#EMISE} (RG24, RG25).
     *
     * @param numero       numéro unique au format {@code AAAA-NNNN}
     * @param annee        année de facturation
     * @param mois         mois de facturation (1 à 12)
     * @param dateEmission date d'émission de la facture
     * @param exploitation exploitation destinataire
     */
    public Facture(String numero, int annee, int mois, LocalDate dateEmission, Exploitation exploitation) {
        if (numero == null || !numero.matches("\\d{4}-\\d{4}")) {
            throw new IllegalArgumentException("Le numéro de facture doit respecter le format AAAA-NNNN.");
        }
        if (annee < 2000 || annee > 2100) {
            throw new IllegalArgumentException("Année invalide : " + annee);
        }
        if (mois < 1 || mois > 12) {
            throw new IllegalArgumentException("Le mois doit être compris entre 1 et 12.");
        }
        if (dateEmission == null || exploitation == null) {
            throw new IllegalArgumentException("La date d'émission et l'exploitation sont obligatoires.");
        }
        this.numero = numero;
        this.annee = annee;
        this.mois = mois;
        this.dateEmission = dateEmission;
        this.exploitation = exploitation;
        this.statut = StatutFacture.EMISE;
    }

    /**
     * Date d'échéance fixée à 30 jours après l'émission (RG25).
     *
     * @return date d'échéance de règlement
     */
    public LocalDate dateEcheance() {
        return dateEmission.plusDays(30);
    }

    /**
     * Rattache un bon de travail à la facture (RG26).
     *
     * @param bon bon de travail à facturer
     */
    public void ajouterBon(BonDeTravail bon) {
        if (bon == null) {
            throw new IllegalArgumentException("Le bon de travail est obligatoire.");
        }
        if (bon.getFacture() != null) {
            throw new IllegalStateException("Ce bon de travail est déjà facturé.");
        }
        if (!memeExploitation(bon.getExploitation())) {
            throw new IllegalArgumentException("Le bon appartient à une autre exploitation.");
        }
        if (bon.getDateUtilisation().getYear() != annee || bon.getDateUtilisation().getMonthValue() != mois) {
            throw new IllegalArgumentException("La date du bon ne correspond pas à la période de la facture.");
        }
        bons.add(bon);
        bon.setFacture(this);
    }

    /**
     * Rattache une franchise de réparation après casse à la facture (RG27).
     *
     * @param intervention fiche d'atelier de type {@code REPARATION_CASSE} avec franchise
     */
    public void ajouterFranchise(Intervention intervention) {
        if (intervention == null) {
            throw new IllegalArgumentException("L'intervention est obligatoire.");
        }
        if (intervention.getType() != TypeIntervention.REPARATION_CASSE || intervention.getMontantFranchise() == null) {
            throw new IllegalArgumentException("Seule une réparation après casse avec franchise peut être ajoutée.");
        }
        if (intervention.getFacture() != null) {
            throw new IllegalStateException("Cette franchise est déjà facturée.");
        }
        if (!memeExploitation(intervention.getBonOrigine().getExploitation())) {
            throw new IllegalArgumentException("Cette franchise concerne une autre exploitation.");
        }
        franchises.add(intervention);
        intervention.setFacture(this);
    }

    /**
     * Enregistre le paiement de la facture (RG25).
     *
     * @param datePaiement date effective de règlement
     */
    public void marquerPayee(LocalDate datePaiement) {
        if (datePaiement == null) {
            throw new IllegalArgumentException("La date de paiement est obligatoire.");
        }
        if (this.statut == StatutFacture.PAYEE) {
            throw new IllegalStateException("La facture est déjà réglée.");
        }
        this.statut = StatutFacture.PAYEE;
        this.datePaiement = datePaiement;
    }

    /**
     * Fait passer automatiquement une facture émise non payée au statut {@code EN_RETARD} après échéance (RG25).
     *
     * @param dateDuJour date de référence du contrôle
     */
    public void verifierRetard(LocalDate dateDuJour) {
        if (dateDuJour == null) {
            throw new IllegalArgumentException("La date de référence est obligatoire.");
        }
        if (this.statut == StatutFacture.EMISE && dateDuJour.isAfter(dateEcheance())) {
            this.statut = StatutFacture.EN_RETARD;
        }
    }

    /**
     * Détache les bons et franchises uniquement lors de la suppression d'une facture non réglée.
     */
    public void detacherElementsPourSuppression() {
        bons.forEach(b -> b.setFacture(null));
        bons.clear();
        franchises.forEach(i -> i.setFacture(null));
        franchises.clear();
    }

    /**
     * Calcule le total hors taxes : somme des bons et des franchises (RG28).
     *
     * @return total HT arrondi au centime
     */
    public BigDecimal totalHT() {
        BigDecimal totalBons = bons.stream()
                .map(BonDeTravail::montantHT)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalFranchises = franchises.stream()
                .map(Intervention::getMontantFranchise)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return totalBons.add(totalFranchises).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calcule la TVA à 20 % arrondie au centime (RG28).
     *
     * @return montant de TVA
     */
    public BigDecimal montantTVA() {
        return totalHT().multiply(TAUX_TVA).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calcule le total TTC = {@code totalHT + montantTVA} arrondi au centime (RG28).
     *
     * @return total TTC
     */
    public BigDecimal totalTTC() {
        return totalHT().add(montantTVA()).setScale(2, RoundingMode.HALF_UP);
    }

    private boolean memeExploitation(Exploitation autre) {
        if (autre == null) {
            return false;
        }
        return this.exploitation == autre
                || Objects.equals(this.exploitation.getSiret(), autre.getSiret());
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public int getAnnee() {
        return annee;
    }

    public int getMois() {
        return mois;
    }

    public LocalDate getDateEmission() {
        return dateEmission;
    }

    public StatutFacture getStatut() {
        return statut;
    }

    public LocalDate getDatePaiement() {
        return datePaiement;
    }

    public Exploitation getExploitation() {
        return exploitation;
    }

    public List<BonDeTravail> getBons() {
        return Collections.unmodifiableList(bons);
    }

    public List<Intervention> getFranchises() {
        return Collections.unmodifiableList(franchises);
    }
}
