package ma.fstsettat.workflowrh.service;

import java.util.List;
import ma.fstsettat.workflowrh.dto.common.PageResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.UpdateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemanderModificationDTO;
import ma.fstsettat.workflowrh.dto.demande.RejeterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DocumentDisponibleDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.TelechargementDocument;
import org.springframework.web.multipart.MultipartFile;

public interface DemandeDocumentService {

    DemandeDocumentResponseDTO create(CreateDemandeDocumentDTO dto, String requesterEmail);

    DemandeDocumentResponseDTO createAvecPieces(CreateDemandeDocumentDTO dto, List<MultipartFile> pieces, String requesterEmail);

    DemandeDocumentResponseDTO getById(Long id, String requesterEmail);

    List<DemandeDocumentResponseDTO> getForUser(String requesterEmail);

    List<DemandeDocumentResponseDTO> getAll();

    PageResponseDTO<DemandeDocumentResponseDTO> rechercherDemandes(String requesterEmail, String recherche,
                                                                   String statut, String type,
                                                                   String demandeurEmail, String dateDebut, String dateFin,
                                                                   int page, int size);

    /**
     * FN19 - Export CSV (UTF-8 avec BOM) des demandes filtrées avec le même jeu
     * de critères que {@link #rechercherDemandes}. Le demandeur EMPLOYE n'exporte
     * que ses propres demandes.
     */
    byte[] exportDemandesCsv(String requesterEmail, String recherche, String statut, String type,
                             String demandeurEmail, String dateDebut, String dateFin);

    DemandeDocumentResponseDTO update(Long id, UpdateDemandeDocumentDTO dto, String requesterEmail);

    DemandeDocumentResponseDTO prendreEnCharge(Long id, TraiterDemandeDocumentDTO dto, String requesterEmail);

    DemandeDocumentResponseDTO demanderModification(Long id, DemanderModificationDTO dto, String requesterEmail);

    DemandeDocumentResponseDTO valider(Long id, TraiterDemandeDocumentDTO dto, String requesterEmail);

    DemandeDocumentResponseDTO rejeter(Long id, RejeterDemandeDocumentDTO dto, String requesterEmail);

    DemandeDocumentResponseDTO documentDisponible(Long id, DocumentDisponibleDTO dto, String requesterEmail);

    DemandeDocumentResponseDTO uploadDocument(Long id, MultipartFile file, String requesterEmail);

    DemandeDocumentResponseDTO genererDocumentPdf(Long id, String requesterEmail);

    /**
     * FN23 - Appose le cachet numérique sur le document final d'une demande.
     * Réservé aux rôles autorisés à rendre le document disponible (circuit) ;
     * idempotent : un document déjà cacheté n'est pas modifié une seconde fois.
     */
    DemandeDocumentResponseDTO apposerCachet(Long id, String requesterEmail);

    TelechargementDocument telechargerDocument(Long id, String requesterEmail);

    void annuler(Long id, String requesterEmail);
}
