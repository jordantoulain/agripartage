package fr.agripartage.api.features.adherents.model;

import jakarta.persistence.*;

/**
 * Personne physique membre d'une exploitation adhérente (RG2).
 */
@Entity
@Table(name = "agriculteur")
public class Agriculteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(nullable = false, length = 15)
    private String telephone;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_exploitation", nullable = false)
    private Exploitation exploitation;

    protected Agriculteur() {
        // Constructeur requis par JPA
    }

    public Agriculteur(String nom, String prenom, String telephone, String email, Exploitation exploitation) {
        validerChamps(nom, prenom, telephone, email);
        if (exploitation == null) {
            throw new IllegalArgumentException("L'exploitation de rattachement est obligatoire.");
        }
        this.nom = nom.trim();
        this.prenom = prenom.trim();
        this.telephone = telephone.trim();
        this.email = email.trim();
        exploitation.ajouterMembre(this);
    }

    /**
     * Met à jour les coordonnées d'un agriculteur membre (RG2).
     *
     * @param nom       nom de famille
     * @param prenom    prénom
     * @param telephone numéro de téléphone
     * @param email     adresse email unique
     */
    public void mettreAJour(String nom, String prenom, String telephone, String email) {
        validerChamps(nom, prenom, telephone, email);
        this.nom = nom.trim();
        this.prenom = prenom.trim();
        this.telephone = telephone.trim();
        this.email = email.trim();
    }

    private void validerChamps(String nom, String prenom, String telephone, String email) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires.");
        }
        if (telephone == null || telephone.isBlank()) {
            throw new IllegalArgumentException("Le téléphone est obligatoire.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("L'email est obligatoire.");
        }
    }

    void setExploitation(Exploitation exploitation) {
        this.exploitation = exploitation;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }
    public String getEmail() { return email; }
    public Exploitation getExploitation() { return exploitation; }
}
