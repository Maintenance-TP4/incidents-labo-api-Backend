package ca.cegep.incidents.model;

import java.time.LocalDateTime;

/**
 * Représente un changement de statut d'un incident.
 */
public record HistoriqueStatut(
        Statut ancienStatut,
        Statut nouveauStatut,
        LocalDateTime dateModification
) {
}