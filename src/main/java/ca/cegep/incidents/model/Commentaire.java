package ca.cegep.incidents.model;

import java.time.LocalDateTime;

/**
 * Commentaire ajouté à un incident.
 */
public record Commentaire(
        Long id,
        String auteur,
        String contenu,
        LocalDateTime dateCreation
) {
}