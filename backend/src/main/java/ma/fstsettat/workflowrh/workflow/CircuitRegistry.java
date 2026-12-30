package ma.fstsettat.workflowrh.workflow;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import org.springframework.stereotype.Component;

/**
 * Registre central des circuits de validation par type de document (FN12).
 *
 * C'est le seul endroit où les circuits sont définis : ajouter ou modifier
 * un circuit ici suffit, sans toucher au service métier.
 *
 * Circuits conformes au cahier des charges (Section 8 : types de documents RH).
 * <pre>
 *   ATTESTATION_TRAVAIL     : CHEF_SERVICE -> RH
 *   ATTESTATION_SALAIRE     : CHEF_SERVICE -> RH
 *   CONGE_ANNUEL            : CHEF_SERVICE -> RH
 *   CONGE_EXCEPTIONNEL      : CHEF_SERVICE -> RH -> DIRECTION
 *   CONGE_MALADIE           : CHEF_SERVICE -> RH
 *   ORDRE_MISSION           : CHEF_SERVICE -> RH -> DIRECTION
 *   AUTORISATION_ABSENCE    : CHEF_SERVICE -> RH
 *   DOCUMENT_ADMINISTRATIF  : CHEF_SERVICE -> RH -> DIRECTION
 * </pre>
 * Le document final peut être mis à disposition par RH ou DIRECTION.
 */
@Component
public class CircuitRegistry {

    private final Map<TypeDocument, CircuitDefinition> circuits;

    public CircuitRegistry() {
        Map<TypeDocument, CircuitDefinition> map = new EnumMap<>(TypeDocument.class);

        map.put(TypeDocument.ATTESTATION_TRAVAIL, new CircuitDefinition(
                TypeDocument.ATTESTATION_TRAVAIL,
                List.of(EtapeCircuit.standard(RoleName.CHEF_SERVICE), EtapeCircuit.standard(RoleName.RH)),
                List.of(RoleName.RH, RoleName.DIRECTION)));

        map.put(TypeDocument.ATTESTATION_SALAIRE, new CircuitDefinition(
                TypeDocument.ATTESTATION_SALAIRE,
                List.of(EtapeCircuit.standard(RoleName.CHEF_SERVICE), EtapeCircuit.standard(RoleName.RH)),
                List.of(RoleName.RH, RoleName.DIRECTION)));

        map.put(TypeDocument.CONGE_ANNUEL, new CircuitDefinition(
                TypeDocument.CONGE_ANNUEL,
                List.of(EtapeCircuit.standard(RoleName.CHEF_SERVICE), EtapeCircuit.standard(RoleName.RH)),
                List.of(RoleName.RH, RoleName.DIRECTION)));

        map.put(TypeDocument.CONGE_EXCEPTIONNEL, new CircuitDefinition(
                TypeDocument.CONGE_EXCEPTIONNEL,
                List.of(
                        EtapeCircuit.standard(RoleName.CHEF_SERVICE),
                        EtapeCircuit.standard(RoleName.RH),
                        EtapeCircuit.standard(RoleName.DIRECTION)),
                List.of(RoleName.RH, RoleName.DIRECTION)));

        map.put(TypeDocument.CONGE_MALADIE, new CircuitDefinition(
                TypeDocument.CONGE_MALADIE,
                List.of(EtapeCircuit.standard(RoleName.CHEF_SERVICE), EtapeCircuit.standard(RoleName.RH)),
                List.of(RoleName.RH, RoleName.DIRECTION)));

        map.put(TypeDocument.ORDRE_MISSION, new CircuitDefinition(
                TypeDocument.ORDRE_MISSION,
                List.of(
                        EtapeCircuit.standard(RoleName.CHEF_SERVICE),
                        EtapeCircuit.standard(RoleName.RH),
                        EtapeCircuit.standard(RoleName.DIRECTION)),
                List.of(RoleName.RH, RoleName.DIRECTION)));

        map.put(TypeDocument.AUTORISATION_ABSENCE, new CircuitDefinition(
                TypeDocument.AUTORISATION_ABSENCE,
                List.of(EtapeCircuit.standard(RoleName.CHEF_SERVICE), EtapeCircuit.standard(RoleName.RH)),
                List.of(RoleName.RH, RoleName.DIRECTION)));

        map.put(TypeDocument.DOCUMENT_ADMINISTRATIF, new CircuitDefinition(
                TypeDocument.DOCUMENT_ADMINISTRATIF,
                List.of(
                        EtapeCircuit.standard(RoleName.CHEF_SERVICE),
                        EtapeCircuit.standard(RoleName.RH),
                        EtapeCircuit.standard(RoleName.DIRECTION)),
                List.of(RoleName.RH, RoleName.DIRECTION)));

        this.circuits = Map.copyOf(map);
    }

    public CircuitDefinition pour(TypeDocument typeDocument) {
        CircuitDefinition definition = circuits.get(typeDocument);
        if (definition == null) {
            throw new IllegalArgumentException("Aucun circuit défini pour le type : " + typeDocument);
        }
        return definition;
    }
}
