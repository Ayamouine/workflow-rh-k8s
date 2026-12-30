package ma.fstsettat.workflowrh.controller;

import java.util.List;

import ma.fstsettat.workflowrh.dto.historique.HistoriqueDemandeResponseDTO;
import ma.fstsettat.workflowrh.service.HistoriqueDemandeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * FN21 - Journal d'audit global des actions du workflow. Réservé à l'ADMIN.
 */
@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final HistoriqueDemandeService historiqueService;

    public AuditController(HistoriqueDemandeService historiqueService) {
        this.historiqueService = historiqueService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<HistoriqueDemandeResponseDTO>> journal() {
        return ResponseEntity.ok(historiqueService.listerGlobal(currentUserEmail()));
    }

    private String currentUserEmail() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : null;
    }
}
