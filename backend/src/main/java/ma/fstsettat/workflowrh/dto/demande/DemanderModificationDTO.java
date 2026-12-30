package ma.fstsettat.workflowrh.dto.demande;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DemanderModificationDTO {

    @NotBlank
    @Size(min = 3, max = 1000)
    private String commentaireModification;

    public String getCommentaireModification() {
        return commentaireModification;
    }

    public void setCommentaireModification(String commentaireModification) {
        this.commentaireModification = commentaireModification;
    }
}
