package ma.fstsettat.workflowrh.service.impl;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import ma.fstsettat.workflowrh.dto.common.PageResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.UpdateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemanderModificationDTO;
import ma.fstsettat.workflowrh.dto.demande.RejeterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DocumentDisponibleDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.TelechargementDocument;
import ma.fstsettat.workflowrh.entity.DemandeDocument;
import ma.fstsettat.workflowrh.entity.DemandeMetadata;
import ma.fstsettat.workflowrh.entity.HistoriqueDemande;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.entity.DocumentMetadonnee;
import ma.fstsettat.workflowrh.entity.ModeleDocument;
import ma.fstsettat.workflowrh.enums.ActionHistorique;
import ma.fstsettat.workflowrh.enums.StatutDemandeDocument;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.exception.InvalidWorkflowTransitionException;
import ma.fstsettat.workflowrh.exception.BadRequestException;
import org.springframework.security.access.AccessDeniedException;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.exception.ResourceNotFoundException;
import ma.fstsettat.workflowrh.repository.DemandeDocumentRepository;
import ma.fstsettat.workflowrh.repository.DemandeMetadataRepository;
import ma.fstsettat.workflowrh.repository.HistoriqueDemandeRepository;
import ma.fstsettat.workflowrh.repository.UserRepository;
import ma.fstsettat.workflowrh.repository.DocumentMetadonneeRepository;
import ma.fstsettat.workflowrh.repository.PieceJustificativeRepository;
import ma.fstsettat.workflowrh.service.ContexteGenerationPdf;
import ma.fstsettat.workflowrh.service.DemandeDocumentService;
import ma.fstsettat.workflowrh.service.DemandeValidationService;
import ma.fstsettat.workflowrh.service.FileStorageService;
import ma.fstsettat.workflowrh.service.HistoriqueDemandeService;
import ma.fstsettat.workflowrh.service.ModeleDocumentService;
import ma.fstsettat.workflowrh.service.NotificationService;
import ma.fstsettat.workflowrh.service.PdfGenerationService;
import ma.fstsettat.workflowrh.service.PieceJustificativeService;
import ma.fstsettat.workflowrh.service.ValidationPdf;
import ma.fstsettat.workflowrh.workflow.CircuitDefinition;
import ma.fstsettat.workflowrh.workflow.CircuitRegistry;
import ma.fstsettat.workflowrh.workflow.WorkflowAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@Service
@Transactional
public class DemandeDocumentServiceImpl implements DemandeDocumentService {

    private final DemandeDocumentRepository repository;
    private final UserRepository userRepository;
    private final CircuitRegistry circuitRegistry;
    private final DocumentMetadonneeRepository documentMetadonneeRepository;
    private final DemandeMetadataRepository metadataRepository;
    private final HistoriqueDemandeRepository historiqueDemandeRepository;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;
    private final HistoriqueDemandeService historiqueService;
    private final ModeleDocumentService modeleDocumentService;
    private final PdfGenerationService pdfGenerationService;
    private final DemandeValidationService validationService;
    private final PieceJustificativeService pieceJustificativeService;
    private final PieceJustificativeRepository pieceJustificativeRepository;
    private static final Logger logger = LoggerFactory.getLogger(DemandeDocumentServiceImpl.class);

    /** FN22 - Service émetteur des documents du workflow RH de la FST Settat. */
    private static final String SERVICE_EMETTEUR = "Service des Ressources Humaines";

    public DemandeDocumentServiceImpl(DemandeDocumentRepository repository,
                                      UserRepository userRepository,
                                      CircuitRegistry circuitRegistry,
                                      DocumentMetadonneeRepository documentMetadonneeRepository,
                                      FileStorageService fileStorageService,
                                      NotificationService notificationService,
                                      HistoriqueDemandeService historiqueService,
                                      ModeleDocumentService modeleDocumentService,
                                      PdfGenerationService pdfGenerationService,
                                      DemandeValidationService validationService,
                                      DemandeMetadataRepository metadataRepository,
                                      HistoriqueDemandeRepository historiqueDemandeRepository,
                                      PieceJustificativeService pieceJustificativeService,
                                      PieceJustificativeRepository pieceJustificativeRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.circuitRegistry = circuitRegistry;
        this.documentMetadonneeRepository = documentMetadonneeRepository;
        this.fileStorageService = fileStorageService;
        this.notificationService = notificationService;
        this.historiqueService = historiqueService;
        this.modeleDocumentService = modeleDocumentService;
        this.pdfGenerationService = pdfGenerationService;
        this.validationService = validationService;
        this.metadataRepository = metadataRepository;
        this.historiqueDemandeRepository = historiqueDemandeRepository;
        this.pieceJustificativeService = pieceJustificativeService;
        this.pieceJustificativeRepository = pieceJustificativeRepository;
    }

    @Override
    public DemandeDocumentResponseDTO create(CreateDemandeDocumentDTO dto, String requesterEmail) {
        return creerDemande(dto, requesterEmail);
    }

    @Override
    @Transactional
    public DemandeDocumentResponseDTO createAvecPieces(CreateDemandeDocumentDTO dto, List<MultipartFile> pieces,
                                                        String requesterEmail) {
        DemandeDocument ent = creerDemandeEntite(dto, requesterEmail);
        if (pieces != null) {
            for (MultipartFile piece : pieces) {
                if (piece != null && !piece.isEmpty()) {
                    pieceJustificativeService.upload(ent.getId(), piece, requesterEmail);
                }
            }
        }
        return mapToDto(ent);
    }

    private DemandeDocumentResponseDTO creerDemande(CreateDemandeDocumentDTO dto, String requesterEmail) {
        DemandeDocument ent = creerDemandeEntite(dto, requesterEmail);
        return mapToDto(ent);
    }

    private DemandeDocument creerDemandeEntite(CreateDemandeDocumentDTO dto, String requesterEmail) {
        validationService.validerEtNormaliser(dto);
        User demandeur = userRepository.findByEmail(requesterEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        DemandeDocument ent = new DemandeDocument();
        ent.setTypeDocument(dto.getTypeDocument());
        ent.setObjet(dto.getObjet());
        ent.setDescription(dto.getDescription());
        ent.setDemandeur(demandeur);
        ent.setEtapeCourante(0);
        DemandeDocument saved = repository.save(ent);

        DemandeMetadata meta = new DemandeMetadata();
        meta.setDemande(saved);
        meta.setDateDebut(dto.getDateDebut());
        meta.setDateFin(dto.getDateFin());
        meta.setNombreJours(dto.getNombreJours());
        meta.setMotifConge(dto.getMotifConge());
        meta.setDateAbsence(dto.getDateAbsence());
        meta.setHeureDebut(dto.getHeureDebut());
        meta.setHeureFin(dto.getHeureFin());
        meta.setDestination(dto.getDestination());
        meta.setDateDepart(dto.getDateDepart());
        meta.setDateRetour(dto.getDateRetour());
        meta.setObjetMission(dto.getObjetMission());
        meta.setMoyenTransport(dto.getMoyenTransport());
        meta.setNombreExemplaires(dto.getNombreExemplaires());
        meta.setMotifDemande(dto.getMotifDemande());
        meta.setPeriodeConcernee(dto.getPeriodeConcernee());
        meta.setNatureDocument(dto.getNatureDocument());
        meta.setObservation(dto.getObservation());
        metadataRepository.save(meta);

        // F2 Notifications : prévenir le rôle attendu à la première étape du circuit.
        CircuitDefinition circuit = circuitRegistry.pour(saved.getTypeDocument());
        notificationService.notifierRole(circuit.roleAttendu(0), "NOUVELLE_DEMANDE",
                "Nouvelle demande n°" + saved.getId() + " (" + saved.getObjet() + ") à traiter");

        // F4 Historique : création de la demande.
        historiqueService.enregistrer(saved.getId(), requesterEmail, ActionHistorique.CREATION,
                null, StatutDemandeDocument.EN_ATTENTE, 0, null);

        return saved;
    }

    @Override
    public DemandeDocumentResponseDTO getById(Long id, String requesterEmail) {
        DemandeDocument d = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        // Only owner or privileged roles can view others' demandes
        if (!d.getDemandeur().getEmail().equals(requesterEmail)) {
            User requester = userRepository.findByEmail(requesterEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
            RoleName rn = requester.getRole().getName();
            if (!(rn == RoleName.ADMIN || rn == RoleName.CHEF_SERVICE || rn == RoleName.RH || rn == RoleName.DIRECTION)) {
                throw new AccessDeniedException("Access denied");
            }
        }
        return mapToDto(d);
    }

    @Override
    public List<DemandeDocumentResponseDTO> getForUser(String requesterEmail) {
        User u = userRepository.findByEmail(requesterEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return repository.findByDemandeurOrderByCreatedAtDesc(u).stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public List<DemandeDocumentResponseDTO> getAll() {
        return repository.findAllByOrderByCreatedAtDesc().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<DemandeDocumentResponseDTO> rechercherDemandes(String requesterEmail, String recherche,
                                                                         String statut, String type,
                                                                         String demandeurEmail, String dateDebut, String dateFin,
                                                                         int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        PageRequest pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        StatutDemandeDocument statutEnum = parseStatut(statut);
        TypeDocument typeEnum = parseType(type);
        String terme = recherche == null ? "" : recherche.trim();
        LocalDateTime debut = parseDebut(dateDebut);
        LocalDateTime fin = parseFin(dateFin);

        User requester = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Page<DemandeDocument> result;
        if (requester.getRole().getName() == RoleName.EMPLOYE) {
            // Un employé ne filtre que ses propres demandes et ignore le filtre demandeur.
            result = repository.rechercheFiltreesPourUtilisateur(
                    requester, terme, statutEnum, typeEnum, debut, fin, pageable);
        } else {
            result = repository.rechercheFiltrees(
                    terme, statutEnum, typeEnum, assainirEmail(demandeurEmail), debut, fin, pageable);
        }

        List<DemandeDocumentResponseDTO> content = result.getContent().stream()
                .map(this::mapToDto)
                .toList();
        return new PageResponseDTO<>(content, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportDemandesCsv(String requesterEmail, String recherche, String statut, String type,
                                    String demandeurEmail, String dateDebut, String dateFin) {
        StatutDemandeDocument statutEnum = parseStatut(statut);
        TypeDocument typeEnum = parseType(type);
        String terme = recherche == null ? "" : recherche.trim();
        LocalDateTime debut = parseDebut(dateDebut);
        LocalDateTime fin = parseFin(dateFin);

        User requester = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<DemandeDocument> lignes;
        if (requester.getRole().getName() == RoleName.EMPLOYE) {
            lignes = repository.exporterDemandesFiltreesPourUtilisateur(
                    requester, terme, statutEnum, typeEnum, debut, fin);
        } else {
            lignes = repository.exporterDemandesFiltrees(
                    terme, statutEnum, typeEnum, assainirEmail(demandeurEmail), debut, fin);
        }
        return genererCsv(lignes);
    }

    @Override
    public DemandeDocumentResponseDTO update(Long id, UpdateDemandeDocumentDTO dto, String requesterEmail) {
        DemandeDocument d = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        StatutDemandeDocument ancien = d.getStatut();
        if (d.getStatut().isFinal()) {
            throw new InvalidWorkflowTransitionException("Cannot update final demande");
        }
        if (!d.getDemandeur().getEmail().equals(requesterEmail)) {
            throw new InvalidWorkflowTransitionException("Only owner can update demande");
        }
        // FN12: the owner may only edit while the request is still at the initial step
        // (nothing taken in charge yet) or when a modification was requested.
        if (d.getStatut() != StatutDemandeDocument.MODIFICATION_DEMANDEE
                && !(d.getStatut() == StatutDemandeDocument.EN_ATTENTE && d.getEtapeCourante() == 0)) {
            throw new InvalidWorkflowTransitionException("La demande n'est plus modifiable à ce stade du circuit");
        }
        d.setObjet(dto.getObjet());
        d.setDescription(dto.getDescription());
        majMetadata(d, dto);
        // If modification was requested, updating by owner returns it to EN_ATTENTE
        if (d.getStatut() == StatutDemandeDocument.MODIFICATION_DEMANDEE) {
            d.setStatut(StatutDemandeDocument.EN_ATTENTE);
        }
        // F4 Historique : modification du contenu par le déposant.
        historiqueService.enregistrer(d.getId(), requesterEmail, ActionHistorique.MODIFICATION_DEMANDE,
                ancien, d.getStatut(), d.getEtapeCourante(), null);
        return mapToDto(repository.save(d));
    }

    /** Met à jour les champs spécifiques au type lors d'une modification. */
    private void majMetadata(DemandeDocument d, UpdateDemandeDocumentDTO dto) {
        DemandeMetadata meta = metadataRepository.findByDemande(d).orElseGet(() -> {
            DemandeMetadata nouveau = new DemandeMetadata();
            nouveau.setDemande(d);
            return nouveau;
        });
        meta.setMotifConge(dto.getMotifConge());
        meta.setDateAbsence(dto.getDateAbsence());
        meta.setHeureDebut(dto.getHeureDebut());
        meta.setHeureFin(dto.getHeureFin());
        meta.setDestination(dto.getDestination());
        meta.setObjetMission(dto.getObjetMission());
        meta.setMoyenTransport(dto.getMoyenTransport());
        meta.setNombreExemplaires(dto.getNombreExemplaires());
        meta.setMotifDemande(dto.getMotifDemande());
        meta.setPeriodeConcernee(dto.getPeriodeConcernee());
        meta.setNatureDocument(dto.getNatureDocument());
        meta.setObservation(dto.getObservation());
        if (meta.getId() == null) {
            metadataRepository.save(meta);
        }
    }

    @Override
    public DemandeDocumentResponseDTO prendreEnCharge(Long id, TraiterDemandeDocumentDTO dto, String requesterEmail) {
        DemandeDocument d = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        if (d.getStatut() != StatutDemandeDocument.EN_ATTENTE && d.getStatut() != StatutDemandeDocument.MODIFICATION_DEMANDEE) {
            throw new InvalidWorkflowTransitionException("Cannot prendre en charge from current status");
        }
        StatutDemandeDocument ancien = d.getStatut();
        User agent = verifierEtapeEtRole(d, requesterEmail, WorkflowAction.PRENDRE_EN_CHARGE, "Prise en charge");
        d.setTraitePar(agent);
        d.setStatut(StatutDemandeDocument.EN_COURS_TRAITEMENT);
        d.setCommentaireTraitement(dto.getCommentaire());
        d.setProcessedAt(java.time.LocalDateTime.now());
        // F4 Historique : prise en charge par l'agent du circuit.
        historiqueService.enregistrer(d.getId(), requesterEmail, ActionHistorique.PRISE_EN_CHARGE,
                ancien, StatutDemandeDocument.EN_COURS_TRAITEMENT, d.getEtapeCourante(), dto.getCommentaire());
        return mapToDto(repository.save(d));
    }

    @Override
    public DemandeDocumentResponseDTO demanderModification(Long id, DemanderModificationDTO dto, String requesterEmail) {
        DemandeDocument d = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        if (d.getStatut().isFinal()) {
            throw new InvalidWorkflowTransitionException("Cannot demander modification on final demande");
        }
        StatutDemandeDocument ancien = d.getStatut();
        User agent = verifierEtapeEtRole(d, requesterEmail, WorkflowAction.DEMANDER_MODIFICATION, "Demande de modification");
        d.setTraitePar(agent);
        d.setStatut(StatutDemandeDocument.MODIFICATION_DEMANDEE);
        d.setCommentaireModification(dto.getCommentaireModification());
        d.setProcessedAt(java.time.LocalDateTime.now());
        notificationService.notifier(d.getDemandeur(), "MODIFICATION_DEMANDEE",
                "Une modification est demandee pour votre demande n°" + d.getId());
        // F4 Historique : demande de modification.
        historiqueService.enregistrer(d.getId(), requesterEmail, ActionHistorique.DEMANDE_MODIFICATION,
                ancien, StatutDemandeDocument.MODIFICATION_DEMANDEE, d.getEtapeCourante(), dto.getCommentaireModification());
        return mapToDto(repository.save(d));
    }

    @Override
    public DemandeDocumentResponseDTO valider(Long id, TraiterDemandeDocumentDTO dto, String requesterEmail) {
        DemandeDocument d = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        if (d.getStatut().isFinal()) {
            throw new InvalidWorkflowTransitionException("Cannot validate final demande");
        }
        StatutDemandeDocument ancien = d.getStatut();
        User agent = verifierEtapeEtRole(d, requesterEmail, WorkflowAction.VALIDER, "Validation");
        CircuitDefinition circuit = circuitRegistry.pour(d.getTypeDocument());
        d.setTraitePar(agent);
        d.setCommentaireTraitement(dto.getCommentaire());
        if (circuit.estDerniereEtape(d.getEtapeCourante())) {
            d.setStatut(StatutDemandeDocument.VALIDEE);
            notificationService.notifier(d.getDemandeur(), "VALIDEE",
                    "Votre demande n°" + d.getId() + " a ete validee");
        } else {
            // The request moves to the next step of the circuit.
            d.setEtapeCourante(d.getEtapeCourante() + 1);
            d.setStatut(StatutDemandeDocument.EN_ATTENTE);
            RoleName prochainRole = circuit.roleAttendu(d.getEtapeCourante());
            notificationService.notifierRole(prochainRole, "VALIDEE",
                    "Demande n°" + d.getId() + " (" + d.getObjet() + ") en attente de votre validation");
        }
        d.setProcessedAt(java.time.LocalDateTime.now());
        // F4 Historique : validation (étape finale → VALIDEE, sinon étape suivante du circuit).
        historiqueService.enregistrer(d.getId(), requesterEmail, ActionHistorique.VALIDATION,
                ancien, d.getStatut(), d.getEtapeCourante(), dto.getCommentaire());
        return mapToDto(repository.save(d));
    }

    @Override
    public DemandeDocumentResponseDTO rejeter(Long id, RejeterDemandeDocumentDTO dto, String requesterEmail) {
        DemandeDocument d = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        if (d.getStatut().isFinal()) {
            throw new InvalidWorkflowTransitionException("Cannot reject final demande");
        }
        StatutDemandeDocument ancien = d.getStatut();
        User agent = verifierEtapeEtRole(d, requesterEmail, WorkflowAction.REJETER, "Rejet");
        d.setTraitePar(agent);
        d.setStatut(StatutDemandeDocument.REJETEE);
        d.setMotifRejet(dto.getMotifRejet());
        d.setProcessedAt(java.time.LocalDateTime.now());
        notificationService.notifier(d.getDemandeur(), "REJETEE",
                "Votre demande n°" + d.getId() + " a ete rejetee (" + dto.getMotifRejet() + ")");
        // F4 Historique : rejet avec motif.
        historiqueService.enregistrer(d.getId(), requesterEmail, ActionHistorique.REJET,
                ancien, StatutDemandeDocument.REJETEE, d.getEtapeCourante(), dto.getMotifRejet());
        return mapToDto(repository.save(d));
    }

    @Override
    public DemandeDocumentResponseDTO documentDisponible(Long id, DocumentDisponibleDTO dto, String requesterEmail) {
        DemandeDocument d = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        StatutDemandeDocument ancien = d.getStatut();
        User agent = verifierDepotDocumentAutorise(d, requesterEmail);
        d.setTraitePar(agent);
        d.setStatut(StatutDemandeDocument.DOCUMENT_DISPONIBLE);
        d.setDocumentUrl(dto.getDocumentUrl());
        d.setProcessedAt(java.time.LocalDateTime.now());
        notificationService.notifier(d.getDemandeur(), "DOCUMENT_DISPONIBLE",
                "Le document de votre demande n°" + d.getId() + " est disponible");
        // F4 Historique : dépôt du document final.
        historiqueService.enregistrer(d.getId(), requesterEmail, ActionHistorique.DEPOT_DOCUMENT,
                ancien, StatutDemandeDocument.DOCUMENT_DISPONIBLE, d.getEtapeCourante(), dto.getDocumentUrl());
        return mapToDto(repository.save(d));
    }

    @Override
    @Transactional
    public DemandeDocumentResponseDTO uploadDocument(Long id, MultipartFile file, String requesterEmail) {
        DemandeDocument d = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        StatutDemandeDocument ancien = d.getStatut();
        User agent = verifierDepotDocumentAutorise(d, requesterEmail);

        // Stockage physique du fichier puis persistation des métadonnées.
        FileStorageService.StoredFile stored = fileStorageService.store(file);

        documentMetadonneeRepository.findByDemande(d).ifPresent(old -> {
            fileStorageService.delete(old.getNomInterne());
            documentMetadonneeRepository.delete(old);
        });

        DocumentMetadonnee meta = new DocumentMetadonnee();
        meta.setNomOriginal(stored.nomOriginal());
        meta.setNomInterne(stored.nomInterne());
        meta.setTypeMime(stored.typeMime());
        meta.setTailleOctets(stored.tailleOctets());
        meta.setDemande(d);
        documentMetadonneeRepository.save(meta);

        d.setStatut(StatutDemandeDocument.DOCUMENT_DISPONIBLE);
        d.setTraitePar(agent);
        d.setProcessedAt(LocalDateTime.now());
        notificationService.notifier(d.getDemandeur(), "DOCUMENT_DISPONIBLE",
                "Le document de votre demande n°" + d.getId() + " est disponible");
        // F4 Historique : dépôt du fichier final.
        historiqueService.enregistrer(d.getId(), requesterEmail, ActionHistorique.DEPOT_DOCUMENT,
                ancien, StatutDemandeDocument.DOCUMENT_DISPONIBLE, d.getEtapeCourante(), stored.nomOriginal());
        return mapToDto(repository.save(d));
    }

    @Override
    public DemandeDocumentResponseDTO genererDocumentPdf(Long id, String requesterEmail) {
        DemandeDocument d = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        StatutDemandeDocument ancien = d.getStatut();
        User agent = verifierDepotDocumentAutorise(d, requesterEmail);

        // FN22 : résolution du modèle actif du type de document (FN10). Aucun modèle
        // actif => erreur métier retournée (400) : le document ne peut être généré.
        ModeleDocument modele = modeleDocumentService.resoudrePourType(d.getTypeDocument());
        if (modele == null) {
            throw new BadRequestException(
                    "Aucun modèle de document actif pour le type '" + d.getTypeDocument()
                            + "'. Créez un modèle dans la bibliothèque avant de générer le document.");
        }

        Map<String, String> variables = new HashMap<>();
        User demandeur = d.getDemandeur();
        variables.put("demandeur_prenom",
                demandeur != null && demandeur.getFirstName() != null ? demandeur.getFirstName() : "");
        variables.put("demandeur_nom",
                demandeur != null && demandeur.getLastName() != null ? demandeur.getLastName() : "");
        variables.put("demandeur_nom_complet",
                demandeur != null && demandeur.getFirstName() != null && demandeur.getLastName() != null
                        ? demandeur.getFirstName() + " " + demandeur.getLastName()
                        : "");
        variables.put("demandeur_email",
                demandeur != null && demandeur.getEmail() != null ? demandeur.getEmail() : "");
        variables.put("date_demande", d.getSubmittedAt() != null
                ? d.getSubmittedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
        variables.put("date_demande_longue", d.getSubmittedAt() != null
                ? d.getSubmittedAt().format(DateTimeFormatter.ofPattern("d MMMM yyyy", java.util.Locale.FRENCH))
                : "");
        variables.put("date_generation", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        variables.put("date_generation_longue", LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("d MMMM yyyy", java.util.Locale.FRENCH)));
        variables.put("reference_demande", referenceDemande(d));
        variables.put("objet_demande", d.getObjet() != null ? d.getObjet() : "");
        variables.put("description_demande", d.getDescription() != null ? d.getDescription() : "");
        variables.put("type_document", libelleTypeDocument(d.getTypeDocument()));
        variables.put("statut_demande", libelleStatutDocument(d.getStatut()));
        variables.put("service_demande", SERVICE_EMETTEUR);
        variables.put("signataire_fonction", signataireFonction(d.getTypeDocument()));

        // Champs spécifiques au type (FN19) : données réellement enregistrées dans
        // DemandeMetadata, jamais inventées (catégorie A/B). Variables non
        // renseignées : le moteur retire proprement le jeton (pas de «{{...}}»).
        DemandeMetadata demandeMeta = metadataRepository.findByDemande(d).orElse(null);
        ajouterVariablesMetier(variables, demandeMeta);

        // Avis réels du circuit de validation (FN22/FN12) : uniquement les
        // validations et rejets réellement tracés, avec leurs acteurs et dates.
        List<ValidationPdf> validations = validationsReelles(d);

        byte[] pdf = pdfGenerationService.genererPdf(new ContexteGenerationPdf(
                modele.getContenu(),
                variables,
                d.getObjet(),
                d.getTypeDocument(),
                SERVICE_EMETTEUR,
                signataireFonction(d.getTypeDocument()),
                validations));
        String nomFichier = modele.getCode().toLowerCase() + "-demande-" + d.getId() + ".pdf";
        FileStorageService.StoredFile stored = fileStorageService.storeFromBytes(pdf, nomFichier);

        // Remplace un éventuel document précédemment déposé (physique + métadonnées).
        documentMetadonneeRepository.findByDemande(d).ifPresent(old -> {
            fileStorageService.delete(old.getNomInterne());
            documentMetadonneeRepository.delete(old);
        });

        DocumentMetadonnee meta = new DocumentMetadonnee();
        meta.setNomOriginal(stored.nomOriginal());
        meta.setNomInterne(stored.nomInterne());
        meta.setTypeMime(stored.typeMime());
        meta.setTailleOctets(stored.tailleOctets());
        meta.setDemande(d);
        documentMetadonneeRepository.save(meta);

        d.setStatut(StatutDemandeDocument.DOCUMENT_DISPONIBLE);
        d.setTraitePar(agent);
        d.setProcessedAt(LocalDateTime.now());
        notificationService.notifier(d.getDemandeur(), "DOCUMENT_DISPONIBLE",
                "Le document de votre demande n°" + d.getId() + " est disponible");
        // F4 Historique : génération automatique du document final.
        historiqueService.enregistrer(d.getId(), requesterEmail, ActionHistorique.DEPOT_DOCUMENT,
                ancien, StatutDemandeDocument.DOCUMENT_DISPONIBLE, d.getEtapeCourante(), stored.nomOriginal());
        logger.info("FN22 - Génération PDF : demande {} type {} -> {}",
                d.getId(), d.getTypeDocument(), stored.nomInterne());
        return mapToDto(repository.save(d));
    }

    private String referenceDemande(DemandeDocument d) {
        if (d == null) {
            return "";
        }
        LocalDateTime base = d.getSubmittedAt() != null ? d.getSubmittedAt() : d.getCreatedAt();
        int annee = base != null ? base.getYear() : LocalDateTime.now().getYear();
        return "DEM-STT-" + annee + "-" + String.format("%04d", d.getId() == null ? 0 : d.getId());
    }

    private String libelleStatutDocument(StatutDemandeDocument statut) {
        if (statut == null) {
            return "";
        }
        return switch (statut) {
            case EN_ATTENTE -> "En attente de traitement";
            case EN_COURS_TRAITEMENT -> "En cours de traitement";
            case MODIFICATION_DEMANDEE -> "Modification demandée";
            case VALIDEE -> "Validée";
            case REJETEE -> "Rejetée";
            case DOCUMENT_DISPONIBLE -> "Document disponible";
            case ANNULEE -> "Annulée";
        };
    }

    private String libelleTypeDocument(TypeDocument type) {
        if (type == null) {
            return "";
        }
        return switch (type) {
            case ATTESTATION_TRAVAIL -> "Attestation de travail";
            case ATTESTATION_SALAIRE -> "Attestation de salaire";
            case CONGE_ANNUEL -> "Congé annuel";
            case CONGE_EXCEPTIONNEL -> "Congé exceptionnel";
            case CONGE_MALADIE -> "Congé maladie";
            case ORDRE_MISSION -> "Ordre de mission";
            case AUTORISATION_ABSENCE -> "Autorisation d'absence";
            case DOCUMENT_ADMINISTRATIF -> "Document administratif";
        };
    }

    /**
     * Fonction du signataire affichée dans la zone de signature, dérivée du
     * type de document : attestations, ordre de mission et notification de
     * congé de maladie sont signés par le Doyen de la FST Settat ; les demandes
     * (congé annuel, exceptionnel, absence, document administratif) par leur
     * demandeur. Les avis du circuit restent visibles via {@code ===VALIDATIONS===}.
     */
    private String signataireFonction(TypeDocument type) {
        if (type == null) {
            return "Le Responsable compétent";
        }
        String doyen = "Le Doyen de la Faculté des Sciences et Techniques de Settat";
        return switch (type) {
            case ATTESTATION_TRAVAIL, ATTESTATION_SALAIRE,
                    ORDRE_MISSION, CONGE_MALADIE -> doyen;
            case CONGE_ANNUEL, CONGE_EXCEPTIONNEL,
                    AUTORISATION_ABSENCE, DOCUMENT_ADMINISTRATIF -> "Signature du demandeur";
        };
    }

    /**
     * Expose les champs spécifiques du type (FN19) en variables de gabarit.
     * Données réellement saisies (catégorie A/B) : aucune donnée personnelle
     * non disponible (CIN, PPR, grade, fonction, salaire, adresse, téléphone,
     * médecin…) n'est jamais injectée ni inventée.
     */
    private void ajouterVariablesMetier(Map<String, String> vars, DemandeMetadata meta) {
        if (meta == null) {
            return;
        }
        vars.put("date_debut", formatDate(meta.getDateDebut()));
        vars.put("date_fin", formatDate(meta.getDateFin()));
        vars.put("nombre_jours", meta.getNombreJours() == null
                ? "" : String.valueOf(meta.getNombreJours()));
        vars.put("motif_conge", orEmpty(meta.getMotifConge()));
        vars.put("date_absence", formatDate(meta.getDateAbsence()));
        vars.put("heure_debut", formatHeure(meta.getHeureDebut()));
        vars.put("heure_fin", formatHeure(meta.getHeureFin()));
        vars.put("destination", orEmpty(meta.getDestination()));
        vars.put("date_depart", formatDate(meta.getDateDepart()));
        vars.put("date_retour", formatDate(meta.getDateRetour()));
        vars.put("objet_mission", orEmpty(meta.getObjetMission()));
        vars.put("moyen_transport", orEmpty(meta.getMoyenTransport()));
        vars.put("nombre_exemplaires", meta.getNombreExemplaires() == null
                ? "" : String.valueOf(meta.getNombreExemplaires()));
        vars.put("motif_demande", orEmpty(meta.getMotifDemande()));
        vars.put("periode_concernee", orEmpty(meta.getPeriodeConcernee()));
        vars.put("nature_document", orEmpty(meta.getNatureDocument()));
        vars.put("observation", orEmpty(meta.getObservation()));
        // Variables calculées à partir des données réelles (catégorie B).
        vars.put("periode_conge", periodeConge(meta));
        vars.put("duree_jours", dureeJours(meta));
        vars.put("duree_mission", dureeMission(meta));
        vars.put("annee_concernee", anneeConcernee(meta));
    }

    /**
     * Avis réels du circuit (FN22/FN12) reconstruits depuis l'historique :
     * chaque VALIDATION/REJET correspond, dans l'ordre chronologique, à une
     * étape du circuit (rôle, acteur, décision, date, commentaire si saisi).
     */
    private List<ValidationPdf> validationsReelles(DemandeDocument d) {
        CircuitDefinition circuit = circuitRegistry.pour(d.getTypeDocument());
        List<ValidationPdf> avis = new ArrayList<>();
        int index = 0;
        for (HistoriqueDemande h : historiqueDemandeRepository.findByDemandeOrderByCreatedAtAsc(d)) {
            if (h.getAction() != ActionHistorique.VALIDATION
                    && h.getAction() != ActionHistorique.REJET) {
                continue;
            }
            boolean validee = h.getAction() == ActionHistorique.VALIDATION;
            avis.add(new ValidationPdf(
                    libelleRoleEtape(circuit, index),
                    orEmpty(h.getActeurNom()),
                    validee ? "Validée" : "Rejetée",
                    h.getCreatedAt(),
                    orEmpty(h.getCommentaire())));
            index++;
        }
        return avis;
    }

    private String libelleRoleEtape(CircuitDefinition circuit, int index) {
        try {
            return libelleRole(circuit.roleAttendu(index));
        } catch (IllegalArgumentException e) {
            return "Étape " + (index + 1);
        }
    }

    private String libelleRole(RoleName role) {
        if (role == null) {
            return "Responsable compétent";
        }
        return switch (role) {
            case CHEF_SERVICE -> "Chef de service";
            case RH -> "Service des Ressources Humaines";
            case DIRECTION -> "Direction";
            case EMPLOYE -> "Demandeur";
            case ADMIN -> "Administration";
        };
    }

    private static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private static String formatHeure(LocalTime heure) {
        return heure == null ? "" : heure.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    private static String orEmpty(String s) {
        return s == null ? "" : s;
    }

    /** Période de congé reprise en clair (« du … au … »), déduite des dates réelles. */
    private static String periodeConge(DemandeMetadata meta) {
        LocalDate debut = meta.getDateDebut();
        LocalDate fin = meta.getDateFin();
        if (debut != null && fin != null) {
            return "du " + formatDate(debut) + " au " + formatDate(fin);
        }
        if (debut != null) {
            return "à compter du " + formatDate(debut);
        }
        if (fin != null) {
            return "jusqu'au " + formatDate(fin);
        }
        return "";
    }

    /** Durée (jours) calculée ou saisie : nombre de jours réel, sinon « — ». */
    private static String dureeJours(DemandeMetadata meta) {
        if (meta.getNombreJours() != null) {
            return String.valueOf(meta.getNombreJours());
        }
        LocalDate debut = meta.getDateDebut() != null ? meta.getDateDebut() : meta.getDateAbsence();
        LocalDate fin = meta.getDateFin() != null ? meta.getDateFin() : meta.getDateRetour();
        if (debut != null && fin != null) {
            return String.valueOf(ChronoUnit.DAYS.between(debut, fin) + 1);
        }
        return "";
    }

    /** Durée de mission (jours) déduite des dates de départ et de retour réelles. */
    private static String dureeMission(DemandeMetadata meta) {
        LocalDate debut = meta.getDateDepart() != null ? meta.getDateDepart() : meta.getDateDebut();
        LocalDate fin = meta.getDateRetour() != null ? meta.getDateRetour() : meta.getDateFin();
        if (debut != null && fin != null) {
            return String.valueOf(ChronoUnit.DAYS.between(debut, fin) + 1);
        }
        return "";
    }

    /** Année concernée : année réelle du congé/absence/mission (date « — » sinon). */
    private String anneeConcernee(DemandeMetadata meta) {
        LocalDate base = meta.getDateDebut() != null ? meta.getDateDebut()
                : meta.getDateAbsence() != null ? meta.getDateAbsence() : meta.getDateDepart();
        if (base != null) {
            return String.valueOf(base.getYear());
        }
        return "";
    }

    @Override
    @Transactional
    public DemandeDocumentResponseDTO apposerCachet(Long id, String requesterEmail) {
        DemandeDocument d = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        if (d.getStatut() != StatutDemandeDocument.DOCUMENT_DISPONIBLE) {
            throw new BadRequestException("Le cachet numérique ne peut être apposé que lorsque le document final est disponible");
        }
        User signataire = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        CircuitDefinition circuit = circuitRegistry.pour(d.getTypeDocument());
        if (!circuit.peutRendreDisponible(signataire.getRole().getName())) {
            throw new AccessDeniedException("Seuls " + circuit.rolesDocumentDisponible()
                    + " peuvent apposer le cachet numérique (votre rôle : " + signataire.getRole().getName() + ")");
        }

        // Idempotence (FN23) : un document déjà cacheté n'est ni re-signé, ni re-tracé.
        if (d.getSigneLe() != null) {
            return mapToDto(d);
        }

        DocumentMetadonnee meta = documentMetadonneeRepository.findByDemande(d)
                .orElseThrow(() -> new BadRequestException("Aucun document final stocké pour cette demande"));

        Path path = fileStorageService.loadPath(meta.getNomInterne());
        byte[] original;
        try {
            original = Files.readAllBytes(path);
        } catch (java.io.IOException e) {
            throw new ResourceNotFoundException("Fichier introuvable sur le stockage");
        }

        String signataireNom = signataire.getFirstName() + " " + signataire.getLastName();
        String role = signataire.getRole().getName().name();
        String reference = "Demande n°" + d.getId() + " - cachet apposé le "
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        byte[] cachete = pdfGenerationService.apposerCachet(
                original, etablissementCachet(), signataireNom, role, reference);

        // FN22/FN23 : le PDF cacheté remplace physiquement l'original.
        FileStorageService.StoredFile stored = fileStorageService.storeFromBytes(cachete, meta.getNomOriginal());
        fileStorageService.delete(meta.getNomInterne());
        meta.setNomInterne(stored.nomInterne());
        meta.setTailleOctets(stored.tailleOctets());
        documentMetadonneeRepository.save(meta);

        d.setSignePar(signataire);
        d.setSigneLe(LocalDateTime.now());
        historiqueService.enregistrer(d.getId(), requesterEmail, ActionHistorique.SIGNATURE,
                StatutDemandeDocument.DOCUMENT_DISPONIBLE, StatutDemandeDocument.DOCUMENT_DISPONIBLE,
                d.getEtapeCourante(), "Cachet numérique apposé par " + signataireNom + " (" + role + ")");
        notificationService.notifier(d.getDemandeur(), "SIGNEE",
                "Le document de votre demande n°" + d.getId() + " a été signé et cacheté, il reste disponible au téléchargement");
        logger.info("FN23 - Cachet numérique apposé sur la demande {} par {}", d.getId(), signataire.getEmail());
        return mapToDto(repository.save(d));
    }

    /** FN23 - Dénomination de l'établissement apposée sur les documents cachetés. */
    private String etablissementCachet() {
        return "FST Settat";
    }

    @Override
    @Transactional(readOnly = true)
    public TelechargementDocument telechargerDocument(Long id, String requesterEmail) {
        DemandeDocument d = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        DocumentMetadonnee meta = documentMetadonneeRepository.findByDemande(d)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun document disponible pour cette demande"));

        // Contrôle d'accès : le demandeur (lorsque le document est disponible)
        // ou un rôle autorisé du circuit (RH/DIRECTION) ou l'ADMIN.
        boolean owner = d.getDemandeur() != null && d.getDemandeur().getEmail().equals(requesterEmail);
        if (owner) {
            if (d.getStatut() != StatutDemandeDocument.DOCUMENT_DISPONIBLE) {
                throw new InvalidWorkflowTransitionException("Le document n'est pas encore disponible pour cette demande");
            }
        } else {
            User requester = userRepository.findByEmail(requesterEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
            RoleName role = requester.getRole().getName();
            CircuitDefinition circuit = circuitRegistry.pour(d.getTypeDocument());
            if (role != RoleName.ADMIN && !circuit.peutRendreDisponible(role)) {
                throw new AccessDeniedException("Accès au document refusé");
            }
        }

        Path path = fileStorageService.loadPath(meta.getNomInterne());
        byte[] content;
        try {
            content = Files.readAllBytes(path);
        } catch (java.io.IOException e) {
            throw new ResourceNotFoundException("Fichier introuvable sur le stockage");
        }
        return new TelechargementDocument(content, meta.getNomOriginal(), meta.getTypeMime());
    }

    /**
     * Vérifie que le dépôt du document final est autorisé pour la demande :
     * statut VALIDEE obligatoire + rôle autorisé selon le circuit (CircuutRegistry).
     */
    private User verifierDepotDocumentAutorise(DemandeDocument d, String requesterEmail) {
        if (d.getStatut() != StatutDemandeDocument.VALIDEE) {
            throw new InvalidWorkflowTransitionException("Le document ne peut être déposé qu'après validation de la demande");
        }
        CircuitDefinition circuit = circuitRegistry.pour(d.getTypeDocument());
        User agent = userRepository.findByEmail(requesterEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        RoleName rnAgent = agent.getRole().getName();
        if (!circuit.peutRendreDisponible(rnAgent)) {
            throw new AccessDeniedException("Seuls " + circuit.rolesDocumentDisponible() + " peuvent déposer le document final");
        }
        return agent;
    }

    @Override
    public void annuler(Long id, String requesterEmail) {
        DemandeDocument d = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande not found"));
        if (!d.getDemandeur().getEmail().equals(requesterEmail)) {
            // allow ADMIN to cancel as well
            User requester = userRepository.findByEmail(requesterEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
            if (requester.getRole().getName() != RoleName.ADMIN) {
                throw new InvalidWorkflowTransitionException("Only owner or ADMIN can cancel demande");
            }
        }
        if (d.getStatut() != StatutDemandeDocument.EN_ATTENTE && d.getStatut() != StatutDemandeDocument.MODIFICATION_DEMANDEE) {
            throw new InvalidWorkflowTransitionException("Cannot cancel demande in current status");
        }
        StatutDemandeDocument ancien = d.getStatut();
        d.setStatut(StatutDemandeDocument.ANNULEE);
        // F4 Historique : annulation par le déposant (ou ADMIN).
        historiqueService.enregistrer(d.getId(), requesterEmail, ActionHistorique.ANNULATION,
                ancien, StatutDemandeDocument.ANNULEE, d.getEtapeCourante(), null);
        repository.save(d);
    }

    /**
     * Vérifie que l'utilisateur a le rôle attendu à l'étape courante du circuit
     * pour effectuer l'action demandée. La BDD est la source de vérité du rôle
     * (résolu ici depuis le repository à chaque appel).
     *
     * @throws AccessDeniedException si le rôle ne correspond pas à l'étape courante (403)
     */
    private User verifierEtapeEtRole(DemandeDocument d, String requesterEmail, WorkflowAction action, String libelleAction) {
        CircuitDefinition circuit = circuitRegistry.pour(d.getTypeDocument());
        RoleName roleAttendu = circuit.roleAttendu(d.getEtapeCourante());
        User agent = userRepository.findByEmail(requesterEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        RoleName roleAgent = agent.getRole().getName();
        if (!circuit.autorise(d.getEtapeCourante(), roleAgent, action)) {
            throw new AccessDeniedException(libelleAction + " réservée à '" + roleAttendu
                    + "' à l'étape " + (d.getEtapeCourante() + 1) + " du circuit (votre rôle : " + roleAgent + ")");
        }
        return agent;
    }

    /**
     * Rôle qui doit agir en premier sur la demande, ou {@code null} si la demande
     * est dans un état où aucune étape de circuit n'est attendue (validée, disponible,
     * rejetée, annulée).
     */
    private StatutDemandeDocument parseStatut(String statut) {
        if (statut == null || statut.isBlank()) {
            return null;
        }
        try {
            return StatutDemandeDocument.valueOf(statut);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private TypeDocument parseType(String type) {
        if (type == null || type.isBlank()) {
            return null;
        }
        try {
            return TypeDocument.valueOf(type);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String assainirEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim();
    }

    /** FN19 - Début de journée pour le filtre date (attendu AAAA-MM-JJ). */
    private LocalDateTime parseDebut(String dateDebut) {
        if (dateDebut == null || dateDebut.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(dateDebut.trim()).atStartOfDay();
        } catch (DateTimeParseException e) {
            throw new BadRequestException("Format de date invalide pour dateDebut (attendu AAAA-MM-JJ)");
        }
    }

    /** FN19 - Fin de journée pour le filtre date (attendu AAAA-MM-JJ). */
    private LocalDateTime parseFin(String dateFin) {
        if (dateFin == null || dateFin.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(dateFin.trim()).atTime(LocalTime.MAX);
        } catch (DateTimeParseException e) {
            throw new BadRequestException("Format de date invalide pour dateFin (attendu AAAA-MM-JJ)");
        }
    }

    /**
     * FN19 - Génération du CSV (UTF-8 avec BOM, séparateur ';', lignes CRLF)
     * des demandes filtrées. Échappement CSV : valeurs entre guillemets,
     * guillemets internes doublés.
     */
    private byte[] genererCsv(List<DemandeDocument> lignes) {
        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("Id;Type document;Objet;Statut;Demandeur;Email demandeur;Date creation;Date traitement;Traite par;Document final\r\n");
        for (DemandeDocument d : lignes) {
            String nomFichier = documentMetadonneeRepository.findByDemande(d)
                    .map(DocumentMetadonnee::getNomOriginal).orElse(null);
            sb.append(csvCell(d.getId())).append(";")
                    .append(csvCell(d.getTypeDocument() != null ? d.getTypeDocument().name() : null)).append(";")
                    .append(csvCell(d.getObjet())).append(";")
                    .append(csvCell(d.getStatut() != null ? d.getStatut().name() : null)).append(";")
                    .append(csvCell(d.getDemandeur() != null
                            ? d.getDemandeur().getFirstName() + " " + d.getDemandeur().getLastName() : null)).append(";")
                    .append(csvCell(d.getDemandeur() != null ? d.getDemandeur().getEmail() : null)).append(";")
                    .append(csvCell(formatCsvDate(d.getCreatedAt()))).append(";")
                    .append(csvCell(formatCsvDate(d.getProcessedAt()))).append(";")
                    .append(csvCell(d.getTraitePar() != null ? d.getTraitePar().getEmail() : null)).append(";")
                    .append(csvCell(nomFichier))
                    .append("\r\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String formatCsvDate(LocalDateTime date) {
        return date != null ? DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").format(date) : null;
    }

    private String csvCell(Object valeur) {
        if (valeur == null) {
            return "\"\"";
        }
        String s = String.valueOf(valeur);
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    private String roleAttenduActuel(DemandeDocument d) {
        if (d.getStatut() == null
                || d.getStatut() == StatutDemandeDocument.VALIDEE
                || d.getStatut() == StatutDemandeDocument.REJETEE
                || d.getStatut() == StatutDemandeDocument.DOCUMENT_DISPONIBLE
                || d.getStatut() == StatutDemandeDocument.ANNULEE) {
            return null;
        }
        try {
            CircuitDefinition circuit = circuitRegistry.pour(d.getTypeDocument());
            return circuit.roleAttendu(d.getEtapeCourante()).name();
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private DemandeDocumentResponseDTO mapToDto(DemandeDocument d) {
        DemandeDocumentResponseDTO dto = new DemandeDocumentResponseDTO();
        dto.setId(d.getId());
        dto.setTypeDocument(d.getTypeDocument() != null ? d.getTypeDocument().name() : null);
        dto.setObjet(d.getObjet());
        dto.setDescription(d.getDescription());
        dto.setStatut(d.getStatut() != null ? d.getStatut().name() : null);
        dto.setMotifRejet(d.getMotifRejet());
        dto.setCommentaireTraitement(d.getCommentaireTraitement());
        dto.setCommentaireModification(d.getCommentaireModification());
        dto.setDocumentUrl(d.getDocumentUrl());
        dto.setEtapeCourante(d.getEtapeCourante());
        dto.setRoleAttendu(roleAttenduActuel(d));
        documentMetadonneeRepository.findByDemande(d).ifPresent(meta -> {
            dto.setNomFichierDocument(meta.getNomOriginal());
            dto.setTailleDocument(meta.getTailleOctets());
            dto.setDateDepotDocument(meta.getDateDepot());
        });
        metadataRepository.findByDemande(d).ifPresent(meta -> {
            dto.setDateDebut(meta.getDateDebut());
            dto.setDateFin(meta.getDateFin());
            dto.setNombreJours(meta.getNombreJours());
            dto.setMotifConge(meta.getMotifConge());
            dto.setDateAbsence(meta.getDateAbsence());
            dto.setHeureDebut(meta.getHeureDebut());
            dto.setHeureFin(meta.getHeureFin());
            dto.setDestination(meta.getDestination());
            dto.setDateDepart(meta.getDateDepart());
            dto.setDateRetour(meta.getDateRetour());
            dto.setObjetMission(meta.getObjetMission());
            dto.setMoyenTransport(meta.getMoyenTransport());
            dto.setNombreExemplaires(meta.getNombreExemplaires());
            dto.setMotifDemande(meta.getMotifDemande());
            dto.setPeriodeConcernee(meta.getPeriodeConcernee());
            dto.setNatureDocument(meta.getNatureDocument());
            dto.setObservation(meta.getObservation());
        });
        dto.setNombrePieces((int) pieceJustificativeRepository.countByDemande(d));
        if (d.getDemandeur() != null) {
            dto.setDemandeurId(d.getDemandeur().getId());
            dto.setDemandeurEmail(d.getDemandeur().getEmail());
            dto.setDemandeurNomComplet(d.getDemandeur().getFirstName() + " " + d.getDemandeur().getLastName());
        }
        if (d.getTraitePar() != null) {
            dto.setTraiteParId(d.getTraitePar().getId());
            dto.setTraiteParEmail(d.getTraitePar().getEmail());
        }
        if (d.getSignePar() != null) {
            dto.setSigneParId(d.getSignePar().getId());
            dto.setSigneParEmail(d.getSignePar().getEmail());
            dto.setSigneParNomComplet(d.getSignePar().getFirstName() + " " + d.getSignePar().getLastName());
            dto.setSigneParRole(d.getSignePar().getRole() != null ? d.getSignePar().getRole().getName().name() : null);
        }
        dto.setSigneLe(d.getSigneLe());
        dto.setCreatedAt(d.getCreatedAt());
        dto.setUpdatedAt(d.getUpdatedAt());
        dto.setSubmittedAt(d.getSubmittedAt());
        dto.setProcessedAt(d.getProcessedAt());
        return dto;
    }
}
