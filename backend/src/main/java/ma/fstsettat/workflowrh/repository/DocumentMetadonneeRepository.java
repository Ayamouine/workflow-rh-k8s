package ma.fstsettat.workflowrh.repository;

import java.util.Optional;
import ma.fstsettat.workflowrh.entity.DemandeDocument;
import ma.fstsettat.workflowrh.entity.DocumentMetadonnee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentMetadonneeRepository extends JpaRepository<DocumentMetadonnee, Long> {
    Optional<DocumentMetadonnee> findByDemande(DemandeDocument demande);
}