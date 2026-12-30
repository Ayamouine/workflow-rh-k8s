package ma.fstsettat.workflowrh.service.impl;

import java.util.List;
import java.util.stream.Collectors;
import ma.fstsettat.workflowrh.dto.historique.HistoriqueDemandeResponseDTO;
import ma.fstsettat.workflowrh.entity.DemandeDocument;
import ma.fstsettat.workflowrh.entity.HistoriqueDemande;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.enums.ActionHistorique;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.StatutDemandeDocument;
import ma.fstsettat.workflowrh.exception.ResourceNotFoundException;
import ma.fstsettat.workflowrh.repository.DemandeDocumentRepository;
import ma.fstsettat.workflowrh.repository.HistoriqueDemandeRepository;
import ma.fstsettat.workflowrh.repository.UserRepository;
import ma.fstsettat.workflowrh.service.HistoriqueDemandeService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HistoriqueDemandeServiceImpl implements HistoriqueDemandeService {

    private final HistoriqueDemandeRepository repository;
    private final DemandeDocumentRepository demandeRepository;
    private final UserRepository userRepository;

    public HistoriqueDemandeServiceImpl(HistoriqueDemandeRepository repository,
                                        DemandeDocumentRepository demandeRepository,
                                        UserRepository userRepository) {
        this.repository = repository;
        this.demandeRepository = demandeRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void enregistrer(Long demandeId, String acteurEmail, ActionHistorique action,
                            StatutDemandeDocument ancienStatut, StatutDemandeDocument nouveauStatut,
                            Integer etape, String commentaire) {
        if (demandeId == null || acteurEmail == null || acteurEmail.isBlank()) {
            return;
        }
        User acteur = userRepository.findByEmail(acteurEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        DemandeDocument demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Demande not found"));

        HistoriqueDemande ent = new HistoriqueDemande();
        ent.setDemande(demande);
        ent.setAction(action);
        ent.setActeurId(acteur.getId());
        ent.setActeurEmail(acteur.getEmail());
        ent.setActeurNom(acteur.getFirstName() + " " + acteur.getLastName());
        ent.setAncienStatut(ancienStatut);
        ent.setNouveauStatut(nouveauStatut);
        ent.setEtape(etape);
        ent.setCommentaire(commentaire);
        repository.save(ent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriqueDemandeResponseDTO> lister(Long demandeId, String requesterEmail) {
        DemandeDocument demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Demande not found"));

        // Même règle d'accès que la consultation : propriétaire ou rôle privilégié.
        if (demande.getDemandeur() != null && !demande.getDemandeur().getEmail().equals(requesterEmail)) {
            User requester = userRepository.findByEmail(requesterEmail)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            RoleName rn = requester.getRole().getName();
            if (!(rn == RoleName.ADMIN || rn == RoleName.CHEF_SERVICE || rn == RoleName.RH || rn == RoleName.DIRECTION)) {
                throw new AccessDeniedException("Accès refusé");
            }
        }

        return repository.findByDemandeOrderByCreatedAtAsc(demande).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriqueDemandeResponseDTO> listerGlobal(String requesterEmail) {
        User requester = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (requester.getRole().getName() != RoleName.ADMIN) {
            throw new AccessDeniedException("Réservé à l'administrateur");
        }
        return repository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private HistoriqueDemandeResponseDTO mapToDto(HistoriqueDemande h) {
        HistoriqueDemandeResponseDTO dto = new HistoriqueDemandeResponseDTO();
        dto.setId(h.getId());
        dto.setDemandeId(h.getDemande().getId());
        dto.setAction(h.getAction() != null ? h.getAction().name() : null);
        dto.setActeurId(h.getActeurId());
        dto.setActeurEmail(h.getActeurEmail());
        dto.setActeurNom(h.getActeurNom());
        dto.setAncienStatut(h.getAncienStatut() != null ? h.getAncienStatut().name() : null);
        dto.setNouveauStatut(h.getNouveauStatut() != null ? h.getNouveauStatut().name() : null);
        dto.setEtape(h.getEtape());
        dto.setCommentaire(h.getCommentaire());
        dto.setCreatedAt(h.getCreatedAt());
        return dto;
    }
}