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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import ma.fstsettat.workflowrh.dto.common.PageResponseDTO;
import ma.fstsettat.workflowrh.dto.historique.HistoriqueDemandeResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.TelechargementDocument;
import ma.fstsettat.workflowrh.dto.demande.DemanderModificationDTO;
import ma.fstsettat.workflowrh.dto.demande.DocumentDisponibleDTO;
import ma.fstsettat.workflowrh.dto.demande.RejeterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.UpdateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.service.DemandeDocumentService;
import ma.fstsettat.workflowrh.service.HistoriqueDemandeService;

@RestController
@RequestMapping("/api/demandes-documents")
public class DemandeDocumentController {

    private final DemandeDocumentService service;
    private final HistoriqueDemandeService historiqueService;

    public DemandeDocumentController(DemandeDocumentService service,
                                     HistoriqueDemandeService historiqueService) {
        this.service = service;
        this.historiqueService = historiqueService;
    }

    private String currentUserEmail() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : null;
    }

    @PostMapping
    public ResponseEntity<DemandeDocumentResponseDTO> create(@Valid @RequestBody CreateDemandeDocumentDTO dto) {
        var created = service.create(dto, currentUserEmail());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DemandeDocumentResponseDTO> createAvecPieces(
            @RequestPart("donnees") @Valid CreateDemandeDocumentDTO dto,
            @RequestPart(value = "pieces", required = false) List<MultipartFile> pieces) {
        var created = service.createAvecPieces(dto, pieces, currentUserEmail());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/me")
    public ResponseEntity<List<DemandeDocumentResponseDTO>> me() {
        return ResponseEntity.ok(service.getForUser(currentUserEmail()));
    }

    @GetMapping("/recherche")
    public ResponseEntity<PageResponseDTO<DemandeDocumentResponseDTO>> rechercher(
            @RequestParam(defaultValue = "") String recherche,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String demandeurEmail,
            @RequestParam(required = false) String dateDebut,
            @RequestParam(required = false) String dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.rechercherDemandes(
                currentUserEmail(), recherche, statut, type, demandeurEmail, dateDebut, dateFin, page, size));
    }

    /**
     * FN19 - Export CSV (séparateur ';', BOM UTF-8) des demandes filtrées avec le
     * même jeu de critères que /recherche.
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exporter(
            @RequestParam(defaultValue = "") String recherche,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String demandeurEmail,
            @RequestParam(required = false) String dateDebut,
            @RequestParam(required = false) String dateFin) {
        byte[] csv = service.exportDemandesCsv(
                currentUserEmail(), recherche, statut, type, demandeurEmail, dateDebut, dateFin);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("demandes.csv", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(csv);
    }

    @GetMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','CHEF_SERVICE','RH','DIRECTION')")
    public ResponseEntity<List<DemandeDocumentResponseDTO>> all() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DemandeDocumentResponseDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id, currentUserEmail()));
    }

    @GetMapping("/{id}/historique")
    public ResponseEntity<List<HistoriqueDemandeResponseDTO>> historique(@PathVariable Long id) {
        return ResponseEntity.ok(historiqueService.lister(id, currentUserEmail()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DemandeDocumentResponseDTO> update(@PathVariable Long id, @Valid @RequestBody UpdateDemandeDocumentDTO dto) {
        return ResponseEntity.ok(service.update(id, dto, currentUserEmail()));
    }

    @PatchMapping("/{id}/prendre-en-charge")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CHEF_SERVICE','RH','DIRECTION')")
    public ResponseEntity<DemandeDocumentResponseDTO> prendreEnCharge(@PathVariable Long id, @RequestBody TraiterDemandeDocumentDTO dto) {
        return ResponseEntity.ok(service.prendreEnCharge(id, dto, currentUserEmail()));
    }

    @PatchMapping("/{id}/demander-modification")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CHEF_SERVICE','RH','DIRECTION')")
    public ResponseEntity<DemandeDocumentResponseDTO> demanderModification(@PathVariable Long id, @Valid @RequestBody DemanderModificationDTO dto) {
        return ResponseEntity.ok(service.demanderModification(id, dto, currentUserEmail()));
    }

    @PatchMapping("/{id}/valider")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CHEF_SERVICE','RH','DIRECTION')")
    public ResponseEntity<DemandeDocumentResponseDTO> valider(@PathVariable Long id, @RequestBody TraiterDemandeDocumentDTO dto) {
        return ResponseEntity.ok(service.valider(id, dto, currentUserEmail()));
    }

    @PatchMapping("/{id}/rejeter")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CHEF_SERVICE','RH','DIRECTION')")
    public ResponseEntity<DemandeDocumentResponseDTO> rejeter(@PathVariable Long id, @Valid @RequestBody RejeterDemandeDocumentDTO dto) {
        return ResponseEntity.ok(service.rejeter(id, dto, currentUserEmail()));
    }

    @PatchMapping("/{id}/document-disponible")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('RH','DIRECTION')")
    public ResponseEntity<DemandeDocumentResponseDTO> documentDisponible(@PathVariable Long id, @Valid @RequestBody DocumentDisponibleDTO dto) {
        return ResponseEntity.ok(service.documentDisponible(id, dto, currentUserEmail()));
    }

    @PostMapping("/{id}/document")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('RH','DIRECTION')")
    public ResponseEntity<DemandeDocumentResponseDTO> uploadDocument(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(service.uploadDocument(id, file, currentUserEmail()));
    }

    @PostMapping("/{id}/generer-pdf")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('RH','DIRECTION')")
    public ResponseEntity<DemandeDocumentResponseDTO> genererPdf(@PathVariable Long id) {
        return ResponseEntity.ok(service.genererDocumentPdf(id, currentUserEmail()));
    }

    /** FN23 - Appose le cachet numérique (signature) sur le document final disponible. */
    @PostMapping("/{id}/cachet")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('RH','DIRECTION')")
    public ResponseEntity<DemandeDocumentResponseDTO> apposerCachet(@PathVariable Long id) {
        return ResponseEntity.ok(service.apposerCachet(id, currentUserEmail()));
    }

    @GetMapping("/{id}/document")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable Long id) {
        TelechargementDocument doc = service.telechargerDocument(id, currentUserEmail());
        // Encodage RFC 5987 du nom de fichier (accents, espaces, guillemets) pour
        // éviter un header malformé et l'injection via le nom original.
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(doc.nomOriginal(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(doc.typeMime()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(doc.contenu());
    }

    @PatchMapping("/{id}/annuler")
    public ResponseEntity<Void> annuler(@PathVariable Long id) {
        service.annuler(id, currentUserEmail());
        return ResponseEntity.noContent().build();
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/{id}")
    public ResponseEntity<Void> annulerLegacy(@PathVariable Long id) {
        service.annuler(id, currentUserEmail());
        return ResponseEntity.noContent().build();
    }
}
