package ma.fstsettat.workflowrh.dto.demande;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DocumentDisponibleDTO {

    @NotBlank
    @Size(min = 5, max = 2000)
    private String documentUrl;

    public String getDocumentUrl() {
        return documentUrl;
    }

    public void setDocumentUrl(String documentUrl) {
        this.documentUrl = documentUrl;
    }
}
