package ma.fstsettat.workflowrh.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import ma.fstsettat.workflowrh.service.EmailSender;

/**
 * FN17 - Envoi réel des e-mails via un serveur SMTP (configuré par les
 * propriétés {@code spring.mail.*}). Activé uniquement lorsque
 * {@code app.mail.enabled=true}. Un échec d'envoi ne fait jamais échouer
 * l'opération métier : l'erreur est journalisée et ignorée.
 */
@Component
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
public class JavaMailEmailSender implements EmailSender {

    private static final Logger logger = LoggerFactory.getLogger(JavaMailEmailSender.class);

    private final JavaMailSender mailSender;

    public JavaMailEmailSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void envoyer(String destinataire, String objet, String corps) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(destinataire);
        message.setSubject(objet);
        message.setText(corps);
        try {
            mailSender.send(message);
        } catch (Exception e) {
            logger.warn("FN17 - échec d'envoi d'e-mail à {} : {}", destinataire, e.getMessage());
        }
    }
}