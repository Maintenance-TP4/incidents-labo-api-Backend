package ca.cegep.incidents.repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;

/**
 * Accès aux données des incidents.
 * Les incidents sont conservés en mémoire
 * et sont perdus à l'arrêt de l'application.
 */
@Repository
public class IncidentRepository {

    private final Map<Long, Incident> incidents =
            new LinkedHashMap<>();

    private long prochainId = 1;

    /** Initialise les données de démonstration. */
    public IncidentRepository() {

        save(new Incident(
                null,
                "L'écran ne s'allume plus",
                Priorite.HAUTE,
                Statut.OUVERT,
                3L,
                LocalDateTime.now().minusDays(2),
                null
        ));

        save(new Incident(
                null,
                "La souris fonctionne de façon intermittente",
                Priorite.BASSE,
                Statut.OUVERT,
                1L,
                LocalDateTime.now().minusHours(5),
                null
        ));
    }

    /** Retourne tous les incidents. */
    public List<Incident> findAll() {
        return new ArrayList<>(incidents.values());
    }

    /** Recherche un incident par son identifiant. */
    public Optional<Incident> findById(Long id) {
        return Optional.ofNullable(incidents.get(id));
    }

    /** Enregistre ou met à jour un incident. */
    public Incident save(Incident incident) {

        if (incident.getId() == null) {
            incident.setId(prochainId++);
        }

        incidents.put(incident.getId(), incident);

        return incident;
    }

    /** Supprime un incident. */
    public void deleteById(Long id) {
        incidents.remove(id);
    }
}