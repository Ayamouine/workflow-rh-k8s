package ma.fstsettat.workflowrh.service;

import org.springframework.stereotype.Service;

import ma.fstsettat.workflowrh.entity.User;

/**
 * FN17 - Traduction d'une notification métier en e-mail. Chaque notification
 * créée pour un utilisateur (FN12/FN15) déclenche un e-mail adressé au même
 * destinataire, via le port {@link EmailSender} (réel ou simulé selon
 * {@code app.mail.enabled}).
 */
@Service
public class NotificationEmailService {

    private final EmailSender emailSender;

    public NotificationEmailService(EmailSender emailSender) {
        this.emailSender = emailSender;
    }

    public void envoyerNotification(User destinataire, String type, String message) {
        if (destinataire == null || destinataire.getEmail() == null || destinataire.getEmail().isBlank()) {
            return;
        }
        emailSender.envoyer(destinataire.getEmail(), sujetPour(type), corpsPour(message));
    }

    private String sujetPour(String type) {
        if (type == null) {
            return "Notification Workflow RH";
        }
        return switch (type) {
            case "NOUVELLE_DEMANDE" -> "Nouvelle demande à traiter";
            case "MODIFICATION_DEMANDEE" -> "Modification de demande demandée";
            case "VALIDEE" -> "Demande validée";
            case "REJETEE" -> "Demande rejetée";
            case "DOCUMENT_DISPONIBLE" -> "Document disponible";
            case "SIGNEE" -> "Document signé et cacheté";
            default -> "Notification Workflow RH";
        };
    }

    private String corpsPour(String message) {
        return "Gestion des demandes de documents - Workflow RH\n\n"
                + (message == null ? "" : message) + "\n\n"
                + "Cet e-mail est généré automatiquement, merci de ne pas y répondre.";
    }
}