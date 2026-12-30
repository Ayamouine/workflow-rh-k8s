package ma.fstsettat.workflowrh.enums;

/**
 * Actions du workflow tracées dans l'historique d'une demande.
 */
public enum ActionHistorique {
    CREATION,
    MODIFICATION_DEMANDE,
    PRISE_EN_CHARGE,
    DEMANDE_MODIFICATION,
    VALIDATION,
    REJET,
    ANNULATION,
    DEPOT_DOCUMENT,
    PIECE_JUSTIFICATIVE,
    SIGNATURE
}