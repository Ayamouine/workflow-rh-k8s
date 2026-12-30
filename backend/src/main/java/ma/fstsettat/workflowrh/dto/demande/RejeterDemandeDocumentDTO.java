package ma.fstsettat.workflowrh.dto.demande;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RejeterDemandeDocumentDTO {

    @NotBlank
    @Size(min = 3, max = 1000)
    private String motifRejet;

    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
    }
}
