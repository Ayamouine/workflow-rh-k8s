package ma.fstsettat.workflowrh.service;

import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.exception.BadRequestException;

/**
 * Validation métier des formulaires dynamiques selon le type de demande.
 * Les règles obligatoires sont appliquées côté backend (la validation
 * frontend n'est qu'un confort d'utilisation).
 */
public interface DemandeValidationService {

    /**
     * Valide les champs spécifiques au type et complète/calcule les valeurs
     * dérivées (nombre de jours, objet généré automatiquement).
     * Lève {@link BadRequestException} si une règle est violée.
     */
    void validerEtNormaliser(CreateDemandeDocumentDTO dto);
}