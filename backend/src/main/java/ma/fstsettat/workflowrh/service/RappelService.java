package ma.fstsettat.workflowrh.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ma.fstsettat.workflowrh.entity.DemandeDocument;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.StatutDemandeDocument;
import ma.fstsettat.workflowrh.repository.DemandeDocumentRepository;
import ma.fstsettat.workflowrh.workflow.CircuitRegistry;

/**
 * FN16 - Rappels automatiques.
 *
 * Une demande qui reste plus longtemps que {@code app.rappel.seuil-heures} dans
 * un état exigeant une action déclenche un rappel : notification persistante
 * (FN12), flux SSE (FN15) et e-mail (FN17) via le {@link NotificationService}.
 *
 * Règles :
 * <ul>
 *   <li>seuls les états {@code EN_ATTENTE}, {@code EN_COURS_TRAITEMENT} et
 *       {@code MODIFICATION_DEMANDEE} sont concernés (jamais d'état final) ;</li>
 *   <li>un nouveau rappel ne part pas avant {@code app.rappel.relance-heures}
 *       depuis le dernier (colonnes {@code dernierRappel}) : aucune redondance ;</li>
 *   <li>destinataires : rôle attendu de l'étape courante (EN_ATTENTE), agent
 *       assigné (EN_COURS_TRAITEMENT), demandeur (MODIFICATION_DEMANDEE).</li>
 * </ul>
 */
@Service
public class RappelService {

    private static final Logger log = LoggerFactory.getLogger(RappelService.class);

    private static final List<StatutDemandeDocument> ETATS_REQUERANT_ACTION = List.of(
            StatutDemandeDocument.EN_ATTENTE,
            StatutDemandeDocument.EN_COURS_TRAITEMENT,
            StatutDemandeDocument.MODIFICATION_DEMANDEE);

    private final DemandeDocumentRepository repository;
    private final NotificationService notificationService;
    private final CircuitRegistry circuitRegistry;

    private final boolean actif;
    private final int seuilHeures;
    private final int relanceHeures;

    public RappelService(DemandeDocumentRepository repository,
                         NotificationService notificationService,
                         CircuitRegistry circuitRegistry,
                         @Value("${app.rappel.enabled:true}") boolean actif,
                         @Value("${app.rappel.seuil-heures:72}") int seuilHeures,
                         @Value("${app.rappel.relance-heures:72}") int relanceHeures) {
        this.repository = repository;
        this.notificationService = notificationService;
        this.circuitRegistry = circuitRegistry;
        this.actif = actif;
        this.seuilHeures = seuilHeures;
        this.relanceHeures = relanceHeures;
    }

    /** Point d'exécution planifié (configurable via {@code app.rappel.cron}). */
    @Scheduled(cron = "${app.rappel.cron:0 0 9 * * *}")
    public void planifie() {
        if (actif) {
            traiterRappels();
        }
    }

    /** Exécute une passe complète de rappels et renvoie le nombre envoyé. Exposé pour les tests. */
    @Transactional
    public int traiterRappels() {
        if (!actif) {
            return 0;
        }
        int envoyes = 0;
        for (DemandeDocument demande : repository.findByStatutIn(ETATS_REQUERANT_ACTION)) {
            try {
                if (doitRappeler(demande) && envoyerRappel(demande)) {
                    envoyes++;
                }
            } catch (Exception e) {
                log.warn("FN16 - rappel impossible pour la demande {} : {}", demande.getId(), e.getMessage());
            }
        }
        return envoyes;
    }

    private boolean doitRappeler(DemandeDocument demande) {
        long attenteHeures = heuresDepuis(enAttenteDepuis(demande));
        if (attenteHeures < seuilHeures) {
            return false;
        }
        // Demande déjà rappelée et relance non échue : inutile de re-rappeler.
        return demande.getDernierRappel() == null
                || heuresDepuis(demande.getDernierRappel()) >= relanceHeures;
    }

    private boolean envoyerRappel(DemandeDocument demande) {
        String message = "Rappel : demande n°" + demande.getId() + " (" + demande.getObjet()
                + ") en attente d'action (" + libelleEtat(demande.getStatut()) + ")";
        if (demande.getStatut() == StatutDemandeDocument.MODIFICATION_DEMANDEE) {
            notificationService.notifier(demande.getDemandeur(), "RAPPEL", message);
        } else if (demande.getStatut() == StatutDemandeDocument.EN_COURS_TRAITEMENT
                && demande.getTraitePar() != null) {
            notificationService.notifier(demande.getTraitePar(), "RAPPEL", message);
        } else {
            notificationService.notifierRole(roleAttendu(demande), "RAPPEL", message);
        }
        demande.setDernierRappel(LocalDateTime.now());
        repository.save(demande);
        return true;
    }

    /** Ancre temporelle de l'attente : dernière action de workflow, sinon création. */
    private LocalDateTime enAttenteDepuis(DemandeDocument demande) {
        return demande.getProcessedAt() != null ? demande.getProcessedAt() : demande.getCreatedAt();
    }

    private long heuresDepuis(LocalDateTime instant) {
        if (instant == null) {
            return Long.MAX_VALUE;
        }
        return Duration.between(instant, LocalDateTime.now()).toHours();
    }

    private RoleName roleAttendu(DemandeDocument demande) {
        return circuitRegistry.pour(demande.getTypeDocument()).roleAttendu(demande.getEtapeCourante());
    }

    private String libelleEtat(StatutDemandeDocument statut) {
        if (statut == null) {
            return "inconnu";
        }
        return switch (statut) {
            case EN_ATTENTE -> "en attente de validation";
            case EN_COURS_TRAITEMENT -> "en cours de traitement";
            case MODIFICATION_DEMANDEE -> "modification demandee";
            default -> statut.name();
        };
    }
}