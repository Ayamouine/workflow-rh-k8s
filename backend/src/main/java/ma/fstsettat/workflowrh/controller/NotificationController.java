package ma.fstsettat.workflowrh.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ma.fstsettat.workflowrh.dto.notification.NotificationResponseDTO;
import ma.fstsettat.workflowrh.service.NotificationService;
import ma.fstsettat.workflowrh.service.NotificationSseService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService service;
    private final NotificationSseService sseService;

    public NotificationController(NotificationService service, NotificationSseService sseService) {
        this.service = service;
        this.sseService = sseService;
    }

    private String currentUserEmail() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : null;
    }

    @GetMapping("/me")
    public ResponseEntity<List<NotificationResponseDTO>> mesNotifications() {
        return ResponseEntity.ok(service.pourUtilisateur(currentUserEmail()));
    }

    @PatchMapping("/me/lues")
    public ResponseEntity<Void> marquerToutesLues() {
        service.marquerToutesLues(currentUserEmail());
        return ResponseEntity.noContent().build();
    }

    /** FN15 - Flux temps réel (Server-Sent Events) des notifications de l'utilisateur. */
    @GetMapping("/stream")
    public SseEmitter fluxNotifications() {
        return sseService.suscrire(currentUserEmail());
    }

    /** FN15 - Marque une notification comme lue (destinataire uniquement). */
    @PatchMapping("/{id}/lu")
    public ResponseEntity<Void> marquerLue(@PathVariable Long id) {
        service.marquerLue(currentUserEmail(), id);
        return ResponseEntity.noContent().build();
    }
}