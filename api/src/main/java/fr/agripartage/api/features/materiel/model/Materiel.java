package fr.agripartage.api.features.materiel.model;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.atelier.model.Intervention;
import fr.agripartage.api.model.enums.EtatMateriel;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe abstraite commune à tous les matériels de la CUMA (stratégie JOINED, RG4, RG7, RG8).
 */
@Entity
@Table(name = "materiel")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Materiel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numeroInventaire;

    @Column(nullable = false, length = 150)
    private String designation;

    @Column(nullable = false, length = 80)
    private String marque;

    @Column(nullable = false, length = 80)
    private String modele;

    @Column(nullable = false)
    private LocalDate dateAchat;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixAchat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EtatMateriel etat;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_categorie", nullable = false)
    private Categorie categorie;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_responsable", nullable = false)
    private Agriculteur responsable;

    @OneToMany(mappedBy = "materiel")
    private List<Intervention> interventions = new ArrayList<>();

    protected Materiel() {
        // Constructeur requis par JPA
    }

    protected Materiel(
            String numeroInventaire,
            String designation,
            String marque,
            String modele,
            LocalDate dateAchat,
            BigDecimal prixAchat,
            Categorie categorie,
            Agriculteur responsable
    ) {
        validerAttributsCommuns(
                numeroInventaire, designation, marque, modele,
                dateAchat, prixAchat, categorie, responsable
        );
        this.numeroInventaire = numeroInventaire.trim();
        this.designation = designation.trim();
        this.marque = marque.trim();
        this.modele = modele.trim();
        this.dateAchat = dateAchat;
        this.prixAchat = prixAchat;
        this.etat = EtatMateriel.DISPONIBLE;
        this.categorie = categorie;
        this.responsable = responsable;
    }

    /**
     * Met à jour les informations générales d'un matériel.
     *
     * @param numeroInventaire nouveau numéro d'inventaire unique
     * @param designation      nouvelle désignation
     * @param marque           nouvelle marque
     * @param modele           nouveau modèle
     * @param dateAchat        date d'acquisition
     * @param prixAchat        prix d'acquisition positif ou nul
     * @param categorie        catégorie associée
     * @param responsable      agriculteur responsable bénévole
     */
    protected void mettreAJourAttributsCommuns(
            String numeroInventaire,
            String designation,
            String marque,
            String modele,
            LocalDate dateAchat,
            BigDecimal prixAchat,
            Categorie categorie,
            Agriculteur responsable
    ) {
        validerAttributsCommuns(
                numeroInventaire, designation, marque, modele,
                dateAchat, prixAchat, categorie, responsable
        );
        this.numeroInventaire = numeroInventaire.trim();
        this.designation = designation.trim();
        this.marque = marque.trim();
        this.modele = modele.trim();
        this.dateAchat = dateAchat;
        this.prixAchat = prixAchat;
        this.categorie = categorie;
        this.responsable = responsable;
    }

    /**
     * Modifie l'état opérationnel courant du matériel (RG4).
     *
     * @param nouvelEtat nouvel état opérationnel
     */
    public void changerEtat(EtatMateriel nouvelEtat) {
        if (nouvelEtat == null) {
            throw new IllegalArgumentException("Le nouvel état ne peut pas être nul.");
        }
        this.etat = nouvelEtat;
    }

    /**
     * Enregistre une intervention dans la liste du matériel (synchronisation bidirectionnelle).
     *
     * @param intervention intervention réalisée sur ce matériel
     */
    public void enregistrerIntervention(Intervention intervention) {
        if (intervention != null && !interventions.contains(intervention)) {
            interventions.add(intervention);
        }
    }

    /**
     * Retire une intervention de la liste du matériel lors d'une réaffectation.
     *
     * @param intervention intervention à dissocier
     */
    public void retirerIntervention(Intervention intervention) {
        interventions.remove(intervention);
    }

    /**
     * Calcule le coût annuel d'entretien en pièces détachées pour une année civile donnée (tableau 3.3).
     *
     * @param annee année civile recherchée
     * @return somme du coût des pièces de toutes les interventions de l'année
     */
    public BigDecimal coutEntretien(int annee) {
        return interventions.stream()
                .filter(i -> i.getDateIntervention().getYear() == annee)
                .map(Intervention::coutPieces)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public List<Intervention> getInterventions() {
        return Collections.unmodifiableList(interventions);
    }

    private void validerAttributsCommuns(
            String numeroInventaire,
            String designation,
            String marque,
            String modele,
            LocalDate dateAchat,
            BigDecimal prixAchat,
            Categorie categorie,
            Agriculteur responsable
    ) {
        if (numeroInventaire == null || numeroInventaire.isBlank()) {
            throw new IllegalArgumentException("Le numéro d'inventaire est obligatoire.");
        }
        if (designation == null || designation.isBlank()) {
            throw new IllegalArgumentException("La désignation est obligatoire.");
        }
        if (marque == null || marque.isBlank() || modele == null || modele.isBlank()) {
            throw new IllegalArgumentException("La marque et le modèle sont obligatoires.");
        }
        if (dateAchat == null) {
            throw new IllegalArgumentException("La date d'achat est obligatoire.");
        }
        if (prixAchat == null || prixAchat.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le prix d'achat doit être positif ou nul.");
        }
        if (categorie == null || responsable == null) {
            throw new IllegalArgumentException("La catégorie et le responsable sont obligatoires.");
        }
    }

    public Long getId() {
        return id;
    }

    public String getNumeroInventaire() {
        return numeroInventaire;
    }

    public String getDesignation() {
        return designation;
    }

    public String getMarque() {
        return marque;
    }

    public String getModele() {
        return modele;
    }

    public LocalDate getDateAchat() {
        return dateAchat;
    }

    public BigDecimal getPrixAchat() {
        return prixAchat;
    }

    public EtatMateriel getEtat() {
        return etat;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public Agriculteur getResponsable() {
        return responsable;
    }
}
