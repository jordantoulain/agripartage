package fr.agripartage.api.features.atelier.repository;

import fr.agripartage.api.features.atelier.model.Piece;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux données du stock de pièces détachées de l'atelier.
 */
public interface PieceRepository extends JpaRepository<Piece, Long> {

    /**
     * Vérifie si une référence fournisseur existe déjà.
     *
     * @param referenceFournisseur référence catalogue fournisseur
     * @return vrai si la référence existe déjà
     */
    boolean existsByReferenceFournisseur(String referenceFournisseur);

    /**
     * Vérifie si une autre pièce possède déjà cette référence fournisseur.
     *
     * @param referenceFournisseur référence catalogue fournisseur
     * @param id                   identifiant de la pièce exclue
     * @return vrai si une autre pièce utilise cette référence
     */
    boolean existsByReferenceFournisseurAndIdNot(String referenceFournisseur, Long id);
}
