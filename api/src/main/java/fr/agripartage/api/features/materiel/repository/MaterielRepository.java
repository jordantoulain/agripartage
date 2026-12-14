package fr.agripartage.api.features.materiel.repository;

import fr.agripartage.api.features.materiel.model.Materiel;
import fr.agripartage.api.model.enums.EtatMateriel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Accès aux données du parc matériel (automoteurs et outils attelés).
 */
public interface MaterielRepository extends JpaRepository<Materiel, Long> {

    /**
     * Vérifie si un matériel utilise déjà ce numéro d'inventaire.
     *
     * @param numeroInventaire code d'inventaire recherché
     * @return vrai si le numéro d'inventaire est déjà attribué
     */
    boolean existsByNumeroInventaire(String numeroInventaire);

    /**
     * Vérifie si un autre matériel utilise déjà ce numéro d'inventaire.
     *
     * @param numeroInventaire code d'inventaire recherché
     * @param id               identifiant du matériel exclu
     * @return vrai si un autre matériel possède ce numéro d'inventaire
     */
    boolean existsByNumeroInventaireAndIdNot(String numeroInventaire, Long id);

    /**
     * Vérifie si au moins un matériel appartient à la catégorie donnée.
     *
     * @param categorieId identifiant de la catégorie
     * @return vrai si la catégorie est référencée par au moins un matériel
     */
    boolean existsByCategorieId(Long categorieId);

    /**
     * Vérifie si un agriculteur est responsable d'au moins un matériel.
     *
     * @param responsableId identifiant de l'agriculteur responsable
     * @return vrai si au moins un matériel est sous sa responsabilité
     */
    boolean existsByResponsableId(Long responsableId);

    /**
     * Vérifie si au moins un membre d'une exploitation est responsable d'un matériel.
     *
     * @param exploitationId identifiant de l'exploitation
     * @return vrai si au moins un matériel dépend d'un agriculteur de cette exploitation
     */
    boolean existsByResponsableExploitationId(Long exploitationId);

    /**
     * Liste les matériels ayant un état opérationnel donné.
     *
     * @param etat état recherché
     * @return liste des matériels correspondants
     */
    List<Materiel> findByEtat(EtatMateriel etat);
}
