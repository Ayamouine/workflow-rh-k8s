package ma.fstsettat.workflowrh.service;

import java.time.LocalDateTime;

/**
 * FN22 - Validation du workflow affichée dans le document généré.
 *
 * <p>Chaque ligne du circuit (Chef de service, RH, Direction) est associée à
 * l'avis du validateur, sa date et son commentaire. Ces informations sont
 * injectées par {@code DemandeDocumentServiceImpl} depuis l'historique réel du
 * workflow : aucune donnée fictive n'est jamais produite.</p>
 *
 * @param etape      intitulé de l'étape du circuit (ex. « Chef de service »)
 * @param decideur   nom et prénom du validateur (ou tiret si absent)
 * @param decision   avis rendu (ex. « Validée »)
 * @param date       date de la validation
 * @param commentaire commentaire éventuel du validateur (peut être vide)
 */
public record ValidationPdf(String etape, String decideur, String decision,
                            LocalDateTime date, String commentaire) {
}