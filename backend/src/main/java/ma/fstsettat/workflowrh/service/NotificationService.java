package ma.fstsettat.workflowrh.service;

import java.util.List;
import ma.fstsettat.workflowrh.dto.notification.NotificationResponseDTO;
import ma.fstsettat.workflowrh.entity.Notification;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.exception.ResourceNotFoundException;
import ma.fstsettat.workflowrh.repository.NotificationRepository;
import ma.fstsettat.workflowrh.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Notifications utilisateur associées au workflow (demande créée, modification
 * demandée, validation, rejet, document disponible). Le destinataire est soit un
 * utilisateur précis, soit tous les utilisateurs actifs d'un rôle du circuit (FN12).
 * Chaque notification créée est également diffusée en temps réel via SSE (FN15)
 * et traduite en e-mail au même destinataire (FN17).
 */
@Service
public class NotificationService {

    private final NotificationRepository repository;
    private final UserRepository userRepository;
    private final NotificationSseService sseService;
    private final NotificationEmailService emailService;

    public NotificationService(NotificationRepository repository,
                               UserRepository userRepository,
                               NotificationSseService sseService,
                               NotificationEmailService emailService) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.sseService = sseService;
        this.emailService = emailService;
    }

    @Transactional
    public void notifierRole(RoleName role, String type, String message) {
        userRepository.findByRoleNameActiveTrue(role)
                .forEach(user -> {
                    Notification saved = repository.save(new Notification(user, type, message));
                    sseService.publier(user.getEmail(), mapToDto(saved));
                    emailService.envoyerNotification(user, type, message);
                });
    }

    @Transactional
    public void notifier(User destinataire, String type, String message) {
        Notification saved = repository.save(new Notification(destinataire, type, message));
        sseService.publier(destinataire.getEmail(), mapToDto(saved));
        emailService.envoyerNotification(destinataire, type, message);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> pourUtilisateur(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return repository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional
    public void marquerToutesLues(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        repository.marquerToutesLues(user.getId());
    }

    /** FN15 - Marque une seule notification comme lue (réservé à son destinataire). */
    @Transactional
    public void marquerLue(String email, Long id) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Notification notification = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification introuvable"));
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Accès à la notification refusé");
        }
        notification.setLu(true);
        repository.save(notification);
    }

    private NotificationResponseDTO mapToDto(Notification n) {
        NotificationResponseDTO dto = new NotificationResponseDTO();
        dto.setId(n.getId());
        dto.setType(n.getType());
        dto.setMessage(n.getMessage());
        dto.setLu(n.isLu());
        dto.setCreatedAt(n.getCreatedAt());
        return dto;
    }
}