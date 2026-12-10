package ca.cegep.incidents.controller;

import ca.cegep.incidents.service.ExportCsvService;
import ca.cegep.incidents.service.FiltrageIncidentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/** Téléchargement du rapport des incidents, avec les filtres existants. */
@RestController
@RequestMapping("/api/incidents")
public class ExportCsvController {
    private final FiltrageIncidentService filtrageService;
    private final ExportCsvService exportCsvService;

    public ExportCsvController(FiltrageIncidentService filtrageService, ExportCsvService exportCsvService) {
        this.filtrageService = filtrageService;
        this.exportCsvService = exportCsvService;
    }

    @GetMapping(value = "/export", produces = "text/csv")
    public ResponseEntity<byte[]> exporter(
            @RequestParam(name = "localId", required = false) Long localId,
            @RequestParam(name = "priorite", required = false) String priorite,
            @RequestParam(name = "statut", required = false) String statut,
            @RequestParam(name = "dateDebut", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(name = "dateFin", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(name = "recherche", required = false) String recherche) {
        var incidents = filtrageService.lister(localId, priorite, statut, dateDebut, dateFin, recherche);
        byte[] contenu = exportCsvService.exporter(incidents).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"incidents.csv\"")
                .body(contenu);
    }
}
