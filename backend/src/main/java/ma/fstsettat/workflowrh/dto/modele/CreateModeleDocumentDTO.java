package ma.fstsettat.workflowrh.dto.modele;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ma.fstsettat.workflowrh.enums.TypeDocument;

/**
 * FN10 - Création d'un modèle de document.
 */
public class CreateModeleDocumentDTO {

    @NotBlank
    @Size(min = 3, max = 80)
    @Pattern(regexp = "[A-Z0-9_]+", message = "Le code doit être en majuscules (lettres, chiffres, tirets bas)")
    private String code;

    @NotBlank
    @Size(min = 2, max = 150)
    private String nom;

    @NotNull
    private TypeDocument typeDocument;

    @NotBlank
    @Size(max = 20000)
    private String contenu;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public TypeDocument getTypeDocument() {
        return typeDocument;
    }

    public void setTypeDocument(TypeDocument typeDocument) {
        this.typeDocument = typeDocument;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }
}