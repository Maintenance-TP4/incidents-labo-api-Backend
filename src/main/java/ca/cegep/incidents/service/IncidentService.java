package ca.cegep.incidents.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;

/** Logique métier des incidents. */
@Service
public class IncidentService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(IncidentService.class);

    // Correction du code smell Magic Numbers.
    private static final int FACTEUR_PRIORITE_HAUTE = 2;
    private static final int FACTEUR_PRIORITE_MOYENNE = 1;
    private static final int FACTEUR_PRIORITE_BASSE = 2;

    private static final int DELAI_MAX_HAUTE = 4;
    private static final int DELAI_MAX_MOYENNE = 24;
    private static final int DELAI_MAX_BASSE = 72;

    private final IncidentRepository repository;
    private final PosteRepository posteRepository;

    public IncidentService(
            IncidentRepository repository,
            PosteRepository posteRepository) {
        this.repository = repository;
        this.posteRepository = posteRepository;
    }

    public List<Incident> lister() {
        return repository.findAll();
    }

    public Incident trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RessourceIntrouvableException("Incident", id));
    }

    /** Vérifie que le poste associé existe. */
    private void verifierPosteExiste(Long posteId) {
        posteRepository.findById(posteId)
                .orElseThrow(() ->
                        new RessourceIntrouvableException("Poste", posteId));
    }

    /** Centralise les validations communes à la création et modification. */
    private void validerIncident(
            String description,
            Priorite priorite,
            Long posteId) {

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "La description est obligatoire");
        }

        if (priorite == null) {
            throw new IllegalArgumentException(
                    "La priorité est obligatoire");
        }

        if (posteId == null) {
            throw new IllegalArgumentException(
                    "Le posteId est obligatoire");
        }

        verifierPosteExiste(posteId);
    }

    /** Crée un incident avec le statut OUVERT. */
    public Incident creer(
            String description,
            Priorite priorite,
            Long posteId,
            String technicienAssigne) {

        validerIncident(description, priorite, posteId);

        Incident incident = new Incident(
                null,
                description,
                priorite,
                Statut.OUVERT,
                posteId,
                LocalDateTime.now(),
                technicienAssigne
        );

        return repository.save(incident);
    }

    /** Modifie un incident existant. */
    public Incident modifier(
            Long id,
            String description,
            Priorite priorite,
            Long posteId,
            String technicienAssigne) {

        Incident incident = trouver(id);

        validerIncident(description, priorite, posteId);

        incident.setDescription(description);
        incident.setPriorite(priorite);
        incident.setPosteId(posteId);
        incident.setTechnicienAssigne(technicienAssigne);

        return repository.save(incident);
    }

    public void supprimer(Long id) {
        trouver(id);
        repository.deleteById(id);
    }

    /** Empêche la modification du statut d'un incident fermé. */
    private void verifierIncidentNonFerme(Incident incident) {

        if (incident.getStatut() == Statut.FERME) {
            throw new IllegalStateException(
                    "Impossible de modifier le statut d'un incident fermé");
        }
    }

    /**
     * Correction du Primitive Obsession :
     * utilise désormais l'enum Statut.
     */
    public Incident changerStatut(Long id, Statut nouveauStatut) {

        Incident incident = trouver(id);

        verifierIncidentNonFerme(incident);

        if (nouveauStatut == null) {
            throw new IllegalArgumentException(
                    "Le statut est obligatoire");
        }

        incident.setStatut(nouveauStatut);

        return repository.save(incident);
    }

    /**
     * Correction du Long Method :
     * chaque responsabilité est déléguée à une méthode dédiée.
     */
    public Incident assignerTechnicien(Long id, String technicien) {

        Incident incident = trouver(id);

        verifierIncidentNonFerme(incident);
        validerNomTechnicien(technicien);

        String nomFormate = formaterNomTechnicien(technicien);

        incident.setTechnicienAssigne(nomFormate);

        mettreAJourStatutApresAssignation(incident);
        journaliserAssignation(incident);

        return repository.save(incident);
    }

    private void validerNomTechnicien(String technicien) {

        if (technicien == null || technicien.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom du technicien est obligatoire");
        }
    }

    private String formaterNomTechnicien(String technicien) {

        String nomNettoye = technicien.trim();
        StringBuilder nomMisEnForme = new StringBuilder();

        for (int i = 0; i < nomNettoye.length(); i++) {

            char caractere = nomNettoye.charAt(i);

            if (i == 0) {
                nomMisEnForme.append(
                        Character.toUpperCase(caractere));
            } else {
                nomMisEnForme.append(
                        Character.toLowerCase(caractere));
            }
        }

        return nomMisEnForme.toString();
    }

    /** Conserve EN_COURS, sinon passe à ASSIGNE. */
    private void mettreAJourStatutApresAssignation(Incident incident) {

        if (incident.getStatut() != Statut.EN_COURS) {
            incident.setStatut(Statut.ASSIGNE);
        }
    }

    /** Journalisation avec SLF4J plutôt que System.out.println. */
    private void journaliserAssignation(Incident incident) {

        LOGGER.info(
                "Technicien {} assigné à l'incident #{}",
                incident.getTechnicienAssigne(),
                incident.getId());
    }

    /**
     * Correction des Magic Numbers et conditions répétitives.
     * Utilisation d'un switch sur l'enum Priorite.
     */
    public int calculerDelaiCibleHeures(
            Priorite priorite,
            int heuresEcoulees) {

        if (priorite == null) {
            throw new IllegalArgumentException(
                    "La priorité est obligatoire");
        }

        if (heuresEcoulees <= 0) {
            return 0;
        }

        return switch (priorite) {

            case HAUTE -> (int) Math.min(
                    (long) heuresEcoulees * FACTEUR_PRIORITE_HAUTE,
                    DELAI_MAX_HAUTE);

            case MOYENNE -> Math.min(
                    heuresEcoulees * FACTEUR_PRIORITE_MOYENNE,
                    DELAI_MAX_MOYENNE);

            case BASSE -> Math.min(
                    heuresEcoulees / FACTEUR_PRIORITE_BASSE,
                    DELAI_MAX_BASSE);
        };
    }
}