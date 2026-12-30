package ma.fstsettat.workflowrh.dto.historique;

import java.time.LocalDateTime;

/**
 * Événement de l'historique d'une demande (F4 : historique / audit).
 */
public class HistoriqueDemandeResponseDTO {

    private Long id;
    private Long demandeId;
    private String action;
    private Long acteurId;
    private String acteurEmail;
    private String acteurNom;
    private String ancienStatut;
    private String nouveauStatut;
    private Integer etape;
    private String commentaire;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDemandeId() {
        return demandeId;
    }

    public void setDemandeId(Long demandeId) {
        this.demandeId = demandeId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Long getActeurId() {
        return acteurId;
    }

    public void setActeurId(Long acteurId) {
        this.acteurId = acteurId;
    }

    public String getActeurEmail() {
        return acteurEmail;
    }

    public void setActeurEmail(String acteurEmail) {
        this.acteurEmail = acteurEmail;
    }

    public String getActeurNom() {
        return acteurNom;
    }

    public void setActeurNom(String acteurNom) {
        this.acteurNom = acteurNom;
    }

    public String getAncienStatut() {
        return ancienStatut;
    }

    public void setAncienStatut(String ancienStatut) {
        this.ancienStatut = ancienStatut;
    }

    public String getNouveauStatut() {
        return nouveauStatut;
    }

    public void setNouveauStatut(String nouveauStatut) {
        this.nouveauStatut = nouveauStatut;
    }

    public Integer getEtape() {
        return etape;
    }

    public void setEtape(Integer etape) {
        this.etape = etape;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}