package ca.cegep.incidents.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle représentant un incident informatique.
 *
 * Les priorités et statuts utilisent des enums.
 * Chaque incident conserve également son historique
 * de statuts et ses commentaires.
 */
public class Incident {

    private Long id;
    private String description;
    private Priorite priorite;
    private Statut statut;
    private Long posteId;
    private LocalDateTime dateSignalement;
    private String technicienAssigne;

    private final List<HistoriqueStatut> historique =
            new ArrayList<>();

    private final List<Commentaire> commentaires =
            new ArrayList<>();

    private long prochainCommentaireId = 1;

    public Incident() {
    }

    public Incident(
            Long id,
            String description,
            Priorite priorite,
            Statut statut,
            Long posteId,
            LocalDateTime dateSignalement,
            String technicienAssigne) {

        this.id = id;
        this.description = description;
        this.priorite = priorite;
        this.statut = statut;
        this.posteId = posteId;
        this.dateSignalement = dateSignalement;
        this.technicienAssigne = technicienAssigne;

        if (statut != null) {
            historique.add(new HistoriqueStatut(
                    null,
                    statut,
                    dateSignalement != null
                            ? dateSignalement
                            : LocalDateTime.now()
            ));
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = priorite;
    }

    public Statut getStatut() {
        return statut;
    }

    /**
     * Enregistre automatiquement les changements de statut.
     */
    public void setStatut(Statut nouveauStatut) {

        if (nouveauStatut == null) {
            throw new IllegalArgumentException(
                    "Le statut est obligatoire");
        }

        if (this.statut != nouveauStatut) {

            historique.add(new HistoriqueStatut(
                    this.statut,
                    nouveauStatut,
                    LocalDateTime.now()
            ));

            this.statut = nouveauStatut;
        }
    }

    public Long getPosteId() {
        return posteId;
    }

    public void setPosteId(Long posteId) {
        this.posteId = posteId;
    }

    public LocalDateTime getDateSignalement() {
        return dateSignalement;
    }

    public void setDateSignalement(
            LocalDateTime dateSignalement) {

        this.dateSignalement = dateSignalement;
    }

    public String getTechnicienAssigne() {
        return technicienAssigne;
    }

    public void setTechnicienAssigne(
            String technicienAssigne) {

        this.technicienAssigne = technicienAssigne;
    }

    /**
     * Retourne une copie non modifiable de l'historique.
     */
    public List<HistoriqueStatut> getHistorique() {
        return List.copyOf(historique);
    }

    /**
     * Retourne une copie non modifiable des commentaires.
     */
    public List<Commentaire> getCommentaires() {
        return List.copyOf(commentaires);
    }

    /**
     * Ajoute un commentaire après validation.
     */
    public Commentaire ajouterCommentaire(
            String auteur,
            String contenu) {

        if (auteur == null || auteur.isBlank()) {
            throw new IllegalArgumentException(
                    "L'auteur est obligatoire");
        }

        if (contenu == null || contenu.isBlank()) {
            throw new IllegalArgumentException(
                    "Le contenu du commentaire est obligatoire");
        }

        Commentaire commentaire = new Commentaire(
                prochainCommentaireId++,
                auteur.trim(),
                contenu.trim(),
                LocalDateTime.now()
        );

        commentaires.add(commentaire);

        return commentaire;
    }
}