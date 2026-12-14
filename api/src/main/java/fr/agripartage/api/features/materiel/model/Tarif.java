package fr.agripartage.api.features.materiel.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Tarif annuel hors taxes d'une catégorie de matériel (RG9).
 */
@Entity
@Table(
        name = "tarif",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_categorie", "annee"})
)
public class Tarif {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int annee;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal tarifHT;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_categorie", nullable = false)
    private Categorie categorie;

    protected Tarif() {
        // Constructeur requis par JPA
    }

    Tarif(int annee, BigDecimal tarifHT, Categorie categorie) {
        if (annee < 2000 || annee > 2100) {
            throw new IllegalArgumentException("Année de tarif invalide : " + annee);
        }
        validerTarifHT(tarifHT);
        if (categorie == null) {
            throw new IllegalArgumentException("La catégorie est obligatoire.");
        }
        this.annee = annee;
        this.tarifHT = tarifHT;
        this.categorie = categorie;
    }

    void mettreAJourTarifHT(BigDecimal tarifHT) {
        validerTarifHT(tarifHT);
        this.tarifHT = tarifHT;
    }

    private void validerTarifHT(BigDecimal tarifHT) {
        if (tarifHT == null || tarifHT.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le tarif HT doit être strictement positif.");
        }
    }

    public Long getId() {
        return id;
    }

    public int getAnnee() {
        return annee;
    }

    public BigDecimal getTarifHT() {
        return tarifHT;
    }

    public Categorie getCategorie() {
        return categorie;
    }
}
