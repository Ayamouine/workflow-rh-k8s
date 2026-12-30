package ma.fstsettat.workflowrh.dto.demande;

/**
 * Contenu d'un document prêt à être téléchargé (octets + métadonnées d'affichage).
 */
public record TelechargementDocument(byte[] contenu, String nomOriginal, String typeMime) {}