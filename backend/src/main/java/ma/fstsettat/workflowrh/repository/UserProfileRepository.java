package ma.fstsettat.workflowrh.repository;

import java.util.Optional;
import ma.fstsettat.workflowrh.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByUser_Id(Long userId);
}