package ca.cegep.incidents.service;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.PosteRepository;

/**
 * Recherche des incidents avec des critères
 * facultatifs et cumulables.
 */
@Service
public class FiltrageIncidentService {

    private static final Pattern ACCENTS =
            Pattern.compile("\\p{M}+");

    private final IncidentService incidentService;
    private final PosteRepository posteRepository;

    public FiltrageIncidentService(
            IncidentService incidentService,
            PosteRepository posteRepository) {

        this.incidentService = incidentService;
        this.posteRepository = posteRepository;
    }

    public List<Incident> lister(
            Long localId,
            String priorite,
            String statut,
            LocalDate dateDebut,
            LocalDate dateFin,
            String recherche) {

        Priorite prioriteFiltre = convertirPriorite(priorite);
        Statut statutFiltre = convertirStatut(statut);

        validerFiltres(localId, dateDebut, dateFin);

        Set<Long> postesDuLocal = localId == null
                ? Set.of()
                : posteRepository.findByLocalId(localId)
                        .stream()
                        .map(Poste::getId)
                        .collect(Collectors.toSet());

        String terme = normaliser(recherche);

        return incidentService.lister().stream()

                // Filtrage par local.
                .filter(i -> localId == null
                        || postesDuLocal.contains(i.getPosteId()))

                // Filtrage par priorité.
                .filter(i -> prioriteFiltre == null
                        || prioriteFiltre == i.getPriorite())

                // Filtrage par statut.
                .filter(i -> statutFiltre == null
                        || statutFiltre == i.getStatut())

                // Filtrage par période.
                .filter(i -> correspondPeriode(
                        i, dateDebut, dateFin))

                // Recherche textuelle.
                .filter(i -> terme.isEmpty()
                        || normaliser(i.getDescription())
                                .contains(terme))

                .toList();
    }

    /** Convertit la priorité reçue de l'API. */
    private static Priorite convertirPriorite(String priorite) {

        if (priorite == null) {
            return null;
        }

        try {
            return Priorite.valueOf(priorite);

        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Priorité de filtrage invalide");
        }
    }

    /** Convertit le statut reçu de l'API. */
    private static Statut convertirStatut(String statut) {

        if (statut == null) {
            return null;
        }

        try {
            return Statut.valueOf(statut);

        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Statut de filtrage invalide");
        }
    }

    /** Vérifie la validité des critères de filtrage. */
    private static void validerFiltres(
            Long localId,
            LocalDate dateDebut,
            LocalDate dateFin) {

        if (localId != null && localId <= 0) {
            throw new IllegalArgumentException(
                    "Le localId doit être positif");
        }

        if (dateDebut != null && dateFin != null
                && dateDebut.isAfter(dateFin)) {

            throw new IllegalArgumentException(
                    "La date de début doit précéder ou égaler la date de fin");
        }
    }

    /** Vérifie si un incident appartient à la période demandée. */
    private static boolean correspondPeriode(
            Incident incident,
            LocalDate debut,
            LocalDate fin) {

        if (debut == null && fin == null) {
            return true;
        }

        if (incident.getDateSignalement() == null) {
            return false;
        }

        LocalDate date =
                incident.getDateSignalement().toLocalDate();

        return (debut == null || !date.isBefore(debut))
                && (fin == null || !date.isAfter(fin));
    }

    /** Normalise le texte pour ignorer les accents et la casse. */
    private static String normaliser(String texte) {

        if (texte == null) {
            return "";
        }

        String decompose = Normalizer.normalize(
                texte, Normalizer.Form.NFD);

        return ACCENTS.matcher(decompose)
                .replaceAll("")
                .toLowerCase(Locale.ROOT)
                .strip();
    }
}