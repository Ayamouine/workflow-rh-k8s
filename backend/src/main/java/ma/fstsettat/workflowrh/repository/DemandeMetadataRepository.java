package ma.fstsettat.workflowrh.repository;

import java.util.Optional;
import ma.fstsettat.workflowrh.entity.DemandeDocument;
import ma.fstsettat.workflowrh.entity.DemandeMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DemandeMetadataRepository extends JpaRepository<DemandeMetadata, Long> {

    Optional<DemandeMetadata> findByDemande(DemandeDocument demande);
}
