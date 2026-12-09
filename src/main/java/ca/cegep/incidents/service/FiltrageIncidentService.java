package ca.cegep.incidents.service;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.PosteRepository;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Recherche en lecture seule des incidents, avec des critères facultatifs et cumulables. */
@Service
public class FiltrageIncidentService {
    private static final Set<String> PRIORITES = Set.of("BASSE", "MOYENNE", "HAUTE");
    private static final Set<String> STATUTS = Set.of("OUVERT", "ASSIGNE", "EN_COURS", "RESOLU", "FERME");
    private static final Pattern ACCENTS = Pattern.compile("\\p{M}+");

    private final IncidentService incidentService;
    private final PosteRepository posteRepository;

    public FiltrageIncidentService(IncidentService incidentService, PosteRepository posteRepository) {
        this.incidentService = incidentService;
        this.posteRepository = posteRepository;
    }

    public List<Incident> lister(Long localId, String priorite, String statut,
                                 LocalDate dateDebut, LocalDate dateFin, String recherche) {
        validerFiltres(localId, priorite, statut, dateDebut, dateFin);
        Set<Long> postesDuLocal = localId == null ? Set.of() : posteRepository.findByLocalId(localId)
                .stream().map(Poste::getId).collect(Collectors.toSet());
        String terme = normaliser(recherche);

        return incidentService.lister().stream()
                .filter(i -> localId == null || postesDuLocal.contains(i.getPosteId()))
                .filter(i -> priorite == null || priorite.equals(i.getPriorite()))
                .filter(i -> statut == null || statut.equals(i.getStatut()))
                .filter(i -> correspondPeriode(i, dateDebut, dateFin))
                .filter(i -> terme.isEmpty() || normaliser(i.getDescription()).contains(terme))
                .toList();
    }

    private static void validerFiltres(Long localId, String priorite, String statut,
                                       LocalDate dateDebut, LocalDate dateFin) {
        if (localId != null && localId <= 0) {
            throw new IllegalArgumentException("Le localId doit être positif");
        }
        if (priorite != null && !PRIORITES.contains(priorite)) {
            throw new IllegalArgumentException("Priorité de filtrage invalide");
        }
        if (statut != null && !STATUTS.contains(statut)) {
            throw new IllegalArgumentException("Statut de filtrage invalide");
        }
        if (dateDebut != null && dateFin != null && dateDebut.isAfter(dateFin)) {
            throw new IllegalArgumentException("La date de début doit précéder ou égaler la date de fin");
        }
    }

    private static boolean correspondPeriode(Incident incident, LocalDate debut, LocalDate fin) {
        if (debut == null && fin == null) {
            return true;
        }
        if (incident.getDateSignalement() == null) {
            return false;
        }
        LocalDate date = incident.getDateSignalement().toLocalDate();
        return (debut == null || !date.isBefore(debut)) && (fin == null || !date.isAfter(fin));
    }

    private static String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        String decompose = Normalizer.normalize(texte, Normalizer.Form.NFD);
        return ACCENTS.matcher(decompose).replaceAll("").toLowerCase(Locale.ROOT).strip();
    }
}
