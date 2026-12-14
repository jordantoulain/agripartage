package fr.agripartage.api.features.atelier.model;

import fr.agripartage.api.features.bons.model.BonDeTravail;
import fr.agripartage.api.features.facturation.model.Facture;
import fr.agripartage.api.features.materiel.model.Materiel;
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
 * Fiche d'intervention d'atelier sur un matériel (RG21-RG23).
 */
@Entity
@Table(name = "intervention")
public class Intervention {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(nullable = false)
    private LocalDate dateIntervention;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeIntervention type;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal dureeHeures;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(precision = 8, scale = 2)
    private BigDecimal montantFranchise;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_materiel", nullable = false)
    private Materiel materiel;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_mecanicien", nullable = false)
    private Salarie mecanicien;

    @ManyToOne
    @JoinColumn(name = "id_bon_origine")
    private BonDeTravail bonOrigine;

    @ManyToOne
    @JoinColumn(name = "id_facture")
    private Facture facture;

    @OneToMany(mappedBy = "intervention", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UtilisationPiece> consommations = new ArrayList<>();

    protected Intervention() {
        // Constructeur requis par JPA
    }

    /**
     * Crée une fiche d'intervention d'atelier (RG21, RG22).
     *
     * @param numero           numéro unique de la fiche (ex. {@code A-2026-087})
     * @param dateIntervention date de réalisation de l'intervention
     * @param type             nature de l'intervention
     * @param dureeHeures      durée passée en heures (> 0)
     * @param description      compte rendu des opérations
     * @param materiel         matériel concerné
     * @param mecanicien       salarié réalisant l'intervention
     * @param bonOrigine       bon de travail à l'origine (obligatoire si {@code REPARATION_CASSE})
     * @param montantFranchise franchise imputée (uniquement si {@code REPARATION_CASSE})
     */
    public Intervention(
            String numero,
            LocalDate dateIntervention,
            TypeIntervention type,
            BigDecimal dureeHeures,
            String description,
            Materiel materiel,
            Salarie mecanicien,
            BonDeTravail bonOrigine,
            BigDecimal montantFranchise
    ) {
        validerEtAppliquer(
                numero, dateIntervention, type, dureeHeures, description,
                materiel, mecanicien, bonOrigine, montantFranchise
        );
        materiel.enregistrerIntervention(this);
    }

    /**
     * Met à jour les informations d'une fiche d'intervention (RG21, RG22).
     *
     * @param numero           numéro unique
     * @param dateIntervention date d'intervention
     * @param type             type d'intervention
     * @param dureeHeures      durée en heures (> 0)
     * @param description      description
     * @param materiel         matériel concerné
     * @param mecanicien       salarié mécanicien
     * @param bonOrigine       bon de travail d'origine
     * @param montantFranchise montant de la franchise
     */
    public void mettreAJour(
            String numero,
            LocalDate dateIntervention,
            TypeIntervention type,
            BigDecimal dureeHeures,
            String description,
            Materiel materiel,
            Salarie mecanicien,
            BonDeTravail bonOrigine,
            BigDecimal montantFranchise
    ) {
        Materiel ancienMateriel = this.materiel;
        validerEtAppliquer(
                numero, dateIntervention, type, dureeHeures, description,
                materiel, mecanicien, bonOrigine, montantFranchise
        );
        if (ancienMateriel != null && ancienMateriel != materiel) {
            ancienMateriel.retirerIntervention(this);
        }
        materiel.enregistrerIntervention(this);
    }

    /**
     * Consomme une pièce en décrémentant son stock et en figeant son prix unitaire (RG23).
     *
     * @param piece    pièce consommée
     * @param quantite quantité utilisée (> 0)
     */
    public void ajouterPiece(Piece piece, int quantite) {
        if (piece == null) {
            throw new IllegalArgumentException("La pièce est obligatoire.");
        }
        boolean dejaPresente = consommations.stream()
                .anyMatch(c -> c.getPiece() == piece
                        || Objects.equals(c.getPiece().getReferenceFournisseur(), piece.getReferenceFournisseur()));
        if (dejaPresente) {
            throw new IllegalArgumentException("Cette pièce est déjà enregistrée sur cette intervention.");
        }
        piece.retirerDuStock(quantite);
        consommations.add(new UtilisationPiece(this, piece, quantite, piece.getPrixUnitaire()));
    }

    /**
     * Calcule le coût total des pièces consommées lors de cette intervention.
     *
     * @return somme des coûts de pièces arrondie au centime
     */
    public BigDecimal coutPieces() {
        return consommations.stream()
                .map(UtilisationPiece::cout)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void validerEtAppliquer(
            String numero,
            LocalDate dateIntervention,
            TypeIntervention type,
            BigDecimal dureeHeures,
            String description,
            Materiel materiel,
            Salarie mecanicien,
            BonDeTravail bonOrigine,
            BigDecimal montantFranchise
    ) {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("Le numéro de fiche d'atelier est obligatoire.");
        }
        if (dateIntervention == null || type == null) {
            throw new IllegalArgumentException("La date et le type d'intervention sont obligatoires.");
        }
        if (dureeHeures == null || dureeHeures.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La durée en heures doit être strictement positive.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire.");
        }
        if (materiel == null || mecanicien == null) {
            throw new IllegalArgumentException("Le matériel et le mécanicien sont obligatoires.");
        }

        // RG22 : si REPARATION_CASSE, le bon d'origine est obligatoire
        if (type == TypeIntervention.REPARATION_CASSE) {
            if (bonOrigine == null) {
                throw new IllegalArgumentException("Une réparation après casse doit être rattachée à son bon de travail.");
            }
            if (montantFranchise != null && montantFranchise.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Le montant de la franchise doit être positif ou nul.");
            }
        } else if (montantFranchise != null) {
            throw new IllegalArgumentException("Une franchise ne s'applique que sur une réparation après casse.");
        }

        this.numero = numero.trim();
        this.dateIntervention = dateIntervention;
        this.type = type;
        this.dureeHeures = dureeHeures;
        this.description = description.trim();
        this.materiel = materiel;
        this.mecanicien = mecanicien;
        this.bonOrigine = bonOrigine;
        this.montantFranchise = montantFranchise;
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public LocalDate getDateIntervention() {
        return dateIntervention;
    }

    public TypeIntervention getType() {
        return type;
    }

    public BigDecimal getDureeHeures() {
        return dureeHeures;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getMontantFranchise() {
        return montantFranchise;
    }

    public Materiel getMateriel() {
        return materiel;
    }

    public Salarie getMecanicien() {
        return mecanicien;
    }

    public BonDeTravail getBonOrigine() {
        return bonOrigine;
    }

    public Facture getFacture() {
        return facture;
    }

    public void setFacture(Facture facture) {
        this.facture = facture;
    }

    public List<UtilisationPiece> getConsommations() {
        return Collections.unmodifiableList(consommations);
    }
}
