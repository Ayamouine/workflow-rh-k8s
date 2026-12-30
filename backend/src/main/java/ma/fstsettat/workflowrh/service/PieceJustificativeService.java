package ma.fstsettat.workflowrh.service;

import java.util.List;
import ma.fstsettat.workflowrh.dto.demande.TelechargementDocument;
import ma.fstsettat.workflowrh.dto.piece.PieceJustificativeResponseDTO;
import org.springframework.web.multipart.MultipartFile;

/**
 * FN07 - Pièces justificatives liées à une demande.
 * Le demandeur peut joindre plusieurs pièces tant que la demande est modifiable ;
 * propriétaire et rôles du circuit peuvent consulter/télécharger.
 */
public interface PieceJustificativeService {

    PieceJustificativeResponseDTO upload(Long demandeId, MultipartFile file, String requesterEmail);

    List<PieceJustificativeResponseDTO> lister(Long demandeId, String requesterEmail);

    TelechargementDocument telecharger(Long demandeId, Long pieceId, String requesterEmail);

    void supprimer(Long demandeId, Long pieceId, String requesterEmail);
}