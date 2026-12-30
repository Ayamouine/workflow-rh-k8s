package ma.fstsettat.workflowrh.controller;

import ma.fstsettat.workflowrh.dto.statistique.StatistiquesDTO;
import ma.fstsettat.workflowrh.service.StatistiqueService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * F5 - Dashboard : statistiques calculées côté backend, adaptées au rôle.
 */
@RestController
@RequestMapping("/api/statistiques")
public class StatistiqueController {

    private final StatistiqueService service;

    public StatistiqueController(StatistiqueService service) {
        this.service = service;
    }

    private String currentUserEmail() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : null;
    }

    @GetMapping
    public ResponseEntity<StatistiquesDTO> statistiques() {
        return ResponseEntity.ok(service.calculer(currentUserEmail()));
    }
}