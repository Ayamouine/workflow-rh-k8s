package ma.fstsettat.workflowrh.workflow;

/**
 * Actions du circuit de validation d'une demande de document.
 * Les actions autorisées sont définies par étape du circuit (voir {@link EtapeCircuit}).
 */
public enum WorkflowAction {
    PRENDRE_EN_CHARGE,
    DEMANDER_MODIFICATION,
    VALIDER,
    REJETER,
    MARQUER_DOCUMENT_DISPONIBLE
}