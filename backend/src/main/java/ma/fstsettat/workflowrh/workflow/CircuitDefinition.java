package ma.fstsettat.workflowrh.workflow;

import java.util.List;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;

/**
 * Circuit de validation d'un type de document :
 * une liste ordonnée d'étapes ({@link EtapeCircuit}) que la demande doit parcourir,
 * et la liste des rôles autorisés à rendre le document disponible une fois validé.
 */
public record CircuitDefinition(
        TypeDocument typeDocument,
        List<EtapeCircuit> etapes,
        List<RoleName> rolesDocumentDisponible) {

    public CircuitDefinition {
        if (typeDocument == null || etapes == null || etapes.isEmpty()) {
            throw new IllegalArgumentException("CircuitDefinition requires a type and at least one step");
        }
        etapes = List.copyOf(etapes);
        rolesDocumentDisponible = rolesDocumentDisponible == null ? List.of() : List.copyOf(rolesDocumentDisponible);
    }

    public int taille() {
        return etapes.size();
    }

    public int indexEtape(RoleName role) {
        for (int i = 0; i < etapes.size(); i++) {
            if (etapes.get(i).role() == role) {
                return i;
            }
        }
        return -1;
    }

    public boolean contientRole(RoleName role) {
        return indexEtape(role) >= 0;
    }

    /**
     * Rôle autorisé à agir à l'étape donnée (0-indexé).
     */
    public RoleName roleAttendu(int indexEtape) {
        if (indexEtape < 0 || indexEtape >= etapes.size()) {
            throw new IllegalArgumentException("Index d'étape hors du circuit : " + indexEtape);
        }
        return etapes.get(indexEtape).role();
    }

    public boolean estDerniereEtape(int indexEtape) {
        return indexEtape == etapes.size() - 1;
    }

    /**
     * Vrai si l'utilisateur (rôle) peut effectuer l'action alors que la demande
     * se trouve à l'étape donnée (0-indexé).
     */
    public boolean autorise(int indexEtape, RoleName role, WorkflowAction action) {
        if (indexEtape < 0 || indexEtape >= etapes.size() || role == null) {
            return false;
        }
        EtapeCircuit etape = etapes.get(indexEtape);
        return etape.role() == role && etape.actions().contains(action);
    }

    public boolean peutRendreDisponible(RoleName role) {
        return role != null && rolesDocumentDisponible.contains(role);
    }
}