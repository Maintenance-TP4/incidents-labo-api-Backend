package ca.cegep.incidents.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ca.cegep.incidents.model.Commentaire;
import ca.cegep.incidents.model.HistoriqueStatut;
import ca.cegep.incidents.model.StatistiquesLocal;
import ca.cegep.incidents.service.IncidentSuiviService;

/**
 * Endpoints REST pour le suivi des incidents.
 */
@RestController
@RequestMapping("/api")
public class IncidentSuiviController {

    private final IncidentSuiviService service;

    public IncidentSuiviController(
            IncidentSuiviService service) {

        this.service = service;
    }

    /**
     * Consulte l'historique des statuts.
     */
    @GetMapping("/incidents/{id}/historique")
    public List<HistoriqueStatut> historique(
            @PathVariable Long id) {

        return service.historique(id);
    }

    /**
     * Consulte les commentaires.
     */
    @GetMapping("/incidents/{id}/commentaires")
    public List<Commentaire> commentaires(
            @PathVariable Long id) {

        return service.commentaires(id);
    }

    /**
     * Ajoute un commentaire.
     */
    @PostMapping("/incidents/{id}/commentaires")
    @ResponseStatus(HttpStatus.CREATED)
    public Commentaire ajouterCommentaire(
            @PathVariable Long id,
            @RequestBody Map<String, String> corps) {

        return service.ajouterCommentaire(
                id,
                corps.get("auteur"),
                corps.get("contenu")
        );
    }

    /**
     * Consulte les statistiques d'un local.
     */
    @GetMapping("/locaux/{id}/statistiques")
    public StatistiquesLocal statistiques(
            @PathVariable Long id) {

        return service.statistiques(id);
    }
}