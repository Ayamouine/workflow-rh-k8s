package ma.fstsettat.workflowrh.service.impl;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import ma.fstsettat.workflowrh.dto.statistique.StatistiquesDTO;
import ma.fstsettat.workflowrh.entity.DemandeDocument;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.StatutDemandeDocument;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.exception.ResourceNotFoundException;
import ma.fstsettat.workflowrh.repository.DemandeDocumentRepository;
import ma.fstsettat.workflowrh.repository.UserRepository;
import ma.fstsettat.workflowrh.service.StatistiqueService;
import ma.fstsettat.workflowrh.workflow.CircuitRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * F5 - Statistiques réelles du backend, adaptées au rôle (FN12).
 * Un EMPLOYE ne voit que ses demandes ; les rôles privilégiés voient les
 * agrégats globaux et le nombre de demandes en attente de leur rôle.
 */
@Service
public class StatistiqueServiceImpl implements StatistiqueService {

    private static final List<StatutDemandeDocument> EN_COURS = List.of(
            StatutDemandeDocument.EN_ATTENTE,
            StatutDemandeDocument.MODIFICATION_DEMANDEE);

    private final DemandeDocumentRepository repository;
    private final UserRepository userRepository;
    private final CircuitRegistry circuitRegistry;

    public StatistiqueServiceImpl(DemandeDocumentRepository repository,
                                  UserRepository userRepository,
                                  CircuitRegistry circuitRegistry) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.circuitRegistry = circuitRegistry;
    }

    @Override
    @Transactional(readOnly = true)
    public StatistiquesDTO calculer(String requesterEmail) {
        User requester = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        StatistiquesDTO dto = new StatistiquesDTO();

        if (requester.getRole().getName() == RoleName.EMPLOYE) {
            remplirPourUtilisateur(dto, requester);
            dto.setATraiterPourMonRole(0);
            remplirDelaiEtTaux(dto, repository.findByDemandeurOrderByCreatedAtDesc(requester));
        } else {
            remplirGlobale(dto);
            dto.setATraiterPourMonRole(compterATraiter(requester.getRole().getName()));
            remplirDelaiEtTaux(dto, repository.findAll());
        }

        return dto;
    }

    private void remplirPourUtilisateur(StatistiquesDTO dto, User demandeur) {
        dto.setTotal(repository.countByDemandeur(demandeur));
        dto.setEnAttente(repository.countByDemandeurAndStatut(demandeur, StatutDemandeDocument.EN_ATTENTE));
        dto.setEnCoursTraitement(repository.countByDemandeurAndStatut(demandeur, StatutDemandeDocument.EN_COURS_TRAITEMENT));
        dto.setModificationDemandee(repository.countByDemandeurAndStatut(demandeur, StatutDemandeDocument.MODIFICATION_DEMANDEE));
        dto.setValidees(repository.countByDemandeurAndStatut(demandeur, StatutDemandeDocument.VALIDEE));
        dto.setRejetees(repository.countByDemandeurAndStatut(demandeur, StatutDemandeDocument.REJETEE));
        dto.setAnnulees(repository.countByDemandeurAndStatut(demandeur, StatutDemandeDocument.ANNULEE));
        dto.setDocumentsDisponibles(repository.countByDemandeurAndStatut(demandeur, StatutDemandeDocument.DOCUMENT_DISPONIBLE));
        dto.setParType(collecterParType(repository.compteurParTypePourUtilisateur(demandeur)));
    }

    private void remplirGlobale(StatistiquesDTO dto) {
        dto.setTotal(repository.count());
        dto.setEnAttente(repository.countByStatut(StatutDemandeDocument.EN_ATTENTE));
        dto.setEnCoursTraitement(repository.countByStatut(StatutDemandeDocument.EN_COURS_TRAITEMENT));
        dto.setModificationDemandee(repository.countByStatut(StatutDemandeDocument.MODIFICATION_DEMANDEE));
        dto.setValidees(repository.countByStatut(StatutDemandeDocument.VALIDEE));
        dto.setRejetees(repository.countByStatut(StatutDemandeDocument.REJETEE));
        dto.setAnnulees(repository.countByStatut(StatutDemandeDocument.ANNULEE));
        dto.setDocumentsDisponibles(repository.countByStatut(StatutDemandeDocument.DOCUMENT_DISPONIBLE));
        dto.setParType(collecterParType(repository.compteurParType()));
    }

    private Map<TypeDocument, Long> collecterParType(List<Object[]> lignes) {
        Map<TypeDocument, Long> result = new EnumMap<>(TypeDocument.class);
        for (Object[] ligne : lignes) {
            result.put((TypeDocument) ligne[0], (Long) ligne[1]);
        }
        return result;
    }

    /**
     * FN18 - Indicateurs de délai et de taux de traitement (demandes finalisées).
     * Délai moyen = (processedAt - submittedAt) sur les demandes avec une fin de
     * traitement datée. Taux de validation = part des demandes finalisées validées.
     */
    private void remplirDelaiEtTaux(StatistiquesDTO dto, List<DemandeDocument> demandes) {
        long finalisees = 0;
        long validees = 0;
        double sommeDuree = 0;
        long durees = 0;

        for (DemandeDocument d : demandes) {
            StatutDemandeDocument s = d.getStatut();
            boolean estFinalisee = s == StatutDemandeDocument.VALIDEE
                    || s == StatutDemandeDocument.REJETEE
                    || s == StatutDemandeDocument.DOCUMENT_DISPONIBLE
                    || s == StatutDemandeDocument.ANNULEE;
            if (!estFinalisee) {
                continue;
            }
            finalisees++;
            if (s == StatutDemandeDocument.VALIDEE || s == StatutDemandeDocument.DOCUMENT_DISPONIBLE) {
                validees++;
            }
            if (d.getSubmittedAt() != null && d.getProcessedAt() != null && d.getProcessedAt().isAfter(d.getSubmittedAt())) {
                sommeDuree += java.time.Duration.between(d.getSubmittedAt(), d.getProcessedAt()).toMinutes() / 60.0;
                durees++;
            }
        }

        dto.setDelaiMoyenTraitementHeures(durees == 0 ? 0 : round2(sommeDuree / durees));
        dto.setTauxValidation(finalisees == 0 ? 0 : round2((validees * 100.0) / finalisees));
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    /**
     * Demandes en attente du rôle de l'appelant à l'étape courante de leur
     * circuit (circuits = référence unique FN12 via CircuitRegistry).
     */
    private long compterATraiter(RoleName role) {
        if (role == RoleName.ADMIN || role == RoleName.EMPLOYE) {
            return 0;
        }
        long count = 0;
        for (DemandeDocument d : repository.findByStatutIn(EN_COURS)) {
            // EN_ATTENTE comme MODIFICATION_DEMANDEE attendent le rôle de l'étape courante.
            try {
                if (circuitRegistry.pour(d.getTypeDocument()).roleAttendu(d.getEtapeCourante()) == role) {
                    count++;
                }
            } catch (IllegalArgumentException ex) {
                // Type sans circuit : ignoré.
            }
        }
        return count;
    }
}