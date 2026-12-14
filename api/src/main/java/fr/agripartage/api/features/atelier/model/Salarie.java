package fr.agripartage.api.features.atelier.model;

import fr.agripartage.api.model.enums.PosteSalarie;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Salarié de la CUMA (chauffeur-mécanicien ou mécanicien d'atelier, RG20).
 */
@Entity
@Table(name = "salarie")
public class Salarie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String matricule;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(nullable = false)
    private LocalDate dateEmbauche;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PosteSalarie poste;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal tauxHoraireFacturation;

    protected Salarie() {
        // Constructeur requis par JPA
    }

    /**
     * Crée un salarié de la CUMA (RG20).
     *
     * @param matricule              matricule unique interne
     * @param nom                    nom de famille
     * @param prenom                 prénom
     * @param dateEmbauche           date d'embauche
     * @param poste                  poste occupé
     * @param tauxHoraireFacturation taux horaire HT de facturation (> 0)
     */
    public Salarie(
            String matricule,
            String nom,
            String prenom,
            LocalDate dateEmbauche,
            PosteSalarie poste,
            BigDecimal tauxHoraireFacturation
    ) {
        validerChamps(matricule, nom, prenom, dateEmbauche, poste, tauxHoraireFacturation);
        this.matricule = matricule.trim();
        this.nom = nom.trim();
        this.prenom = prenom.trim();
        this.dateEmbauche = dateEmbauche;
        this.poste = poste;
        this.tauxHoraireFacturation = tauxHoraireFacturation;
    }

    /**
     * Met à jour les informations d'un salarié.
     *
     * @param matricule              matricule unique
     * @param nom                    nom de famille
     * @param prenom                 prénom
     * @param dateEmbauche           date d'embauche
     * @param poste                  poste occupé
     * @param tauxHoraireFacturation nouveau taux horaire HT (> 0)
     */
    public void mettreAJour(
            String matricule,
            String nom,
            String prenom,
            LocalDate dateEmbauche,
            PosteSalarie poste,
            BigDecimal tauxHoraireFacturation
    ) {
        validerChamps(matricule, nom, prenom, dateEmbauche, poste, tauxHoraireFacturation);
        this.matricule = matricule.trim();
        this.nom = nom.trim();
        this.prenom = prenom.trim();
        this.dateEmbauche = dateEmbauche;
        this.poste = poste;
        this.tauxHoraireFacturation = tauxHoraireFacturation;
    }

    private void validerChamps(
            String matricule,
            String nom,
            String prenom,
            LocalDate dateEmbauche,
            PosteSalarie poste,
            BigDecimal tauxHoraireFacturation
    ) {
        if (matricule == null || matricule.isBlank()) {
            throw new IllegalArgumentException("Le matricule est obligatoire.");
        }
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires.");
        }
        if (dateEmbauche == null || poste == null) {
            throw new IllegalArgumentException("La date d'embauche et le poste sont obligatoires.");
        }
        if (tauxHoraireFacturation == null || tauxHoraireFacturation.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le taux horaire doit être strictement positif.");
        }
    }

    public Long getId() {
        return id;
    }

    public String getMatricule() {
        return matricule;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public LocalDate getDateEmbauche() {
        return dateEmbauche;
    }

    public PosteSalarie getPoste() {
        return poste;
    }

    public BigDecimal getTauxHoraireFacturation() {
        return tauxHoraireFacturation;
    }
}
