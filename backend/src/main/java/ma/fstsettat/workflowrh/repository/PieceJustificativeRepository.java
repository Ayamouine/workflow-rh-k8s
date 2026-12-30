package ma.fstsettat.workflowrh.repository;

import java.util.List;
import ma.fstsettat.workflowrh.entity.DemandeDocument;
import ma.fstsettat.workflowrh.entity.PieceJustificative;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * FN07 - Pièces justificatives liées à une demande.
 */
public interface PieceJustificativeRepository extends JpaRepository<PieceJustificative, Long> {

    List<PieceJustificative> findByDemandeOrderByDateDepotAsc(DemandeDocument demande);

    long countByDemande(DemandeDocument demande);
}