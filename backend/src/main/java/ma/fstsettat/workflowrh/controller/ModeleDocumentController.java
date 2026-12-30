package ma.fstsettat.workflowrh.controller;

import jakarta.validation.Valid;
import java.util.List;
import ma.fstsettat.workflowrh.dto.modele.CreateModeleDocumentDTO;
import ma.fstsettat.workflowrh.dto.modele.ModeleDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.modele.UpdateModeleDocumentDTO;
import ma.fstsettat.workflowrh.service.ModeleDocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * FN10 - Bibliothèque des modèles de document.
 * Lecture : tout utilisateur authentifié.
 * Écritures (créer / modifier / activer / supprimer) : ADMIN et RH uniquement.
 */
@RestController
@RequestMapping("/api/modeles-documents")
public class ModeleDocumentController {

    private final ModeleDocumentService service;

    public ModeleDocumentController(ModeleDocumentService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ModeleDocumentResponseDTO>> lister() {
        return ResponseEntity.ok(service.lister());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModeleDocumentResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<ModeleDocumentResponseDTO> creer(@Valid @RequestBody CreateModeleDocumentDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<ModeleDocumentResponseDTO> modifier(@PathVariable Long id,
                                                              @Valid @RequestBody UpdateModeleDocumentDTO dto) {
        return ResponseEntity.ok(service.modifier(id, dto));
    }

    @PatchMapping("/{id}/activation")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<ModeleDocumentResponseDTO> changerActivation(@PathVariable Long id,
                                                                       @RequestBody(required = false) Boolean actif) {
        boolean cible = actif == null ? Boolean.TRUE : actif;
        return ResponseEntity.ok(service.changerActivation(id, cible));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}