package fr.agripartage.api.features.atelier.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Classe d'association entre {@link Intervention} et {@link Piece} portant la quantité consommée et le prix figé (RG23).
 */
@Entity
@Table(
        name = "utilisation_piece",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_intervention", "id_piece"})
)
public class UtilisationPiece {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_intervention", nullable = false)
    private Intervention intervention;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_piece", nullable = false)
    private Piece piece;

    @Column(nullable = false)
    private int quantiteUtilisee;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal prixUnitaireApplique;

    protected UtilisationPiece() {
        // Constructeur requis par JPA
    }

    UtilisationPiece(Intervention intervention, Piece piece, int quantiteUtilisee, BigDecimal prixUnitaireApplique) {
        if (intervention == null || piece == null) {
            throw new IllegalArgumentException("L'intervention et la pièce sont obligatoires.");
        }
        if (quantiteUtilisee <= 0) {
            throw new IllegalArgumentException("La quantité utilisée doit être strictement positive.");
        }
        if (prixUnitaireApplique == null || prixUnitaireApplique.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le prix unitaire appliqué doit être positif ou nul.");
        }
        this.intervention = intervention;
        this.piece = piece;
        this.quantiteUtilisee = quantiteUtilisee;
        this.prixUnitaireApplique = prixUnitaireApplique;
    }

    /**
     * Calcule le coût de la ligne ({@code quantiteUtilisee × prixUnitaireApplique}).
     *
     * @return coût de la consommation arrondi au centime
     */
    public BigDecimal cout() {
        return prixUnitaireApplique
                .multiply(BigDecimal.valueOf(quantiteUtilisee))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public Intervention getIntervention() {
        return intervention;
    }

    public Piece getPiece() {
        return piece;
    }

    public int getQuantiteUtilisee() {
        return quantiteUtilisee;
    }

    public BigDecimal getPrixUnitaireApplique() {
        return prixUnitaireApplique;
    }
}
