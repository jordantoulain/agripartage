package fr.agripartage.api.features.materiel.model;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Outil attelé derrière un tracteur (charrue, semoir, bétaillère...) (RG6).
 */
@Entity
@Table(name = "outil_attele")
@PrimaryKeyJoinColumn(name = "id_materiel")
public class OutilAttele extends Materiel {

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal largeurTravail;

    @Column(nullable = false)
    private int puissanceMinTracteur;

    protected OutilAttele() {
        // Constructeur requis par JPA
    }

    /**
     * Crée un outil attelé.
     *
     * @param numeroInventaire     numéro d'inventaire unique
     * @param designation          désignation de l'outil
     * @param marque               marque du constructeur
     * @param modele               modèle du constructeur
     * @param dateAchat            date d'acquisition
     * @param prixAchat            prix d'acquisition
     * @param categorie            catégorie de facturation
     * @param responsable          agriculteur responsable bénévole
     * @param largeurTravail       largeur de travail en mètres (> 0)
     * @param puissanceMinTracteur puissance minimale requise du tracteur en chevaux (> 0)
     */
    public OutilAttele(
            String numeroInventaire,
            String designation,
            String marque,
            String modele,
            LocalDate dateAchat,
            BigDecimal prixAchat,
            Categorie categorie,
            Agriculteur responsable,
            BigDecimal largeurTravail,
            int puissanceMinTracteur
    ) {
        super(numeroInventaire, designation, marque, modele, dateAchat, prixAchat, categorie, responsable);
        validerAttributsOutil(largeurTravail, puissanceMinTracteur);
        this.largeurTravail = largeurTravail;
        this.puissanceMinTracteur = puissanceMinTracteur;
    }

    /**
     * Met à jour les caractéristiques complètes d'un outil attelé.
     *
     * @param numeroInventaire     numéro d'inventaire unique
     * @param designation          désignation
     * @param marque               marque
     * @param modele               modèle
     * @param dateAchat            date d'acquisition
     * @param prixAchat            prix d'acquisition
     * @param categorie            catégorie
     * @param responsable          responsable bénévole
     * @param largeurTravail       largeur de travail en mètres (> 0)
     * @param puissanceMinTracteur puissance minimale requise du tracteur (> 0)
     */
    public void mettreAJour(
            String numeroInventaire,
            String designation,
            String marque,
            String modele,
            LocalDate dateAchat,
            BigDecimal prixAchat,
            Categorie categorie,
            Agriculteur responsable,
            BigDecimal largeurTravail,
            int puissanceMinTracteur
    ) {
        validerAttributsOutil(largeurTravail, puissanceMinTracteur);
        mettreAJourAttributsCommuns(
                numeroInventaire, designation, marque, modele,
                dateAchat, prixAchat, categorie, responsable
        );
        this.largeurTravail = largeurTravail;
        this.puissanceMinTracteur = puissanceMinTracteur;
    }

    private void validerAttributsOutil(BigDecimal largeurTravail, int puissanceMinTracteur) {
        if (largeurTravail == null || largeurTravail.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La largeur de travail doit être strictement positive.");
        }
        if (puissanceMinTracteur <= 0) {
            throw new IllegalArgumentException("La puissance minimale de tracteur doit être strictement positive.");
        }
    }

    public BigDecimal getLargeurTravail() {
        return largeurTravail;
    }

    public int getPuissanceMinTracteur() {
        return puissanceMinTracteur;
    }
}
