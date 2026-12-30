package ma.fstsettat.workflowrh.service;

import java.util.List;
import ma.fstsettat.workflowrh.dto.historique.HistoriqueDemandeResponseDTO;
import ma.fstsettat.workflowrh.enums.ActionHistorique;
import ma.fstsettat.workflowrh.enums.StatutDemandeDocument;

/**
 * Historique / audit de chaque demande (F4).
 */
public interface HistoriqueDemandeService {

    /**
     * Enregistre un événement du workflow, dans la même transaction que la
     * transition elle-même. L'acteur est l'utilisateur authentifié — jamais
     * fourni par le client.
     */
    void enregistrer(Long demandeId, String acteurEmail, ActionHistorique action,
                     StatutDemandeDocument ancienStatut, StatutDemandeDocument nouveauStatut,
                     Integer etape, String commentaire);

    /**
     * Liste chronologique des événements d'une demande. Accessible au
     * propriétaire ou aux rôles privilégiés (ADMIN/CHEF_SERVICE/RH/DIRECTION).
     */
    List<HistoriqueDemandeResponseDTO> lister(Long demandeId, String requesterEmail);

    /**
     * FN21 - Journal d'audit global. Réservé à l'ADMIN : tous les événements du
     * workflow sur l'ensemble des demandes, du plus récent au plus ancien.
     */
    List<HistoriqueDemandeResponseDTO> listerGlobal(String requesterEmail);
}