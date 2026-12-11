package ca.cegep.incidents.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.service.FiltrageIncidentService;
import ca.cegep.incidents.service.IncidentService;

/** Contrôleur REST des incidents. */
@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService service;
    private final FiltrageIncidentService filtrageService;

    public IncidentController(
            IncidentService service,
            FiltrageIncidentService filtrageService) {
        this.service = service;
        this.filtrageService = filtrageService;
    }

    @GetMapping
    public List<Incident> lister(
            @RequestParam(name = "localId", required = false) Long localId,
            @RequestParam(name = "priorite", required = false) String priorite,
            @RequestParam(name = "statut", required = false) String statut,
            @RequestParam(name = "dateDebut", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(name = "dateFin", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(name = "recherche", required = false) String recherche) {

        return filtrageService.lister(
                localId, priorite, statut,
                dateDebut, dateFin, recherche);
    }

    @GetMapping("/{id}")
    public Incident trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Incident creer(@RequestBody Map<String, Object> corps) {

        String description = (String) corps.get("description");
        Priorite priorite = convertirPriorite(corps.get("priorite"));
        Long posteId = convertirPosteId(corps.get("posteId"));
        String technicienAssigne = (String) corps.get("technicienAssigne");

        return service.creer(
                description, priorite, posteId, technicienAssigne);
    }

    @PutMapping("/{id}")
    public Incident modifier(
            @PathVariable Long id,
            @RequestBody Map<String, Object> corps) {

        String description = (String) corps.get("description");
        Priorite priorite = convertirPriorite(corps.get("priorite"));
        Long posteId = convertirPosteId(corps.get("posteId"));
        String technicienAssigne = (String) corps.get("technicienAssigne");

        return service.modifier(
                id, description, priorite, posteId, technicienAssigne);
    }

    /** Convertit la priorité reçue du frontend. */
    private Priorite convertirPriorite(Object valeur) {

        if (valeur == null || valeur.toString().isBlank()) {
            return null;
        }

        try {
            return Priorite.valueOf(
                    valeur.toString().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Priorité invalide : " + valeur
                            + ". Valeurs acceptées : HAUTE, MOYENNE, BASSE");
        }
    }

    /** Convertit le statut reçu du frontend. */
    private Statut convertirStatut(String valeur) {

        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(
                    "Le statut est obligatoire");
        }

        try {
            return Statut.valueOf(
                    valeur.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Statut invalide : " + valeur);
        }
    }

    /** Évite une NullPointerException lorsque posteId est absent. */
    private Long convertirPosteId(Object valeur) {

        if (valeur == null) {
            throw new IllegalArgumentException(
                    "Le posteId est obligatoire");
        }

        try {
            return Long.valueOf(valeur.toString());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Le posteId est invalide");
        }
    }

    @PatchMapping("/{id}/statut")
    public Incident changerStatut(
            @PathVariable Long id,
            @RequestBody Map<String, String> corps) {

        return service.changerStatut(
                id, convertirStatut(corps.get("statut")));
    }

    @PatchMapping("/{id}/assigner")
    public Incident assignerTechnicien(
            @PathVariable Long id,
            @RequestBody Map<String, String> corps) {

        return service.assignerTechnicien(
                id, corps.get("technicien"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @GetMapping("/{id}/delai-cible")
    public Map<String, Integer> delaiCible(
            @PathVariable Long id,
            @RequestParam int heuresEcoulees) {

        Incident incident = service.trouver(id);

        return Map.of(
                "delaiCibleHeures",
                service.calculerDelaiCibleHeures(
                        incident.getPriorite(), heuresEcoulees));
    }
}