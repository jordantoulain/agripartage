package fr.agripartage.api.features.adherents.dto;

import fr.agripartage.api.features.adherents.model.Agriculteur;

/**
 * Représentation API d'un agriculteur membre d'une exploitation.
 */
public record AgriculteurResponse(
        Long id,
        String nom,
        String prenom,
        String telephone,
        String email,
        Long exploitationId
) {
    public static AgriculteurResponse from(Agriculteur a) {
        return new AgriculteurResponse(
                a.getId(), a.getNom(), a.getPrenom(),
                a.getTelephone(), a.getEmail(), a.getExploitation().getId()
        );
    }
}
