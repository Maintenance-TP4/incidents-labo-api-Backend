
package ca.cegep.incidents.service;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import ca.cegep.incidents.model.Incident;

/** Produit un rapport CSV UTF-8 lisible dans un tableur. */
@Service
public class ExportCsvService {

    private static final String ENTETE =
            "id;description;priorite;statut;posteId;dateSignalement;technicienAssigne\r\n";

    private static final Pattern FORMULE =
            Pattern.compile("^[\\s\\p{Z}]*[=+@-]");

    public String exporter(List<Incident> incidents) {

        StringBuilder csv = new StringBuilder("\uFEFF").append(ENTETE);

        for (Incident incident : incidents) {

            csv.append(String.join(";",
                    cellule(incident.getId()),
                    cellule(incident.getDescription()),

                    // Conversion explicite de l'enum Priorite en texte.
                    cellule(incident.getPriorite() == null
                            ? null
                            : incident.getPriorite().name()),

                    cellule(incident.getStatut()),
                    cellule(incident.getPosteId()),
                    cellule(incident.getDateSignalement()),
                    cellule(incident.getTechnicienAssigne())))
                    .append("\r\n");
        }

        return csv.toString();
    }

    private static String cellule(Object valeur) {

        String texte = valeur == null ? "" : valeur.toString();

        // Empêche l'interprétation des champs saisis comme des formules de tableur.
        if (FORMULE.matcher(texte).find() || texte.startsWith("\t")
                || texte.startsWith("\r") || texte.startsWith("\n")) {
            texte = "'" + texte;
        }

        return "\"" + texte.replace("\"", "\"\"") + "\"";
    }
}
