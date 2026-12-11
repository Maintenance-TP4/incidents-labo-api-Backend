package ca.cegep.incidents.model;

/**
 * Représente les statuts possibles d'un incident.
 * Corrige le code smell Primitive Obsession.
 */
public enum Statut {

    OUVERT,
    ASSIGNE,
    EN_COURS,
    RESOLU,
    FERME

}