package ma.fstsettat.workflowrh.repository;

import java.util.List;
import java.util.Optional;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.enums.RoleName;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    @Query("select u from User u left join fetch u.role where u.email = :email")
    Optional<User> findByEmailWithRole(@Param("email") String email);
    @Query("select u from User u left join fetch u.role where u.role.name = :roleName and u.active = true")
    List<User> findByRoleNameActiveTrue(@Param("roleName") RoleName roleName);
    @Query("""
            select u from User u
            join u.role r
            where (:recherche = ''
               or lower(u.firstName) like lower(concat('%', :recherche, '%'))
               or lower(u.lastName) like lower(concat('%', :recherche, '%'))
               or lower(u.email) like lower(concat('%', :recherche, '%')))
              and (:role is null or r.name = :role)
            """)
    Page<User> rechercheUsers(@Param("recherche") String recherche,
                              @Param("role") RoleName role,
                              Pageable pageable);
    boolean existsByEmail(String email);
}
