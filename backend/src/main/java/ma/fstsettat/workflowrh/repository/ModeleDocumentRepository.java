package ma.fstsettat.workflowrh.repository;

import java.util.List;
import java.util.Optional;
import ma.fstsettat.workflowrh.entity.ModeleDocument;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * FN10 - Bibliothèque des modèles de document.
 */
public interface ModeleDocumentRepository extends JpaRepository<ModeleDocument, Long> {

    List<ModeleDocument> findAllByOrderByNomAsc();

    List<ModeleDocument> findByActiveTrueOrderByNomAsc();

    /**
     * Modèle actif le plus ancien d'un type : la résolution FN22 est déterministe
     * (les seeds officiels de la bibliothèque sont prioritaires sur les ajouts
     * manuels plus récents). La BDD ne doit contenir qu'un seul modèle actif
     * par type, cette requête sécurise en plus la résolution.
     */
    Optional<ModeleDocument> findFirstByTypeDocumentAndActiveTrueOrderByIdAsc(TypeDocument typeDocument);

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);

    Optional<ModeleDocument> findByCode(String code);
}