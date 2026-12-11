package ca.cegep.incidents.model;

/**
 * Statistiques des incidents associés à un local.
 */
public record StatistiquesLocal(
        Long localId,
        String nomLocal,
        long nombrePostes,
        long totalIncidents,
        long incidentsOuverts,
        long incidentsAssignes,
        long incidentsEnCours,
        long incidentsResolus,
        long incidentsFermes,
        long incidentsPrioriteHaute,
        Double tempsMoyenResolutionHeures,
        Long postePlusSignaleId
) {
}