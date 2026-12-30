package ma.fstsettat.workflowrh.service;

/**
 * FN17 - Port d'envoi d'e-mails. L'implémentation réelle (SMTP) est activée
 * uniquement quand {@code app.mail.enabled=true} ; sinon l'envoi est simulé
 * dans les journaux. Le remplacement par un mock en test est ainsi trivial.
 */
public interface EmailSender {

    void envoyer(String destinataire, String objet, String corps);
}