package ma.fstsettat.workflowrh.service;

import java.util.List;
import java.util.Map;

import ma.fstsettat.workflowrh.enums.TypeDocument;

/**
 * FN22 - Contexte complet de génération d'un document PDF administratif.
 *
 * <p>Regroupe le contenu du gabarit (FN10), les variables métier, le titre, le
 * type de document (qui détermine le circuit et le signataire attendus), le
 * service émetteur ainsi que la liste réelle des validations du workflow.</p>
 *
 * @param contenuModele     contenu du gabarit (mini-syntaxe FN22)
 * @param variables         variables {@code {{...}}} de substitution
 * @param titre             titre de repli si le gabarit n'en déclare aucun
 * @param typeDocument      type de document (détermine signataire + validations)
 * @param serviceEmetteur   service émetteur affiché sous l'en-tête
 * @param signataireFonction fonction du signataire attendu (ex. « Le Doyen »)
 * @param validations       avis réels du circuit de validation (peut être vide)
 */
public record ContexteGenerationPdf(
        String contenuModele,
        Map<String, String> variables,
        String titre,
        TypeDocument typeDocument,
        String serviceEmetteur,
        String signataireFonction,
        List<ValidationPdf> validations) {

    public ContexteGenerationPdf {
        variables = variables == null ? Map.of() : variables;
        validations = validations == null ? List.of() : List.copyOf(validations);
    }
}