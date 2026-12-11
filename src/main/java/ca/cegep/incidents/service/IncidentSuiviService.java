package ca.cegep.incidents.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import ca.cegep.incidents.model.Commentaire;
import ca.cegep.incidents.model.HistoriqueStatut;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.StatistiquesLocal;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;

@Service
public class IncidentSuiviService {

    private final IncidentService incidentService;
    private final IncidentRepository incidentRepository;
    private final LocalService localService;
    private final PosteRepository posteRepository;

    public IncidentSuiviService(
            IncidentService incidentService,
            IncidentRepository incidentRepository,
            LocalService localService,
            PosteRepository posteRepository) {

        this.incidentService = incidentService;
        this.incidentRepository = incidentRepository;
        this.localService = localService;
        this.posteRepository = posteRepository;
    }

    /**
     * Retourne l'historique d'un incident.
     */
    public List<HistoriqueStatut> historique(Long incidentId) {

        return incidentService.trouver(incidentId)
                .getHistorique();
    }

    /**
     * Retourne les commentaires d'un incident.
     */
    public List<Commentaire> commentaires(Long incidentId) {

        return incidentService.trouver(incidentId)
                .getCommentaires();
    }

    /**
     * Ajoute un commentaire à un incident existant.
     */
    public Commentaire ajouterCommentaire(
            Long incidentId,
            String auteur,
            String contenu) {

        Incident incident = incidentService.trouver(incidentId);

        Commentaire commentaire =
                incident.ajouterCommentaire(auteur, contenu);

        incidentRepository.save(incident);

        return commentaire;
    }

    /**
     * Calcule les statistiques d'un local.
     */
    public StatistiquesLocal statistiques(Long localId) {

        Local local = localService.trouver(localId);

        Set<Long> postes = posteRepository
                .findByLocalId(localId)
                .stream()
                .map(Poste::getId)
                .collect(Collectors.toSet());

        List<Incident> incidents = incidentService.lister()
                .stream()
                .filter(i -> postes.contains(i.getPosteId()))
                .toList();

        long prioriteHaute = incidents.stream()
                .filter(i -> i.getPriorite() == Priorite.HAUTE)
                .count();

        return new StatistiquesLocal(
                local.getId(),
                local.getNom(),
                postes.size(),
                incidents.size(),
                compterStatut(incidents, Statut.OUVERT),
                compterStatut(incidents, Statut.ASSIGNE),
                compterStatut(incidents, Statut.EN_COURS),
                compterStatut(incidents, Statut.RESOLU),
                compterStatut(incidents, Statut.FERME),
                prioriteHaute
        );
    }

    private long compterStatut(
            List<Incident> incidents,
            Statut statut) {

        return incidents.stream()
                .filter(i -> i.getStatut() == statut)
                .count();
    }
}