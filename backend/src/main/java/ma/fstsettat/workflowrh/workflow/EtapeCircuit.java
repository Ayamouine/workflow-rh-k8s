package ma.fstsettat.workflowrh.workflow;

import java.util.EnumSet;
import java.util.Set;
import ma.fstsettat.workflowrh.enums.RoleName;

/**
 * Une étape du circuit de validation : le rôle autorisé + les actions qu'il peut effectuer
 * lorsque la demande est à cette étape.
 */
public record EtapeCircuit(RoleName role, Set<WorkflowAction> actions) {

    public EtapeCircuit {
        if (role == null || actions == null || actions.isEmpty()) {
            throw new IllegalArgumentException("EtapeCircuit requires a role and at least one action");
        }
        actions = Set.copyOf(actions);
    }

    /**
     * Étape standard : le rôle de l'étape peut prendre en charge, demander une modification,
     * valider ou rejeter la demande.
     */
    public static EtapeCircuit standard(RoleName role) {
        return new EtapeCircuit(role, EnumSet.of(
                WorkflowAction.PRENDRE_EN_CHARGE,
                WorkflowAction.DEMANDER_MODIFICATION,
                WorkflowAction.VALIDER,
                WorkflowAction.REJETER));
    }
}