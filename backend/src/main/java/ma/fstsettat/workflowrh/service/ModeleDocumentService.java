package ma.fstsettat.workflowrh.service;

import java.util.List;
import ma.fstsettat.workflowrh.dto.modele.CreateModeleDocumentDTO;
import ma.fstsettat.workflowrh.dto.modele.ModeleDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.modele.UpdateModeleDocumentDTO;
import ma.fstsettat.workflowrh.entity.ModeleDocument;
import ma.fstsettat.workflowrh.enums.TypeDocument;

/**
 * FN10 - Gestion de la bibliothèque des modèles de document (RH / ADMIN).
 */
public interface ModeleDocumentService {

    List<ModeleDocumentResponseDTO> lister();

    ModeleDocumentResponseDTO getById(Long id);

    ModeleDocumentResponseDTO creer(CreateModeleDocumentDTO dto);

    ModeleDocumentResponseDTO modifier(Long id, UpdateModeleDocumentDTO dto);

    ModeleDocumentResponseDTO changerActivation(Long id, boolean actif);

    void supprimer(Long id);

    /**
     * Résolution du modèle actif associé à un type de document, pour la
     * génération PDF (FN22). Retourne null si aucun modèle actif ne correspond.
     */
    ModeleDocument resoudrePourType(TypeDocument typeDocument);
}