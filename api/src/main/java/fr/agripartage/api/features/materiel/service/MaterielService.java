package fr.agripartage.api.features.materiel.service;

import fr.agripartage.api.features.adherents.model.Agriculteur;
import fr.agripartage.api.features.adherents.repository.AgriculteurRepository;
import fr.agripartage.api.features.materiel.dto.*;
import fr.agripartage.api.features.materiel.model.*;
import fr.agripartage.api.features.materiel.repository.AutomoteurRepository;
import fr.agripartage.api.features.materiel.repository.CategorieRepository;
import fr.agripartage.api.features.materiel.repository.MaterielRepository;
import fr.agripartage.api.model.enums.EtatMateriel;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service applicatif gérant le parc matériel, les catégories et leurs tarifs annuels (RG4-RG10).
 */
@Service
@Transactional
public class MaterielService {

    private final CategorieRepository categorieRepository;
    private final MaterielRepository materielRepository;
    private final AutomoteurRepository automoteurRepository;
    private final AgriculteurRepository agriculteurRepository;

    public MaterielService(
            CategorieRepository categorieRepository,
            MaterielRepository materielRepository,
            AutomoteurRepository automoteurRepository,
            AgriculteurRepository agriculteurRepository
    ) {
        this.categorieRepository = categorieRepository;
        this.materielRepository = materielRepository;
        this.automoteurRepository = automoteurRepository;
        this.agriculteurRepository = agriculteurRepository;
    }

    /**
     * Crée une nouvelle catégorie de matériel.
     *
     * @param req données de la catégorie
     * @return catégorie créée
     */
    public CategorieResponse creerCategorie(CategorieRequest req) {
        String libelle = req.libelle().trim();
        if (categorieRepository.existsByLibelle(libelle)) {
            throw new IllegalArgumentException("Une catégorie existe déjà avec ce libellé.");
        }
        Categorie categorie = new Categorie(libelle, req.uniteFacturation(), req.avecChauffeurPossible());
        return CategorieResponse.from(categorieRepository.save(categorie));
    }

    /**
     * Met à jour une catégorie existante.
     *
     * @param id  identifiant de la catégorie
     * @param req nouvelles caractéristiques
     * @return catégorie mise à jour
     */
    public CategorieResponse modifierCategorie(Long id, CategorieRequest req) {
        Categorie categorie = chargerCategorie(id);
        String libelle = req.libelle().trim();
        if (categorieRepository.existsByLibelleAndIdNot(libelle, id)) {
            throw new IllegalArgumentException("Une catégorie existe déjà avec ce libellé.");
        }
        categorie.mettreAJour(libelle, req.uniteFacturation(), req.avecChauffeurPossible());
        return CategorieResponse.from(categorieRepository.save(categorie));
    }

    /**
     * Supprime une catégorie si aucun matériel n'y est rattaché.
     *
     * @param id identifiant de la catégorie
     */
    public void supprimerCategorie(Long id) {
        Categorie categorie = chargerCategorie(id);
        if (materielRepository.existsByCategorieId(id)) {
            throw new IllegalStateException("Impossible de supprimer une catégorie utilisée par des matériels.");
        }
        categorieRepository.delete(categorie);
    }

    /**
     * Ajoute un tarif annuel à une catégorie existante (RG9).
     *
     * @param categorieId identifiant de la catégorie
     * @param req         année et tarif HT voté
     * @return catégorie mise à jour avec son nouvel historique tarifaire
     */
    public CategorieResponse ajouterTarif(Long categorieId, TarifRequest req) {
        Categorie categorie = chargerCategorie(categorieId);
        categorie.ajouterTarif(req.annee(), req.tarifHT());
        return CategorieResponse.from(categorieRepository.save(categorie));
    }

    /**
     * Met à jour ou crée le tarif annuel d'une catégorie pour une année donnée (RG9).
     *
     * @param categorieId identifiant de la catégorie
     * @param annee       année civile d'application
     * @param req         nouveau montant HT
     * @return catégorie mise à jour
     */
    public CategorieResponse definirTarif(Long categorieId, int annee, TarifMontantRequest req) {
        Categorie categorie = chargerCategorie(categorieId);
        categorie.definirTarif(annee, req.tarifHT());
        return CategorieResponse.from(categorieRepository.save(categorie));
    }

    /**
     * Retourne le tarif HT applicable pour une catégorie et une année données (RG9).
     *
     * @param categorieId identifiant de la catégorie
     * @param annee       année civile recherchée
     * @return tarif applicable
     */
    @Transactional(readOnly = true)
    public TarifResponse trouverTarifPourAnnee(Long categorieId, int annee) {
        Categorie categorie = chargerCategorie(categorieId);
        BigDecimal tarifHT = categorie.tarifPourAnnee(annee);
        return new TarifResponse(categorie.getId(), categorie.getLibelle(), annee, tarifHT);
    }

    /**
     * Liste toutes les catégories et leurs tarifs annuels.
     *
     * @return liste des catégories
     */
    @Transactional(readOnly = true)
    public List<CategorieResponse> listerCategories() {
        return categorieRepository.findAll().stream()
                .map(CategorieResponse::from)
                .toList();
    }

    /**
     * Consulte une catégorie par son identifiant.
     *
     * @param id identifiant de la catégorie
     * @return catégorie trouvée
     */
    @Transactional(readOnly = true)
    public CategorieResponse trouverCategorie(Long id) {
        return CategorieResponse.from(chargerCategorie(id));
    }

    /**
     * Enregistre un nouveau matériel automoteur (RG4, RG5, RG7, RG8).
     *
     * @param req données de l'automoteur
     * @return matériel créé
     */
    public MaterielResponse creerAutomoteur(AutomoteurRequest req) {
        String numeroInventaire = req.numeroInventaire().trim();
        verifierNumeroInventaireLibre(numeroInventaire, null);
        verifierImmatriculationLibre(req.immatriculation(), null);

        Categorie cat = chargerCategorie(req.categorieId());
        Agriculteur resp = chargerResponsable(req.responsableId());

        Automoteur automoteur = new Automoteur(
                numeroInventaire, req.designation(), req.marque(), req.modele(),
                req.dateAchat(), req.prixAchat(), cat, resp,
                req.puissanceCh(), req.compteurHoraire(), req.immatriculation()
        );
        return MaterielResponse.from(materielRepository.save(automoteur));
    }

    /**
     * Enregistre un nouvel outil attelé (RG4, RG6, RG7, RG8).
     *
     * @param req données de l'outil attelé
     * @return matériel créé
     */
    public MaterielResponse creerOutilAttele(OutilAtteleRequest req) {
        String numeroInventaire = req.numeroInventaire().trim();
        verifierNumeroInventaireLibre(numeroInventaire, null);

        Categorie cat = chargerCategorie(req.categorieId());
        Agriculteur resp = chargerResponsable(req.responsableId());

        OutilAttele outil = new OutilAttele(
                numeroInventaire, req.designation(), req.marque(), req.modele(),
                req.dateAchat(), req.prixAchat(), cat, resp,
                req.largeurTravail(), req.puissanceMinTracteur()
        );
        return MaterielResponse.from(materielRepository.save(outil));
    }

    /**
     * Met à jour les informations d'un matériel automoteur.
     *
     * @param id  identifiant du matériel
     * @param req nouvelles données de l'automoteur
     * @return matériel mis à jour
     */
    public MaterielResponse modifierAutomoteur(Long id, AutomoteurRequest req) {
        Materiel materiel = chargerMateriel(id);
        if (!(materiel instanceof Automoteur automoteur)) {
            throw new IllegalArgumentException("Le matériel " + id + " n'est pas un automoteur.");
        }
        String numeroInventaire = req.numeroInventaire().trim();
        verifierNumeroInventaireLibre(numeroInventaire, id);
        verifierImmatriculationLibre(req.immatriculation(), id);

        Categorie cat = chargerCategorie(req.categorieId());
        Agriculteur resp = chargerResponsable(req.responsableId());

        automoteur.mettreAJour(
                numeroInventaire, req.designation(), req.marque(), req.modele(),
                req.dateAchat(), req.prixAchat(), cat, resp,
                req.puissanceCh(), req.compteurHoraire(), req.immatriculation()
        );
        return MaterielResponse.from(materielRepository.save(automoteur));
    }

    /**
     * Met à jour les informations d'un outil attelé.
     *
     * @param id  identifiant du matériel
     * @param req nouvelles données de l'outil attelé
     * @return matériel mis à jour
     */
    public MaterielResponse modifierOutilAttele(Long id, OutilAtteleRequest req) {
        Materiel materiel = chargerMateriel(id);
        if (!(materiel instanceof OutilAttele outil)) {
            throw new IllegalArgumentException("Le matériel " + id + " n'est pas un outil attelé.");
        }
        String numeroInventaire = req.numeroInventaire().trim();
        verifierNumeroInventaireLibre(numeroInventaire, id);

        Categorie cat = chargerCategorie(req.categorieId());
        Agriculteur resp = chargerResponsable(req.responsableId());

        outil.mettreAJour(
                numeroInventaire, req.designation(), req.marque(), req.modele(),
                req.dateAchat(), req.prixAchat(), cat, resp,
                req.largeurTravail(), req.puissanceMinTracteur()
        );
        return MaterielResponse.from(materielRepository.save(outil));
    }

    /**
     * Modifie l'état opérationnel d'un matériel (RG4).
     *
     * @param materielId identifiant du matériel
     * @param nouvelEtat nouvel état opérationnel
     * @return matériel mis à jour
     */
    public MaterielResponse changerEtat(Long materielId, EtatMateriel nouvelEtat) {
        Materiel materiel = chargerMateriel(materielId);
        materiel.changerEtat(nouvelEtat);
        return MaterielResponse.from(materielRepository.save(materiel));
    }

    /**
     * Met à jour le relevé horaire d'un automoteur (RG5).
     *
     * @param materielId      identifiant de l'automoteur
     * @param nouveauCompteur nouveau relevé du compteur horaire
     * @return automoteur mis à jour
     */
    public MaterielResponse mettreAJourCompteur(Long materielId, BigDecimal nouveauCompteur) {
        Materiel materiel = chargerMateriel(materielId);
        if (!(materiel instanceof Automoteur automoteur)) {
            throw new IllegalArgumentException("Le matériel " + materielId + " n'est pas un automoteur.");
        }
        automoteur.mettreAJourCompteur(nouveauCompteur);
        return MaterielResponse.from(materielRepository.save(automoteur));
    }

    /**
     * Supprime un matériel du parc.
     *
     * @param id identifiant du matériel
     */
    public void supprimerMateriel(Long id) {
        Materiel materiel = chargerMateriel(id);
        materielRepository.delete(materiel);
    }

    /**
     * Liste le parc matériel, éventuellement filtré par état opérationnel.
     *
     * @param etat filtre optionnel sur l'état du matériel
     * @return liste des matériels correspondants
     */
    @Transactional(readOnly = true)
    public List<MaterielResponse> listerMateriels(EtatMateriel etat) {
        List<Materiel> materiels = (etat != null)
                ? materielRepository.findByEtat(etat)
                : materielRepository.findAll();
        return materiels.stream()
                .map(MaterielResponse::from)
                .toList();
    }

    /**
     * Consulte un matériel par son identifiant.
     *
     * @param id identifiant du matériel
     * @return matériel trouvé
     */
    @Transactional(readOnly = true)
    public MaterielResponse trouverMateriel(Long id) {
        return MaterielResponse.from(chargerMateriel(id));
    }

    /**
     * Calcule le coût annuel d'entretien en pièces détachées d'un matériel.
     *
     * @param id    identifiant du matériel
     * @param annee année civile
     * @return coût total des pièces consommées sur l'année
     */
    @Transactional(readOnly = true)
    public java.math.BigDecimal calculerCoutEntretien(Long id, int annee) {
        return chargerMateriel(id).coutEntretien(annee);
    }

    private void verifierNumeroInventaireLibre(String numeroInventaire, Long idExclu) {
        boolean existe = (idExclu == null)
                ? materielRepository.existsByNumeroInventaire(numeroInventaire)
                : materielRepository.existsByNumeroInventaireAndIdNot(numeroInventaire, idExclu);
        if (existe) {
            throw new IllegalArgumentException("Numéro d'inventaire déjà utilisé : " + numeroInventaire);
        }
    }

    private void verifierImmatriculationLibre(String immatriculation, Long idExclu) {
        if (immatriculation == null || immatriculation.isBlank()) {
            return;
        }
        String plaque = immatriculation.trim();
        boolean existe = (idExclu == null)
                ? automoteurRepository.existsByImmatriculation(plaque)
                : automoteurRepository.existsByImmatriculationAndIdNot(plaque, idExclu);
        if (existe) {
            throw new IllegalArgumentException("Immatriculation déjà utilisée : " + plaque);
        }
    }

    private Categorie chargerCategorie(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Catégorie introuvable : " + id));
    }

    private Materiel chargerMateriel(Long id) {
        return materielRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Matériel introuvable : " + id));
    }

    private Agriculteur chargerResponsable(Long id) {
        return agriculteurRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agriculteur responsable introuvable : " + id));
    }
}
