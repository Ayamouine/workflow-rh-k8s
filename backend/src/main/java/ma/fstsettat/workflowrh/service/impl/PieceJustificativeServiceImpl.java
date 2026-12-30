package ma.fstsettat.workflowrh.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import ma.fstsettat.workflowrh.dto.demande.TelechargementDocument;
import ma.fstsettat.workflowrh.dto.piece.PieceJustificativeResponseDTO;
import ma.fstsettat.workflowrh.entity.DemandeDocument;
import ma.fstsettat.workflowrh.entity.PieceJustificative;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.enums.ActionHistorique;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.StatutDemandeDocument;
import ma.fstsettat.workflowrh.exception.BadRequestException;
import ma.fstsettat.workflowrh.exception.InvalidWorkflowTransitionException;
import ma.fstsettat.workflowrh.exception.ResourceNotFoundException;
import ma.fstsettat.workflowrh.repository.DemandeDocumentRepository;
import ma.fstsettat.workflowrh.repository.PieceJustificativeRepository;
import ma.fstsettat.workflowrh.repository.UserRepository;
import ma.fstsettat.workflowrh.service.FileStorageService;
import ma.fstsettat.workflowrh.service.HistoriqueDemandeService;
import ma.fstsettat.workflowrh.service.PieceJustificativeService;

/**
 * FN07 - Implémentation des pièces justificatives.
 * Réutilise intégralement {@link FileStorageService} (contrôles vide/taille/type PDF,
 * magic bytes, nom interne UUID) : aucun mécanisme de stockage parallèle.
 */
@Service
@Transactional
public class PieceJustificativeServiceImpl implements PieceJustificativeService {

    /** Nombre maximal de pièces par demande, afin de contenir l'usage. */
    private static final int MAX_PIECES_PAR_DEMANDE = 5;

    private final DemandeDocumentRepository demandeRepository;
    private final UserRepository userRepository;
    private final PieceJustificativeRepository pieceRepository;
    private final FileStorageService fileStorageService;
    private final HistoriqueDemandeService historiqueService;

    public PieceJustificativeServiceImpl(DemandeDocumentRepository demandeRepository,
                                         UserRepository userRepository,
                                         PieceJustificativeRepository pieceRepository,
                                         FileStorageService fileStorageService,
                                         HistoriqueDemandeService historiqueService) {
        this.demandeRepository = demandeRepository;
        this.userRepository = userRepository;
        this.pieceRepository = pieceRepository;
        this.fileStorageService = fileStorageService;
        this.historiqueService = historiqueService;
    }

    @Override
    public PieceJustificativeResponseDTO upload(Long demandeId, MultipartFile file, String requesterEmail) {
        DemandeDocument d = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        verifierDepotPieceAutorise(d, requesterEmail);

        if (pieceRepository.countByDemande(d) >= MAX_PIECES_PAR_DEMANDE) {
            throw new BadRequestException("Nombre maximal de pièces justificatives atteint ("
                    + MAX_PIECES_PAR_DEMANDE + ") pour cette demande");
        }

        // Réutilisation du stockage sécurisé existant (PDF uniquement, taille max, magic bytes).
        FileStorageService.StoredFile stored = fileStorageService.store(file);

        PieceJustificative piece = new PieceJustificative();
        piece.setNomOriginal(stored.nomOriginal());
        piece.setNomInterne(stored.nomInterne());
        piece.setTypeMime(stored.typeMime());
        piece.setTailleOctets(stored.tailleOctets());
        piece.setDemande(d);
        PieceJustificative saved = pieceRepository.save(piece);

        historiqueService.enregistrer(d.getId(), requesterEmail, ActionHistorique.PIECE_JUSTIFICATIVE,
                d.getStatut(), d.getStatut(), d.getEtapeCourante(), stored.nomOriginal());
        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PieceJustificativeResponseDTO> lister(Long demandeId, String requesterEmail) {
        DemandeDocument d = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        verifierConsultationAutorisee(d, requesterEmail);
        return pieceRepository.findByDemandeOrderByDateDepotAsc(d).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TelechargementDocument telecharger(Long demandeId, Long pieceId, String requesterEmail) {
        DemandeDocument d = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        verifierConsultationAutorisee(d, requesterEmail);

        PieceJustificative piece = pieceRepository.findById(pieceId)
                .orElseThrow(() -> new ResourceNotFoundException("Pièce justificative introuvable"));
        if (piece.getDemande().getId().longValue() != demandeId.longValue()) {
            throw new ResourceNotFoundException("Pièce justificative introuvable");
        }

        Path path = fileStorageService.loadPath(piece.getNomInterne());
        byte[] content;
        try {
            content = Files.readAllBytes(path);
        } catch (IOException e) {
            throw new ResourceNotFoundException("Fichier introuvable sur le stockage");
        }
        return new TelechargementDocument(content, piece.getNomOriginal(), piece.getTypeMime());
    }

    @Override
    public void supprimer(Long demandeId, Long pieceId, String requesterEmail) {
        DemandeDocument d = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        verifierDepotPieceAutorise(d, requesterEmail);

        PieceJustificative piece = pieceRepository.findById(pieceId)
                .orElseThrow(() -> new ResourceNotFoundException("Pièce justificative introuvable"));
        if (piece.getDemande().getId().longValue() != demandeId.longValue()) {
            throw new ResourceNotFoundException("Pièce justificative introuvable");
        }

        fileStorageService.delete(piece.getNomInterne());
        pieceRepository.delete(piece);
        historiqueService.enregistrer(d.getId(), requesterEmail, ActionHistorique.PIECE_JUSTIFICATIVE,
                d.getStatut(), d.getStatut(), d.getEtapeCourante(),
                "Suppression de la pièce « " + piece.getNomOriginal() + " »");
    }

    /**
     * Seul le demandeur peut ajouter/supprimer une pièce, et uniquement tant que
     * la demande reste modifiable (EN_ATTENTE à l'étape initiale ou MODIFICATION_DEMANDEE).
     */
    private void verifierDepotPieceAutorise(DemandeDocument d, String requesterEmail) {
        boolean estDemandeur = d.getDemandeur() != null && d.getDemandeur().getEmail().equals(requesterEmail);
        if (!estDemandeur) {
            throw new AccessDeniedException("Seul le demandeur peut gérer les pièces justificatives de sa demande");
        }
        boolean modifiable = (d.getStatut() == StatutDemandeDocument.EN_ATTENTE && d.getEtapeCourante() == 0)
                || d.getStatut() == StatutDemandeDocument.MODIFICATION_DEMANDEE;
        if (!modifiable) {
            throw new InvalidWorkflowTransitionException("La demande n'est plus modifiable à ce stade du circuit");
        }
    }

    /**
     * Consultation/téléchargement : le propriétaire, ou tout rôle du circuit
     * (CHEF_SERVICE, RH, DIRECTION) ou ADMIN (mêmes rôles que la consultation de demande).
     */
    private void verifierConsultationAutorisee(DemandeDocument d, String requesterEmail) {
        boolean estDemandeur = d.getDemandeur() != null && d.getDemandeur().getEmail().equals(requesterEmail);
        if (estDemandeur) {
            return;
        }
        User requester = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        RoleName role = requester.getRole().getName();
        if (role != RoleName.ADMIN
                && role != RoleName.CHEF_SERVICE
                && role != RoleName.RH
                && role != RoleName.DIRECTION) {
            throw new AccessDeniedException("Accès aux pièces justificatives refusé");
        }
    }

    private PieceJustificativeResponseDTO mapToDto(PieceJustificative p) {
        PieceJustificativeResponseDTO dto = new PieceJustificativeResponseDTO();
        dto.setId(p.getId());
        dto.setNomOriginal(p.getNomOriginal());
        dto.setTypeMime(p.getTypeMime());
        dto.setTailleOctets(p.getTailleOctets());
        dto.setDateDepot(p.getDateDepot());
        return dto;
    }
}