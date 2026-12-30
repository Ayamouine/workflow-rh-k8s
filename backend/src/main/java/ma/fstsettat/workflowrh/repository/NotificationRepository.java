package ma.fstsettat.workflowrh.repository;

import java.util.List;
import ma.fstsettat.workflowrh.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByUserIdAndType(Long userId, String type);

    @Modifying
    @Query("update Notification n set n.lu = true where n.user.id = :userId and n.lu = false")
    int marquerToutesLues(@Param("userId") Long userId);
}