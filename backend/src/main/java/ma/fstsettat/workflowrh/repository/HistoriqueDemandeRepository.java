package ma.fstsettat.workflowrh.repository;

import java.util.List;
import ma.fstsettat.workflowrh.entity.DemandeDocument;
import ma.fstsettat.workflowrh.entity.HistoriqueDemande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistoriqueDemandeRepository extends JpaRepository<HistoriqueDemande, Long> {

    List<HistoriqueDemande> findByDemandeOrderByCreatedAtAsc(DemandeDocument demande);

    List<HistoriqueDemande> findAllByOrderByCreatedAtDesc();
}