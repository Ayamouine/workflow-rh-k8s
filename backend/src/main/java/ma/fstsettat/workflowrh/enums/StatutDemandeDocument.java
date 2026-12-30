package ma.fstsettat.workflowrh.enums;

public enum StatutDemandeDocument {
    EN_ATTENTE,
    EN_COURS_TRAITEMENT,
    MODIFICATION_DEMANDEE,
    VALIDEE,
    REJETEE,
    DOCUMENT_DISPONIBLE,
    ANNULEE;

    public boolean isFinal() {
        return this == REJETEE || this == DOCUMENT_DISPONIBLE || this == ANNULEE;
    }
}
