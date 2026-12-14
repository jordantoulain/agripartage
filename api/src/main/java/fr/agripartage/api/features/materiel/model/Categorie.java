package fr.agripartage.api.features.materiel.model;

import fr.agripartage.api.model.enums.UniteFacturation;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Catégorie de matériel portant l'unité de facturation et ses tarifs annuels (RG8-RG10).
 */
@Entity
@Table(name = "categorie")
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String libelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UniteFacturation uniteFacturation;

    @Column(nullable = false)
    private boolean avecChauffeurPossible;

    @OneToMany(mappedBy = "categorie", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Tarif> tarifs = new ArrayList<>();

    protected Categorie() {
        // Constructeur requis par JPA
    }

    /**
     * Crée une nouvelle catégorie de matériel.
     *
     * @param libelle               libellé unique de la catégorie
     * @param uniteFacturation      unité de facturation commune aux matériels de la catégorie
     * @param avecChauffeurPossible indique si une prestation avec chauffeur salarié est possible
     */
    public Categorie(String libelle, UniteFacturation uniteFacturation, boolean avecChauffeurPossible) {
        validerChamps(libelle, uniteFacturation);
        this.libelle = libelle.trim();
        this.uniteFacturation = uniteFacturation;
        this.avecChauffeurPossible = avecChauffeurPossible;
    }

    /**
     * Met à jour les caractéristiques de la catégorie.
     *
     * @param libelle               nouveau libellé unique
     * @param uniteFacturation      nouvelle unité de facturation
     * @param avecChauffeurPossible possibilité d'affecter un chauffeur
     */
    public void mettreAJour(String libelle, UniteFacturation uniteFacturation, boolean avecChauffeurPossible) {
        validerChamps(libelle, uniteFacturation);
        this.libelle = libelle.trim();
        this.uniteFacturation = uniteFacturation;
        this.avecChauffeurPossible = avecChauffeurPossible;
    }

    /**
     * Ajoute un tarif annuel en vérifiant l'unicité de l'année pour cette catégorie (RG9).
     *
     * @param annee   année civile d'application
     * @param tarifHT montant unitaire hors taxes strictement positif
     * @return le tarif créé et rattaché à la catégorie
     */
    public Tarif ajouterTarif(int annee, BigDecimal tarifHT) {
        boolean existeDeja = tarifs.stream().anyMatch(t -> t.getAnnee() == annee);
        if (existeDeja) {
            throw new IllegalArgumentException("Un tarif existe déjà pour l'année " + annee + ".");
        }
        Tarif tarif = new Tarif(annee, tarifHT, this);
        tarifs.add(tarif);
        return tarif;
    }

    /**
     * Met à jour le tarif HT d'une année existante ou le crée s'il n'existe pas encore (RG9).
     *
     * @param annee   année civile d'application
     * @param tarifHT montant unitaire hors taxes strictement positif
     * @return le tarif mis à jour ou créé
     */
    public Tarif definirTarif(int annee, BigDecimal tarifHT) {
        if (annee < 2000 || annee > 2100) {
            throw new IllegalArgumentException("Année de tarif invalide : " + annee);
        }
        return tarifs.stream()
                .filter(t -> t.getAnnee() == annee)
                .findFirst()
                .map(t -> {
                    t.mettreAJourTarifHT(tarifHT);
                    return t;
                })
                .orElseGet(() -> ajouterTarif(annee, tarifHT));
    }

    /**
     * Retourne le tarif HT applicable pour une année civile donnée (RG9, RG28).
     *
     * @param annee année civile recherchée
     * @return tarif HT voté pour l'année
     */
    public BigDecimal tarifPourAnnee(int annee) {
        return tarifs.stream()
                .filter(t -> t.getAnnee() == annee)
                .map(Tarif::getTarifHT)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Aucun tarif voté pour la catégorie " + libelle + " en " + annee));
    }

    private void validerChamps(String libelle, UniteFacturation uniteFacturation) {
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException("Le libellé de la catégorie est obligatoire.");
        }
        if (uniteFacturation == null) {
            throw new IllegalArgumentException("L'unité de facturation est obligatoire.");
        }
    }

    public Long getId() {
        return id;
    }

    public String getLibelle() {
        return libelle;
    }

    public UniteFacturation getUniteFacturation() {
        return uniteFacturation;
    }

    public boolean isAvecChauffeurPossible() {
        return avecChauffeurPossible;
    }

    public List<Tarif> getTarifs() {
        return Collections.unmodifiableList(tarifs);
    }
}
