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
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires.");
        }
        if (telephone == null || telephone.isBlank()) {
            throw new IllegalArgumentException("Le téléphone est obligatoire.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("L'email est obligatoire.");
        }
        if (exploitation == null) {
            throw new IllegalArgumentException("L'exploitation de rattachement est obligatoire.");
        }
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.email = email;
        exploitation.ajouterMembre(this);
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
