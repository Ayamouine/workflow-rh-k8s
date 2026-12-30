package ma.fstsettat.workflowrh.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ma.fstsettat.workflowrh.dto.demande.TelechargementDocument;
import ma.fstsettat.workflowrh.dto.piece.PieceJustificativeResponseDTO;
import ma.fstsettat.workflowrh.service.PieceJustificativeService;

/**
 * FN07 - Pièces justificatives rattachées à une demande.
 * Routes : /api/demandes-documents/{demandeId}/pieces-justificatives
 *
 * L'accès (propriétaire vs rôles du circuit) est vérifié dans la couche
 * service, qui dispose du contexte complet de la demande.
 */
@RestController
@RequestMapping("/api/demandes-documents/{demandeId}/pieces-justificatives")
public class PieceJustificativeController {

    private final PieceJustificativeService pieceService;

    public PieceJustificativeController(PieceJustificativeService pieceService) {
        this.pieceService = pieceService;
    }

    private String currentUserEmail() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : null;
    }

    @PostMapping
    public ResponseEntity<PieceJustificativeResponseDTO> upload(@PathVariable Long demandeId,
                                                                @RequestParam("file") MultipartFile file) {
        var created = pieceService.upload(demandeId, file, currentUserEmail());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<PieceJustificativeResponseDTO>> lister(@PathVariable Long demandeId) {
        return ResponseEntity.ok(pieceService.lister(demandeId, currentUserEmail()));
    }

    @GetMapping("/{pieceId}")
    public ResponseEntity<byte[]> telecharger(@PathVariable Long demandeId, @PathVariable Long pieceId) {
        TelechargementDocument doc = pieceService.telecharger(demandeId, pieceId, currentUserEmail());
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(doc.nomOriginal(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(doc.typeMime()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(doc.contenu());
    }

    @DeleteMapping("/{pieceId}")
    public ResponseEntity<Void> supprimer(@PathVariable Long demandeId, @PathVariable Long pieceId) {
        pieceService.supprimer(demandeId, pieceId, currentUserEmail());
        return ResponseEntity.noContent().build();
    }
}