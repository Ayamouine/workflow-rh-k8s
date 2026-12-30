package ma.fstsettat.workflowrh.dto.demande;

import jakarta.validation.constraints.Size;

public class TraiterDemandeDocumentDTO {

    @Size(max = 1000)
    private String commentaire;

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
