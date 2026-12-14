package fr.agripartage.api.features.atelier.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Pièce détachée en stock à l'atelier (RG23).
 */
@Entity
@Table(name = "piece")
public class Piece {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String referenceFournisseur;

    @Column(nullable = false, length = 150)
    private String libelle;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(nullable = false)
    private int quantiteStock;

    protected Piece() {
        // Constructeur requis par JPA
    }

    /**
     * Crée une pièce détachée dans le stock de l'atelier (RG23).
     *
     * @param referenceFournisseur référence catalogue unique du fournisseur
     * @param libelle              désignation de la pièce
     * @param prixUnitaire         prix unitaire HT (>= 0)
     * @param quantiteStock        stock initial (>= 0)
     */
    public Piece(String referenceFournisseur, String libelle, BigDecimal prixUnitaire, int quantiteStock) {
        validerChamps(referenceFournisseur, libelle, prixUnitaire, quantiteStock);
        this.referenceFournisseur = referenceFournisseur.trim();
        this.libelle = libelle.trim();
        this.prixUnitaire = prixUnitaire;
        this.quantiteStock = quantiteStock;
    }

    /**
     * Met à jour les informations d'une pièce détachée.
     *
     * @param referenceFournisseur nouvelle référence fournisseur unique
     * @param libelle              nouveau libellé
     * @param prixUnitaire         nouveau prix unitaire HT (>= 0)
     * @param quantiteStock        nouveau stock (>= 0)
     */
    public void mettreAJour(String referenceFournisseur, String libelle, BigDecimal prixUnitaire, int quantiteStock) {
        validerChamps(referenceFournisseur, libelle, prixUnitaire, quantiteStock);
        this.referenceFournisseur = referenceFournisseur.trim();
        this.libelle = libelle.trim();
        this.prixUnitaire = prixUnitaire;
        this.quantiteStock = quantiteStock;
    }

    /**
     * Décrémente le stock lors de l'utilisation sur une intervention (RG23).
     *
     * @param quantite quantité consommée (> 0)
     */
    public void retirerDuStock(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité utilisée doit être strictement positive.");
        }
        if (quantite > quantiteStock) {
            throw new IllegalStateException("Stock insuffisant pour la pièce " + referenceFournisseur);
        }
        this.quantiteStock -= quantite;
    }

    /**
     * Modifie le prix catalogue courant de la pièce (sans impacter les interventions passées figées).
     *
     * @param nouveauPrix nouveau prix unitaire HT (>= 0)
     */
    public void changerPrixUnitaire(BigDecimal nouveauPrix) {
        if (nouveauPrix == null || nouveauPrix.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le prix unitaire doit être positif ou nul.");
        }
        this.prixUnitaire = nouveauPrix;
    }

    private void validerChamps(String referenceFournisseur, String libelle, BigDecimal prixUnitaire, int quantiteStock) {
        if (referenceFournisseur == null || referenceFournisseur.isBlank()) {
            throw new IllegalArgumentException("La référence fournisseur est obligatoire.");
        }
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException("Le libellé de la pièce est obligatoire.");
        }
        if (prixUnitaire == null || prixUnitaire.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le prix unitaire doit être positif ou nul.");
        }
        if (quantiteStock < 0) {
            throw new IllegalArgumentException("Le stock initial ne peut pas être négatif.");
        }
    }

    public Long getId() {
        return id;
    }

    public String getReferenceFournisseur() {
        return referenceFournisseur;
    }

    public String getLibelle() {
        return libelle;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public int getQuantiteStock() {
        return quantiteStock;
    }
}
