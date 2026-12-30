package ma.fstsettat.workflowrh.service;

import java.util.Map;

/**
 * FN22 - Génération d'un document PDF à partir du contenu d'un gabarit (FN10).
 * Remplace les variables {@code {{...}}} par des valeurs métier, puis produit
 * un vrai PDF stocké par {@link FileStorageService}.
 *
 * FN23 - Apposition du cachet numérique sur le PDF final produit (même
 * technologie OpenPDF, aucune mécanique parallèle).
 */
public interface PdfGenerationService {

    /**
     * Génère un document complet à partir du contexte de génération : en-tête
     * institutionnel FST Settat (logo, identité française et arabe), service
     * émetteur, titre, données de la demande, avis du circuit de validation et
     * zone de signature.
     */
    byte[] genererPdf(ContexteGenerationPdf contexte);

    /**
     * Convenance : génère un document sans données de circuit ni type déclaré.
     * Seule la mise en page institutionnelle commune est appliquée.
     */
    byte[] genererPdf(String contenuModele, Map<String, String> variables, String titre);

    /**
     * FN23 - Ajoute le cachet numérique (en-tête d'établissement, signataire,
     * référence) sur la dernière page du PDF déjà produit. Le résultat est
     * stocké à la place de l'original : le document signé reste téléchargeable.
     */
    byte[] apposerCachet(byte[] pdf,
                         String etablissement,
                         String signataireNom,
                         String signataireRole,
                         String reference);
}