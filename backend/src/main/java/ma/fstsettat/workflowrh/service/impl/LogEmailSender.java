package ma.fstsettat.workflowrh.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import ma.fstsettat.workflowrh.service.EmailSender;

/**
 * FN17 - Envoi simulé d'e-mails (activé par défaut) : aucun SMTP n'est appelé,
 * l'e-mail est simplement tracé dans les journaux. Idéal pour le développement
 * et l'ensemble des tests sans serveur de messagerie externe.
 */
@Component
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "false", matchIfMissing = true)
public class LogEmailSender implements EmailSender {

    private static final Logger logger = LoggerFactory.getLogger(LogEmailSender.class);

    @Override
    public void envoyer(String destinataire, String objet, String corps) {
        logger.info("FN17 - [envoi simulé] e-mail -> {} | objet : {} | corps : {}", destinataire, objet, corps);
    }
}