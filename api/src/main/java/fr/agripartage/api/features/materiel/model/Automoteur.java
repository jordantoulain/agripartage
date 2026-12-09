package fr.agripartage.api.features.materiel.model;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Matériel automoteur (tracteur, moissonneuse, télescopique...) (RG5).
 */
@Entity
@Table(name = "automoteur")
@PrimaryKeyJoinColumn(name = "id_materiel")
public class Automoteur extends Materiel {

    @Column(nullable = false)
    private int puissanceCh;

    @Column(nullable = false, precision = 8, scale = 1)
    private BigDecimal compteurHoraire;

    @Column(unique = true, length = 15)
    private String immatriculation;

    protected Automoteur() {
        // Constructeur requis par JPA
    }

    /**
     * Crée un matériel automoteur.
     *
     * @param numeroInventaire numéro d'inventaire unique
     * @param designation      désignation du matériel
     * @param marque           marque du constructeur
     * @param modele           modèle du constructeur
     * @param dateAchat        date d'acquisition
     * @param prixAchat        prix d'acquisition
     * @param categorie        catégorie de facturation
     * @param responsable      agriculteur responsable bénévole
     * @param puissanceCh      puissance moteur en chevaux (> 0)
     * @param compteurHoraire  compteur horaire initial (>= 0)
     * @param immatriculation  plaque d'immatriculation facultative
     */
    public Automoteur(
            String numeroInventaire,
            String designation,
            String marque,
            String modele,
            LocalDate dateAchat,
            BigDecimal prixAchat,
            Categorie categorie,
            Agriculteur responsable,
            int puissanceCh,
            BigDecimal compteurHoraire,
            String immatriculation
    ) {
        super(numeroInventaire, designation, marque, modele, dateAchat, prixAchat, categorie, responsable);
        validerAttributsAutomoteur(puissanceCh, compteurHoraire);
        this.puissanceCh = puissanceCh;
        this.compteurHoraire = compteurHoraire;
        this.immatriculation = normaliserImmatriculation(immatriculation);
    }

    /**
     * Met à jour les caractéristiques complètes d'un automoteur.
     *
     * @param numeroInventaire numéro d'inventaire unique
     * @param designation      désignation
     * @param marque           marque
     * @param modele           modèle
     * @param dateAchat        date d'acquisition
     * @param prixAchat        prix d'acquisition
     * @param categorie        catégorie
     * @param responsable      responsable bénévole
     * @param puissanceCh      puissance en chevaux (> 0)
     * @param compteurHoraire  compteur horaire (>= 0)
     * @param immatriculation  immatriculation facultative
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
            int puissanceCh,
            BigDecimal compteurHoraire,
            String immatriculation
    ) {
        validerAttributsAutomoteur(puissanceCh, compteurHoraire);
        if (compteurHoraire.compareTo(this.compteurHoraire) < 0) {
            throw new IllegalArgumentException("Le compteur horaire ne peut pas diminuer.");
        }
        mettreAJourAttributsCommuns(
                numeroInventaire, designation, marque, modele,
                dateAchat, prixAchat, categorie, responsable
        );
        this.puissanceCh = puissanceCh;
        this.compteurHoraire = compteurHoraire;
        this.immatriculation = normaliserImmatriculation(immatriculation);
    }

    /**
     * Met à jour le relevé courant du compteur horaire sans permettre de retour en arrière.
     *
     * @param nouveauCompteur nouvelle valeur du compteur horaire
     */
    public void mettreAJourCompteur(BigDecimal nouveauCompteur) {
        if (nouveauCompteur == null || nouveauCompteur.compareTo(this.compteurHoraire) < 0) {
            throw new IllegalArgumentException("Le compteur horaire ne peut pas diminuer.");
        }
        this.compteurHoraire = nouveauCompteur;
    }

    private void validerAttributsAutomoteur(int puissanceCh, BigDecimal compteurHoraire) {
        if (puissanceCh <= 0) {
            throw new IllegalArgumentException("La puissance en chevaux doit être strictement positive.");
        }
        if (compteurHoraire == null || compteurHoraire.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le compteur horaire doit être positif ou nul.");
        }
    }

    private String normaliserImmatriculation(String immatriculation) {
        return (immatriculation != null && !immatriculation.isBlank()) ? immatriculation.trim() : null;
    }

    public int getPuissanceCh() {
        return puissanceCh;
    }

    public BigDecimal getCompteurHoraire() {
        return compteurHoraire;
    }

    public String getImmatriculation() {
        return immatriculation;
    }
}
